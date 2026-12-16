package id.my.sendiko.fintrack.transaction.core.domain.parser

import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JagoParserTest {

    private val parser = JagoParser()

    @Test
    fun parsesRealJagoTransferReceipt() {
        val rawText = """
            Üago
            EVANSIUS RAFAEL
            SIMBOLON
            Seabank 901843181901
            Rp42.000
            Transaction ID
            261114JAGBIDJAO126969
            Account Source
            MUHAMMAD RIZKY SENDIKO
            Jago 100808450435
            Transaction date & time
            14 Nov 2026, 16:27 WIB
            This receipt is legitimate proof of transaction
            Have a question?
            ES
            Ask Tanya Jago 24/7
        """.trimIndent()

        assertTrue(parser.canHandle(rawText))
        val result = parser.parse(rawText)
        assertEquals("42000", result.amount)
        assertEquals("EVANSIUS RAFAEL SIMBOLON", result.receiver)
        assertEquals("14 Nov 2026, 16:27 WIB", result.date)
        assertEquals(
            LocalDateTime(2026, 11, 14, 16, 27),
            ReceiptDateTimeParser.parseOrFallback(result.date, LocalDateTime(2026, 1, 1, 0, 0)),
        )
    }

    @Test
    fun parsesRealJagoQrisReceiptWithWrappedMerchant() {
        val rawText = """
            JRC (Jagat Raya Chicken),
            BANDUNG
            Rp16.000
            Üago
            Transaction ID
            261110-FKC7-AGUJGP
            Account Source
            MUHAMMAD RIZKY SENDIKO
            Jago 100808450435
            Source Of Fund
            100808450435
            Transaction date & time
            10 Nov 2026, 12:13 WIB
            Acquirer Name
            GoPay
            Fee
            Free
            Merchant PAN
            9360091431383972078
            Customer PAN
            9360054210808450430
            Reference Number
            AAAAAAACXOYG
            Have a question?
            JC
            This receipt is legitimate proof of transaction
            Ask Tanya Jago 24/7
            Success
        """.trimIndent()

        assertTrue(parser.canHandle(rawText))
        val result = parser.parse(rawText)
        assertEquals("16000", result.amount)
        assertEquals("JRC (Jagat Raya Chicken), BANDUNG", result.receiver)
        assertEquals("10 Nov 2026, 12:13 WIB", result.date)
        assertEquals(
            LocalDateTime(2026, 11, 10, 12, 13),
            ReceiptDateTimeParser.parseOrFallback(result.date, LocalDateTime(2026, 1, 1, 0, 0)),
        )
    }

    @Test
    fun parsesRealJagoGenericGopayPaymentWithDotBeforeTime() {
        val rawText = """
            GoPay
            üago
            1320261203121437eco EOtk2 LzID-1
            Rp21.500
            Transaction ID
            1320261203121437ecoEOtk2 LzlD-1
            Account Source
            MUHAMMAD RIZKY SENDIKO
            Jago 100808450435
            Transaction date & time
            03 Dec 2026.19:15 WIB
            Note
            004 - Gopay - Generic Jago payment
            This receipt is legitimate proof of transaction
            Have a question?
            Ask Tanya Jago 24/7
        """.trimIndent()

        assertTrue(parser.canHandle(rawText))
        val result = parser.parse(rawText)
        assertEquals("21500", result.amount)
        assertEquals("GoPay", result.receiver)
        assertEquals("03 Dec 2026, 19:15 WIB", result.date)
        assertEquals(
            LocalDateTime(2026, 12, 3, 19, 15),
            ReceiptDateTimeParser.parseOrFallback(result.date, LocalDateTime(2026, 1, 1, 0, 0)),
        )
    }

    @Test
    fun parsesRealJagoQrisWithConfusableZeroInNominal() {
        val rawText = """
            DJOKAM MOTOR
            Bandung (Kab)
            Rp525.0O00
            Transaction ID
            261216-CDXG-K8YZ9M
            üago
            Account Source
            MUHAMMAD RIZKY SENDIKO
            Jago 100808450435
            Source Of Fund
            100808450435
            Transaction date & time
            16 Dec 2026, 13:46 WIB
            Acquirer Name
            Bank Mandiri
            Fee
            Free
            Merchant PAN
            9360000802121190712
            Customer PAN
            9360054210808450430
            Terminal ID
            A01
            Reference Number
            AAAAAAJQECQS
            Have a question?
            DM
            This receipt is legitimate proof of transaction
            Ask Tanya Jago 24/7
            Success
        """.trimIndent()

        assertTrue(parser.canHandle(rawText))
        val result = parser.parse(rawText)
        assertEquals("525000", result.amount)
        assertEquals("DJOKAM MOTOR", result.receiver)
        assertEquals("16 Dec 2026, 13:46 WIB", result.date)
        assertEquals(
            LocalDateTime(2026, 12, 16, 13, 46),
            ReceiptDateTimeParser.parseOrFallback(result.date, LocalDateTime(2026, 1, 1, 0, 0)),
        )
    }
}
