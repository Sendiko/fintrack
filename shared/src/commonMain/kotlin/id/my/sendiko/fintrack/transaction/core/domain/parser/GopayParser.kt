package id.my.sendiko.fintrack.transaction.core.domain.parser

import id.my.sendiko.fintrack.transaction.core.domain.ReceiptStrategy
import id.my.sendiko.fintrack.transaction.core.domain.ScannedReceipt

class GopayParser : ReceiptStrategy {

    override fun canHandle(rawText: String): Boolean {
        val hasGopay = rawText.contains("gopay", ignoreCase = true)
        if (!hasGopay) return false

        return rawText.contains("Rincian transaksi", ignoreCase = true) ||
            rawText.contains("Dikirim dari app GoPay", ignoreCase = true) ||
            rawText.contains("ID Transaksi Gojek", ignoreCase = true)
    }

    override fun parse(rawText: String): ScannedReceipt {
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val detailStartIndex = lines.indexOfFirst {
            it.contains("Rincian transaksi", ignoreCase = true)
        }
        val headerLines = if (detailStartIndex != -1) {
            lines.subList(0, detailStartIndex)
        } else {
            val fallbackBoundary = lines.indexOfFirst {
                it.equals("Status", ignoreCase = true) ||
                    it.equals("Metode pembayaran", ignoreCase = true) ||
                    it.equals("Waktu", ignoreCase = true) ||
                    it.equals("Tanggal", ignoreCase = true)
            }
            if (fallbackBoundary != -1) lines.subList(0, fallbackBoundary) else lines
        }
        val detailLines = if (detailStartIndex != -1) {
            lines.subList(detailStartIndex, lines.size)
        } else {
            lines
        }

        val amount = parseAmount(rawText)
        val receiver = parseReceiver(headerLines, detailLines)
        val time = parseTime(detailLines)
        val date = parseDate(detailLines)

        return ScannedReceipt(
            amount = amount,
            date = listOf(date, time).filter { it.isNotBlank() }.joinToString(" "),
            receiver = receiver,
        )
    }

    private fun parseAmount(rawText: String): String {
        return RP_AMOUNT_REGEX.findAll(rawText)
            .mapNotNull { match ->
                val rawNumber = match.groupValues[1].trimEnd('.', ',')
                val withoutDecimals = rawNumber.replace(DECIMAL_CENTS_REGEX, "")
                val digitsOnly = withoutDecimals.replace(NON_DIGIT_REGEX, "")
                digitsOnly.toLongOrNull()
            }
            .maxOrNull()
            ?.toString()
            ?: ""
    }

    private fun parseReceiver(
        headerLines: List<String>,
        detailLines: List<String>,
    ): String {
        val topAmountIndex = headerLines.indexOfFirst { RP_AMOUNT_REGEX.containsMatchIn(it) }
        val candidatePool = if (topAmountIndex != -1) {
            headerLines.drop(topAmountIndex + 1)
        } else {
            headerLines
        }

        for (line in candidatePool) {
            val cleaned = cleanReceiverCandidate(line)
            if (cleaned.isNotBlank()) {
                return cleaned
            }
        }

        return parseQrisMerchantName(detailLines)
    }

    private fun cleanReceiverCandidate(line: String): String {
        val trimmed = line.trim()
        if (trimmed.isBlank()) return ""

        val isTransferLine = TRANSFER_PREFIX_REGEX.containsMatchIn(trimmed)
        val normalized = trimmed.replaceFirst(TRANSFER_PREFIX_REGEX, "").trim()
        if (isTransferLine && normalized.isBlank()) {
            return ""
        }

        if (!isValidMerchantLine(normalized, isTransferTarget = isTransferLine)) {
            return ""
        }

        return normalized
    }

    private fun isValidMerchantLine(
        text: String,
        isTransferTarget: Boolean = false,
    ): Boolean {
        if (text.count { it.isLetter() } < 2) return false
        if (RP_AMOUNT_REGEX.containsMatchIn(text)) return false

        val lower = text.lowercase()
        if (lower == "gopay" || lower == "qris") return false

        val uiBoilerplate = listOf(
            "rincian transaksi",
            "status",
            "selesai",
            "metode pembayaran",
            "anda menyimpan",
            "anda hemat",
            "chat dengan cs",
            "dikirim dari app gopay",
            "aplikasi ringan",
            "harga tercantum",
            "download on the",
            "get it on",
            "biaya admin",
        )
        if (uiBoilerplate.any { lower.contains(it) }) return false

        if (!isTransferTarget) {
            if (ADDRESS_PREFIX_REGEX.containsMatchIn(text)) return false
            if (LONG_ACCOUNT_DIGITS_REGEX.containsMatchIn(text)) return false
        }

        return true
    }

    private fun parseQrisMerchantName(detailLines: List<String>): String {
        val labelBlock = mutableListOf<String>()
        var inQrisBlock = false

        for (i in detailLines.indices) {
            val line = detailLines[i]
            if (line.contains("Merchant Name", ignoreCase = true)) {
                val sameLine = line.replaceFirst(
                    Regex(""".*?Merchant Name\s*:?\s*""", RegexOption.IGNORE_CASE),
                    ""
                ).trim()
                if (sameLine.isNotBlank() && !isQrisLabel(sameLine) && isValidMerchantLine(sameLine)) {
                    return sameLine
                }

                val nextLine = detailLines.getOrNull(i + 1)?.trim().orEmpty()
                if (nextLine.isNotBlank() && !isQrisLabel(nextLine) && isValidMerchantLine(nextLine)) {
                    return nextLine
                }
            }

            if (isQrisLabel(line)) {
                inQrisBlock = true
                labelBlock.add(line)
            } else if (inQrisBlock) {
                val merchantLabelIndex = labelBlock.indexOfFirst {
                    it.equals("Merchant Name", ignoreCase = true)
                }
                if (merchantLabelIndex != -1) {
                    val valueCandidate = detailLines.getOrNull(i + merchantLabelIndex)?.trim().orEmpty()
                    if (valueCandidate.isNotBlank() &&
                        !isQrisLabel(valueCandidate) &&
                        isValidMerchantLine(valueCandidate)
                    ) {
                        return valueCandidate
                    }
                }
                break
            }
        }

        return ""
    }

    private fun isQrisLabel(line: String): Boolean {
        return QRIS_LABELS.any { line.equals(it, ignoreCase = true) }
    }

    private fun parseTime(detailLines: List<String>): String {
        for (i in detailLines.indices) {
            val line = detailLines[i]
            if (line.contains("Waktu", ignoreCase = true)) {
                val afterLabel = line.replaceFirst(
                    Regex(""".*?Waktu\s*:?\s*""", RegexOption.IGNORE_CASE),
                    ""
                )
                extractTime(afterLabel, allowDotSeparator = true)?.let { return it }

                detailLines.getOrNull(i + 1)?.let { nextLine ->
                    extractTime(nextLine, allowDotSeparator = true)?.let { return it }
                }
            }
        }

        for (line in detailLines) {
            extractTime(line, allowDotSeparator = false)?.let { return it }
        }

        for (line in detailLines) {
            if (!RP_AMOUNT_REGEX.containsMatchIn(line) &&
                STANDALONE_DOT_TIME_REGEX.matches(line)
            ) {
                extractTime(line, allowDotSeparator = true)?.let { return it }
            }
        }

        return ""
    }

    private fun extractTime(
        text: String,
        allowDotSeparator: Boolean,
    ): String? {
        val regex = if (allowDotSeparator) LENIENT_TIME_REGEX else STRICT_TIME_REGEX
        val match = regex.find(text) ?: return null
        val hour = match.groupValues[1]
        val minute = match.groupValues[2]
        return "$hour:$minute"
    }

    private fun parseDate(detailLines: List<String>): String {
        for (i in detailLines.indices) {
            val line = detailLines[i]
            if (line.contains("Tanggal", ignoreCase = true)) {
                val afterLabel = line.replaceFirst(
                    Regex(""".*?Tanggal\s*:?\s*""", RegexOption.IGNORE_CASE),
                    ""
                )
                extractDate(afterLabel)?.let { return it }

                detailLines.getOrNull(i + 1)?.let { nextLine ->
                    extractDate(nextLine)?.let { return it }
                }
            }
        }

        for (line in detailLines) {
            extractDate(line)?.let { return it }
        }

        return ""
    }

    private fun extractDate(text: String): String? {
        return NAMED_DATE_REGEX.find(text)?.value?.trim()
            ?: NUMERIC_DATE_REGEX.find(text)?.value?.trim()
    }

    private companion object {
        val RP_AMOUNT_REGEX = Regex("""\bRp\.?\s*([\d.,]+)""", RegexOption.IGNORE_CASE)
        val DECIMAL_CENTS_REGEX = Regex("""[.,]\d{2}$""")
        val NON_DIGIT_REGEX = Regex("""\D""")
        val TRANSFER_PREFIX_REGEX = Regex(
            """^(?:Ditransfer|Transfer|Dikirim|Dibayar|Pembayaran)\s+ke\b\s*:?\s*""",
            RegexOption.IGNORE_CASE,
        )
        val ADDRESS_PREFIX_REGEX = Regex("""^(?:Jl\.?|Jalan)\s+""", RegexOption.IGNORE_CASE)
        val LONG_ACCOUNT_DIGITS_REGEX = Regex("""\d{6,}""")
        val STRICT_TIME_REGEX = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)\b""")
        val LENIENT_TIME_REGEX = Regex("""\b([01]?\d|2[0-3])[:.]([0-5]\d)\b""")
        val STANDALONE_DOT_TIME_REGEX = Regex("""^([01]?\d|2[0-3])\.([0-5]\d)(?:\s*WIB|WITA|WIT)?$""", RegexOption.IGNORE_CASE)
        val NAMED_DATE_REGEX = Regex(
            """\b\d{1,2}\s+(?:Jan|Feb|Mar|Apr|Mei|May|Jun|Jul|Agu|Ags|Aug|Sep|Okt|Oct|Nov|Des|Dec)[a-z]*\s+\d{4}\b""",
            RegexOption.IGNORE_CASE,
        )
        val NUMERIC_DATE_REGEX = Regex("""\b\d{1,2}[-/]\d{1,2}[-/]\d{4}\b""")
        val QRIS_LABELS = listOf(
            "Acquirer Name",
            "Merchant Name",
            "Merchant Location",
            "Merchant PAN",
            "Terminal ID",
            "Customer PAN",
        )
    }
}