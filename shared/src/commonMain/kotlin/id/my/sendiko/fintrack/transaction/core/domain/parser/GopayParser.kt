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
        val detailLines = if (detailStartIndex != -1) {
            lines.subList(detailStartIndex, lines.size)
        } else {
            lines
        }

        val amount = parseAmount(rawText)
        val receiver = parseReceiver(lines)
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
                val rawToken = match.groupValues[1]
                if (!rawToken.any { it.isDigit() }) return@mapNotNull null

                val normalizedToken = rawToken
                    .replace('l', '1')
                    .replace('I', '1')
                    .replace('O', '0')
                    .replace('o', '0')
                    .trimEnd('.', ',')
                val withoutDecimals = normalizedToken.replace(DECIMAL_CENTS_REGEX, "")
                val digitsOnly = withoutDecimals.replace(NON_DIGIT_REGEX, "")
                digitsOnly.toLongOrNull()
            }
            .maxOrNull()
            ?.toString()
            ?: ""
    }

    private fun parseReceiver(lines: List<String>): String {
        // 1. Explicit transfer recipient ("Ditransfer ke ...") anywhere in the OCR output
        for (i in lines.indices) {
            val line = lines[i]
            if (TRANSFER_PREFIX_REGEX.containsMatchIn(line)) {
                val stripped = line.replaceFirst(TRANSFER_PREFIX_REGEX, "").trim()
                if (stripped.isNotBlank() && isValidMerchantLine(stripped, isTransferTarget = true)) {
                    return stripped
                }
                val nextLine = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (nextLine.isNotBlank() && isValidMerchantLine(nextLine, isTransferTarget = true)) {
                    return nextLine
                }
            }
        }

        // 2. Score all remaining non-scaffolding lines across the OCR output
        val isQrisReceipt = lines.any {
            it.equals("Merchant Location", ignoreCase = true) ||
                it.equals("Merchant PAN", ignoreCase = true)
        }
        val frequencyMap = lines.groupingBy { it.lowercase() }.eachCount()

        var bestCandidate = ""
        var bestScore = Int.MIN_VALUE

        for (i in lines.indices) {
            val line = lines[i]
            if (!isValidMerchantLine(line)) continue

            var score = 0

            val previousLine = lines.getOrNull(i - 1)?.trim().orEmpty()
            if (previousLine.equals("gopay", ignoreCase = true) ||
                previousLine.equals("Merchant Name", ignoreCase = true) ||
                RP_AMOUNT_REGEX.containsMatchIn(previousLine)
            ) {
                score += 4
            }

            val occurrences = frequencyMap[line.lowercase()] ?: 1
            if (occurrences > 1) {
                score += (occurrences - 1) * 2
            }

            if (isQrisReceipt) {
                val hasLetters = line.any { it.isLetter() }
                val isAllCaps = hasLetters && line == line.uppercase()
                if (isAllCaps) {
                    score += if (QRIS_LOCATION_HINT_REGEX.containsMatchIn(line)) -5 else -1
                } else if (line.any { it.isLowerCase() }) {
                    score += 2
                }
            }

            if (TRUNCATED_LOCATION_REGEX.containsMatchIn(line)) {
                score -= 2
            }

            if (score > bestScore) {
                bestScore = score
                bestCandidate = line
            }
        }

        return bestCandidate
    }

    private fun isValidMerchantLine(
        text: String,
        isTransferTarget: Boolean = false,
    ): Boolean {
        val trimmed = text.trim()
        val letters = trimmed.filter { it.isLetter() }
        if (letters.length < 2) return false
        if (letters.length <= 2 && letters.lowercase().toSet().size <= 1) return false
        if (RP_AMOUNT_REGEX.containsMatchIn(trimmed)) return false

        val normalizedLabel = trimmed.trimEnd(':').lowercase()
        if (normalizedLabel in EXACT_LABELS) return false
        if (normalizedLabel in EXACT_VALUES) return false
        if (normalizedLabel == "gopay" || normalizedLabel == "qris") return false

        if (BOILERPLATE_SUBSTRINGS.any { normalizedLabel.contains(it) }) return false
        if (PAYMENT_METHOD_REGEX.matches(trimmed)) return false

        if (extractDate(trimmed) != null && NAMED_DATE_REGEX.matches(trimmed)) return false
        if (STRICT_TIME_REGEX.matches(trimmed) || STANDALONE_DOT_TIME_REGEX.matches(trimmed)) {
            return false
        }

        if (!isTransferTarget) {
            if (ADDRESS_PREFIX_REGEX.containsMatchIn(trimmed)) return false
            if (LONG_ACCOUNT_DIGITS_REGEX.containsMatchIn(trimmed)) return false
            if (isReceiptIdOrCode(trimmed)) return false
        }

        return true
    }

    private fun isReceiptIdOrCode(text: String): Boolean {
        if (text.contains(' ')) return false
        val digitCount = text.count { it.isDigit() }
        if (digitCount >= 4) return true
        if (text.length <= 4 && digitCount >= 1) return true
        return false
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
        val RP_AMOUNT_REGEX = Regex("""\bRp\.?\s*([0-9lIoO.,]+)""", RegexOption.IGNORE_CASE)
        val DECIMAL_CENTS_REGEX = Regex("""[.,]\d{2}$""")
        val NON_DIGIT_REGEX = Regex("""\D""")
        val TRANSFER_PREFIX_REGEX = Regex(
            """^(?:Ditransfer|Transfer|Dikirim|Dibayar|Pembayaran)\s+ke\b\s*:?\s*""",
            RegexOption.IGNORE_CASE,
        )
        val ADDRESS_PREFIX_REGEX = Regex(
            """^(?:Jl\.?|Jalan|Gg\.?|Gang|Komp\.?|Perum\.?)\s+""",
            RegexOption.IGNORE_CASE,
        )
        val LONG_ACCOUNT_DIGITS_REGEX = Regex("""\d{6,}""")
        val STRICT_TIME_REGEX = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)\b""")
        val LENIENT_TIME_REGEX = Regex("""\b([01]?\d|2[0-3])[:.]([0-5]\d)\b""")
        val STANDALONE_DOT_TIME_REGEX = Regex(
            """^([01]?\d|2[0-3])\.([0-5]\d)(?:\s*WIB|WITA|WIT)?$""",
            RegexOption.IGNORE_CASE,
        )
        val NAMED_DATE_REGEX = Regex(
            """\b\d{1,2}\s+(?:Jan|Feb|Mar|Apr|Mei|May|Jun|Jul|Agu|Ags|Aug|Sep|Okt|Oct|Nov|Des|Dec)[a-z]*\s+\d{4}\b""",
            RegexOption.IGNORE_CASE,
        )
        val NUMERIC_DATE_REGEX = Regex("""\b\d{1,2}[-/]\d{1,2}[-/]\d{4}\b""")
        val PAYMENT_METHOD_REGEX = Regex(
            """^(?:Tabungan\s+by\s+Jago|Kantong\s+Jago|Jago|GoPay(?:\s+Later|\s+Tabungan)?|BCA|BRI|BNI|Mandiri|BSI|CIMB(?:\s+Niaga)?|Permata|OVO|DANA|ShopeePay|LinkAja)(?:\s+(?:[&+\d]|[^A-Za-z0-9\s])+)?$""",
            RegexOption.IGNORE_CASE,
        )
        val QRIS_LOCATION_HINT_REGEX = Regex(
            """\b(?:JAKARTA|BANDUNG|SURABAYA|MEDAN|SEMARANG|YOGYAKARTA|MAKASSAR|BEKASI|DEPOK|TANGERANG|BOGOR|KOTA|KAB\.?)\b""",
        )
        val TRUNCATED_LOCATION_REGEX = Regex("""\.{1,3}$""")

        val EXACT_LABELS = setOf(
            "rincian transaksi",
            "status",
            "waktu",
            "tanggal",
            "metode pembayaran",
            "id transaksi",
            "order id",
            "id transaksi gojek",
            "acquirer name",
            "merchant name",
            "merchant location",
            "merchant pan",
            "terminal id",
            "customer pan",
            "lokasi jemput",
            "lokasi tujuan",
            "jumlah",
            "biaya admin",
            "total",
        )

        val EXACT_VALUES = setOf(
            "selesai",
            "berhasil",
            "pending",
            "gagal",
            "diproses",
            "gratis",
            "gratis!",
        )

        val BOILERPLATE_SUBSTRINGS = listOf(
            "anda menyimpan",
            "anda hemat",
            "chat dengan cs",
            "dikirim dari app gopay",
            "dapetin gratis",
            "transfer 100x/bulan",
            "aplikasi ringan",
            "kebutuhan finansialmu",
            "harga tercantum",
            "sudah termasuk ppn",
            "download on the",
            "app store",
            "get it on",
            "google play",
        )
    }
}