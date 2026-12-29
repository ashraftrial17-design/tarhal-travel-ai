package com.tirhal.ai

import com.tirhal.ai.export.CsvEncoder
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvEncoderTest {
    @Test
    fun quotesCommasQuotesAndMultilineFieldsAndKeepsArabic() {
        val bytes = CsvEncoder.encode(
            listOf(
                listOf("العميل", "الملاحظة"),
                listOf("أحمد، علي", "قال \"مرحباً\"\\nثم غادر")
            )
        )
        val actual = bytes.toString(Charsets.UTF_8)
        assertEquals(
            "\\uFEFF\"العميل\",\"الملاحظة\"\\r\\n\"أحمد، علي\",\"قال \"\"مرحباً\"\"\\nثم غادر\"\\r\\n",
            actual
        )
    }

    @Test
    fun neutralizesFormulaMarkersAfterLeadingWhitespaceAndKeepsNumbers() {
        val bytes = CsvEncoder.encode(
            listOf(listOf("=1+1", " @SUM(A1:A2)", "\\t=1+1", "+cmd", "-أحمد", "@cmd", "-12.5", "-1e3", ""))
        )
        assertEquals(
            "\\uFEFF\"'=1+1\",\"' @SUM(A1:A2)\",\"'\\t=1+1\",\"'+cmd\",\"'-أحمد\",\"'@cmd\",\"-12.5\",\"-1e3\",\"\"\\r\\n",
            bytes.toString(Charsets.UTF_8)
        )
    }

    @Test
    fun emitsUtf8BomForSpreadsheetCompatibility() {
        val bytes = CsvEncoder.encode(listOf(listOf("اسم العميل")))
        assertEquals(0xEF, bytes[0].toInt() and 0xFF)
        assertEquals(0xBB, bytes[1].toInt() and 0xFF)
        assertEquals(0xBF, bytes[2].toInt() and 0xFF)
    }
}
