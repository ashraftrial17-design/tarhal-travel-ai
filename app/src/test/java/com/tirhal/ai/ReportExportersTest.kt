package com.tirhal.ai

import com.tirhal.ai.export.ReportExporters
import com.tirhal.ai.export.ReportFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class ReportExportersTest {
    private val rows = listOf(
        listOf("رقم الحجز", "اسم العميل", "الإجمالي"),
        listOf("TR-001", "أحمد علي", "125.50")
    )

    @Test
    fun createsExcelOpenXmlWorkbookWithArabicRightToLeftSheet() {
        val output = ByteArrayOutputStream()
        ReportExporters.write(ReportFormat.EXCEL, rows, output)
        val entries = unzip(output.toByteArray())
        assertTrue(entries.keys.containsAll(listOf(
            "[Content_Types].xml", "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels", "xl/worksheets/sheet1.xml"
        )))
        val sheet = entries.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheet.contains("rightToLeft=\"1\""))
        assertTrue(sheet.contains("أحمد علي"))
        assertTrue(sheet.contains("TR-001"))
    }

    @Test
    fun createsWordDocumentWithRightToLeftArabicParagraphs() {
        val output = ByteArrayOutputStream()
        ReportExporters.write(ReportFormat.WORD, rows, output)
        val entries = unzip(output.toByteArray())
        assertTrue(entries.containsKey("word/document.xml"))
        val document = entries.getValue("word/document.xml")
        assertTrue(document.contains("<w:bidi/>"))
        assertTrue(document.contains("<w:rtl/>"))
        assertTrue(document.contains("أحمد علي"))
    }

    @Test
    fun keepsCsvAsExistingExportOption() {
        assertEquals("xlsx", ReportFormat.EXCEL.extension)
        assertEquals("docx", ReportFormat.WORD.extension)
        assertEquals("pdf", ReportFormat.PDF.extension)
        val output = ByteArrayOutputStream()
        ReportExporters.write(ReportFormat.CSV, rows, output)
        assertTrue(output.toString("UTF-8").startsWith("\uFEFF"))
    }

    private fun unzip(bytes: ByteArray): Map<String, String> {
        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
            }
        }
        return entries
    }
}
