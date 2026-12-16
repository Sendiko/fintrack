package id.my.sendiko.fintrack.transaction.core.domain.parser

import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GopayParserTest {

    private val parser = GopayParser()

    @Test
    fun parsesSpotifyReceiptWithSequentialLines() {
        val rawText = """
            gopay
            Rp29.900
            Spotify
            Rincian transaksi
            Status
            Selesai
            Metode pembayaran
            Tabungan by Jago
            Waktu
            1:07
            Tanggal
            07 Nov 2026
            ID transaksi
            A120261106180740Hn...
            Order ID
            buc6kau74ht8u8isgcc...
            Jumlah
            Rp29.900
            Total
            Rp29.900
            Dikirim dari app GoPay. Dapetin gratis transfer 100x/bulan!
        """.trimIndent()

        assertTrue(parser.canHandle(rawText))
        val result = parser.parse(rawText)
        assertEquals("29900", result.amount)
        assertEquals("Spotify", result.receiver)
        assertEquals("07 Nov 2026 1:07", result.date)
    }

    @Test
    fun parsesTransferReceiptAndStripsPrefix() {
        val rawText = """
            gopay
            ↑
            Rp16.000
            Ditransfer ke Bayu Setya Ajie Perdana Putra
            Tabungan by Jago 100666013502
            Chat dengan CS
            Rincian transaksi
            Status
            Selesai
            Metode pembayaran
            Jago
            Waktu
            13:06
            Tanggal
            11 Nov 2026
            ID transaksi
            0920261111060625F5...
            Jumlah
            Rp16.000
            Biaya admin
            Gratis!
            Total
            Rp16.000
            Harga tercantum sudah termasuk PPN
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("16000", result.amount)
        assertEquals("Bayu Setya Ajie Perdana Putra", result.receiver)
        assertEquals("11 Nov 2026 13:06", result.date)
    }

    @Test
    fun parsesTokopediaReceiptWithColumnSplitBlocks() {
        val rawText = """
            gopay
            oo
            Rp94.700
            Tokopedia
            Rincian transaksi
            Status
            Metode pembayaran
            Waktu
            Tanggal
            ID transaksi
            Order ID
            Selesai
            Jago
            9:14
            13 Nov 2026
            A120261113021401YJX...
            2598158149
            Jumlah
            Total
            Rp94.700
            Rp94.700
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("94700", result.amount)
        assertEquals("Tokopedia", result.receiver)
        assertEquals("13 Nov 2026 9:14", result.date)
    }

    @Test
    fun parsesGoRideReceiptWithSameLineDetails() {
        val rawText = """
            gopay
            Rp13.500
            School of Applied Science Telkom University
            Rincian transaksi
            Status Selesai
            Metode pembayaran Jago
            Waktu 9:26
            Tanggal 13 Nov 2026
            ID transaksi 1120261113021508DG3...
            ID Transaksi Gojek RB-4704138-27040494
            Jumlah Rp13.500
            Total Rp13.500
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("13500", result.amount)
        assertEquals("School of Applied Science Telkom University", result.receiver)
        assertEquals("13 Nov 2026 9:26", result.date)
    }

    @Test
    fun parsesGoFoodReceiptIgnoringStreetAddress() {
        val rawText = """
            gopay
            Rp67.600
            Mie Gacoan, Bojongsoang
            Jl. Bojongsoang, Bojongsoang, Bandung
            Rincian transaksi
            Status
            Metode pembayaran
            Waktu
            Tanggal
            ID transaksi
            ID Transaksi Gojek
            Selesai
            Jago
            20:09
            14 Nov 2026
            12202611141228567nM...
            F-3427282947
            Jumlah Rp67.600
            Total Rp67.600
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("67600", result.amount)
        assertEquals("Mie Gacoan, Bojongsoang", result.receiver)
        assertEquals("14 Nov 2026 20:09", result.date)
    }

    @Test
    fun parsesIndomaretQrisReceiptIgnoringSavingsBanner() {
        val rawText = """
            gopay
            Rp 34.100
            Indomaret
            Anda menyimpan 34
            Rincian transaksi
            Status
            Metode pembayaran
            Waktu
            Tanggal
            ID transaksi
            Order ID
            Selesai
            Jago
            12:08
            15 Nov 2026
            15202611150508028qk...
            TGFO2611151208290102
            Acquirer Name
            Merchant Name
            Merchant Location
            Merchant PAN
            Terminal ID
            Customer PAN
            gopay
            Indomaret
            JAKARTA UTARA
            936009140244106860
            A01
            9360091410041379462
            Jumlah
            Rp34.100
            Total
            Rp34.100
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("34100", result.amount)
        assertEquals("Indomaret", result.receiver)
        assertEquals("15 Nov 2026 12:08", result.date)
    }

    @Test
    fun ignoresStatusBarClockAboveReceiptAndUsesQrisMerchantFallback() {
        val rawText = """
            20:04
            gopay
            Rp 34.100,00
            Anda menyimpan 34
            Rincian transaksi
            Status
            Metode pembayaran
            Waktu
            Tanggal
            Selesai
            Jago
            12.08
            15 Nov 2026
            Acquirer Name
            Merchant Name
            Merchant Location
            gopay
            Indomaret
            JAKARTA UTARA
            Total Rp34.100
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("34100", result.amount)
        assertEquals("Indomaret", result.receiver)
        assertEquals("15 Nov 2026 12:08", result.date)
    }

    @Test
    fun parsesWaktuWithDotSeparatorWhenNextToWaktuLabel() {
        val rawText = """
            20:04
            gopay
            Rp29.900
            Spotify
            Rincian transaksi
            Waktu 1.07
            Tanggal 07 Nov 2026
            Total Rp29.900
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("07 Nov 2026 1:07", result.date)
    }

    @Test
    fun parsesTransferPrefixSplitAcrossTwoLines() {
        val rawText = """
            gopay
            Rp 16.000
            Ditransfer ke
            Bayu Setya Ajie Perdana Putra
            Tabungan by Jago 100666013502
            Rincian transaksi
            Waktu 13:06
            Tanggal 11 Nov 2026
        """.trimIndent()

        val result = parser.parse(rawText)
        assertEquals("16000", result.amount)
        assertEquals("Bayu Setya Ajie Perdana Putra", result.receiver)
        assertEquals("11 Nov 2026 13:06", result.date)
    }

    @Test
    fun receiptDateTimeParserConvertsGopayDateAndTime() {
        val fallback = LocalDateTime(2026, 12, 16, 20, 4)

        assertEquals(
            LocalDateTime(2026, 11, 7, 1, 7),
            ReceiptDateTimeParser.parseOrFallback("07 Nov 2026 1:07", fallback),
        )
        assertEquals(
            LocalDateTime(2026, 11, 13, 9, 14),
            ReceiptDateTimeParser.parseOrFallback("13 Nov 2026 9:14", fallback),
        )
        assertEquals(
            LocalDateTime(2026, 11, 14, 20, 9),
            ReceiptDateTimeParser.parseOrFallback("14 Nov 2026 20:09", fallback),
        )
        assertEquals(
            fallback,
            ReceiptDateTimeParser.parseOrFallback("Unknown Date", fallback),
        )
    }
}
