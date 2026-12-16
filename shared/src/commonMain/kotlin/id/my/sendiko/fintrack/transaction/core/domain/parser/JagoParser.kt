package id.my.sendiko.fintrack.transaction.core.domain.parser

import id.my.sendiko.fintrack.transaction.core.domain.ReceiptStrategy
import id.my.sendiko.fintrack.transaction.core.domain.ScannedReceipt

class JagoParser : ReceiptStrategy {

    override fun canHandle(rawText: String): Boolean {
        return rawText.contains("Transaction ID", ignoreCase = true) ||
            rawText.contains("Account Source", ignoreCase = true) ||
            rawText.contains("Ask Tanya Jago", ignoreCase = true) ||
            JAGO_BRAND_REGEX.containsMatchIn(rawText)
    }

    override fun parse(rawText: String): ScannedReceipt {
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val amount = parseAmount(rawText)
        val receiver = parseReceiver(lines)
        val date = parseDateTime(lines)

        return ScannedReceipt(
            amount = amount,
            date = date,
            receiver = receiver,
        )
    }

    private fun parseAmount(rawText: String): String {
        return RP_AMOUNT_REGEX.findAll(rawText)
            .mapNotNull { match ->
                val rawToken = match.groupValues[1]
                if (!rawToken.any { it.isDigit() }) return@mapNotNull null

                val normalizedToken = rawToken
                    .replace('l', '1')
                    .replace('I', '1')
                    .replace('O', '0')
                    .replace('o', '0')
                    .trimEnd('.', ',')
                val withoutDecimals = normalizedToken.replace(DECIMAL_CENTS_REGEX, "")
                val normalizedGroups = normalizeRupiahThousandGroups(withoutDecimals)
                val digitsOnly = normalizedGroups.replace(NON_DIGIT_REGEX, "")
                digitsOnly.toLongOrNull()
            }
            .maxOrNull()
            ?.toString()
            ?: ""
    }

    /**
     * ML Kit occasionally duplicates a zero in `.000` (e.g. `Rp525.0O00` -> `525.0000`).
     * When dot-separated Rupiah formatting is present and the final group has 4+ digits,
     * trim that trailing group to 3 digits so `525.0000` becomes `525.000` (`525000`).
     */
    private fun normalizeRupiahThousandGroups(value: String): String {
        if (!value.contains('.')) return value
        val parts = value.split('.')
        if (parts.size < 2) return value
        val last = parts.last()
        val fixedLast = if (last.length > 3 && last.all { it.isDigit() }) {
            last.take(3)
        } else {
            last
        }
        return (parts.dropLast(1) + fixedLast).joinToString(".")
    }

    private fun parseReceiver(lines: List<String>): String {
        val detailBoundary = lines.indexOfFirst { line ->
            line.equals("Transaction ID", ignoreCase = true) ||
                line.equals("Account Source", ignoreCase = true) ||
                line.contains("Transaction date", ignoreCase = true) ||
                line.contains("Have a question", ignoreCase = true)
        }
        val headerLines = if (detailBoundary > 0) lines.subList(0, detailBoundary) else lines

        extractReceiverFromPool(headerLines).takeIf { it.isNotBlank() }?.let { return it }
        return extractReceiverFromPool(lines)
    }

    private fun extractReceiverFromPool(pool: List<String>): String {
        for (i in pool.indices) {
            val first = pool[i]
            if (!isValidReceiverLine(first)) continue

            val parts = mutableListOf(first)
            var nextIndex = i + 1
            while (nextIndex < pool.size) {
                val candidate = pool[nextIndex]
                val shouldContinue = parts.last().endsWith(",") ||
                    (!LOCATION_QUALIFIER_REGEX.containsMatchIn(candidate) && isValidReceiverLine(candidate))
                if (!shouldContinue || !isValidReceiverLine(candidate)) break
                parts.add(candidate)
                if (parts.size >= 2) break
                nextIndex++
            }
            return parts.joinToString(" ")
        }
        return ""
    }

    private fun isValidReceiverLine(line: String): Boolean {
        val trimmed = line.trim()
        val letters = trimmed.filter { it.isLetter() }
        if (letters.length < 2) return false
        if (RP_AMOUNT_REGEX.containsMatchIn(trimmed)) return false
        if (JAGO_BRAND_EXACT_REGEX.matches(trimmed)) return false

        val normalized = trimmed.trimEnd(':').lowercase()
        if (normalized in EXACT_LABELS) return false
        if (normalized in EXACT_VALUES) return false
        if (BOILERPLATE_SUBSTRINGS.any { normalized.contains(it) }) return false
        if (LOCATION_QUALIFIER_REGEX.containsMatchIn(trimmed)) return false
        if (LONG_ACCOUNT_DIGITS_REGEX.containsMatchIn(trimmed)) return false
        if (isIdOrCode(trimmed)) return false
        if (DATE_TIME_LINE_REGEX.containsMatchIn(trimmed)) return false

        // Two-letter avatar initials (e.g., "ES", "JC", "DM")
        if (trimmed.length == 2 && trimmed.all { it.isUpperCase() }) return false

        return true
    }

    private fun isIdOrCode(text: String): Boolean {
        if (text.contains(' ')) return false
        val digitCount = text.count { it.isDigit() }
        if (digitCount >= 4) return true
        if (text.length <= 4 && digitCount >= 1) return true
        if (digitCount >= 1 && text.length >= 8 && text.all { it.isUpperCase() || it.isDigit() || it == '-' }) {
            return true
        }
        return text.length >= 10 && text.all { it.isUpperCase() } && Regex("""(.)\1{3,}""").containsMatchIn(text)
    }

    private fun parseDateTime(lines: List<String>): String {
        for (i in lines.indices) {
            val line = lines[i]
            if (line.contains("Transaction date", ignoreCase = true)) {
                val sameLine = line.replaceFirst(
                    Regex(""".*?Transaction date(?:\s*&\s*time)?\s*:?\s*""", RegexOption.IGNORE_CASE),
                    "",
                ).trim()
                if (DATE_OR_TIME_REGEX.containsMatchIn(sameLine)) {
                    return normalizeDateTime(sameLine)
                }

                val nextLine = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (DATE_OR_TIME_REGEX.containsMatchIn(nextLine)) {
                    return normalizeDateTime(nextLine)
                }
            }
        }

        val fullMatch = lines.firstOrNull { DATE_AND_TIME_REGEX.containsMatchIn(it) }
        if (fullMatch != null) {
            return normalizeDateTime(fullMatch)
        }

        val dateOnly = lines.firstNotNullOfOrNull { NAMED_DATE_REGEX.find(it)?.value } ?: ""
        val timeOnly = lines.firstNotNullOfOrNull { STRICT_TIME_REGEX.find(it)?.value } ?: ""
        return listOf(dateOnly, timeOnly).filter { it.isNotBlank() }.joinToString(", ")
    }

    private fun normalizeDateTime(raw: String): String {
        return raw.trim()
            .replace(Regex("""(\d{4})\.(\d{1,2}[:.]\d{2})"""), "$1, $2")
            .replace(Regex("""\b([01]?\d|2[0-3])\.([0-5]\d)\b"""), "$1:$2")
    }

    private companion object {
        val JAGO_BRAND_REGEX = Regex("""(?:^|\s)[jüuä]ago(?:\s|$)""", RegexOption.IGNORE_CASE)
        val JAGO_BRAND_EXACT_REGEX = Regex("""^[jüuä]ago$""", RegexOption.IGNORE_CASE)
        val RP_AMOUNT_REGEX = Regex("""\bRp\.?\s*([0-9lIoO.,]+)""", RegexOption.IGNORE_CASE)
        val DECIMAL_CENTS_REGEX = Regex("""[.,]\d{2}$""")
        val NON_DIGIT_REGEX = Regex("""\D""")
        val LONG_ACCOUNT_DIGITS_REGEX = Regex("""\d{6,}""")
        val LOCATION_QUALIFIER_REGEX = Regex("""\((?:Kab|Kota)\.?\)""", RegexOption.IGNORE_CASE)
        val NAMED_DATE_REGEX = Regex(
            """\b\d{1,2}\s+(?:Jan|Feb|Mar|Apr|Mei|May|Jun|Jul|Agu|Ags|Aug|Sep|Okt|Oct|Nov|Des|Dec)[a-z]*\s+\d{4}\b""",
            RegexOption.IGNORE_CASE,
        )
        val STRICT_TIME_REGEX = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)\b""")
        val DATE_AND_TIME_REGEX = Regex(
            """\b\d{1,2}\s+[A-Za-z]{3,}\s+\d{4}[,\s.]+\d{1,2}[:.]\d{2}\b""",
        )
        val DATE_OR_TIME_REGEX = Regex(
            """\b\d{1,2}\s+[A-Za-z]{3,}\s+\d{4}\b|\b\d{1,2}[:.]\d{2}\b""",
        )
        val DATE_TIME_LINE_REGEX = Regex(
            """^\d{1,2}\s+[A-Za-z]{3,}\s+\d{4}(?:[,\s.]+\d{1,2}[:.]\d{2})?(?:\s*(?:WIB|WITA|WIT))?$""",
            RegexOption.IGNORE_CASE,
        )

        val EXACT_LABELS = setOf(
            "transaction id",
            "account source",
            "source of fund",
            "transaction date",
            "transaction date & time",
            "acquirer name",
            "fee",
            "merchant pan",
            "customer pan",
            "terminal id",
            "reference number",
            "note",
        )

        val EXACT_VALUES = setOf(
            "success",
            "free",
        )

        val BOILERPLATE_SUBSTRINGS = listOf(
            "legitimate proof of transaction",
            "have a question",
            "ask tanya jago",
            "tanya jago",
        )
    }
}