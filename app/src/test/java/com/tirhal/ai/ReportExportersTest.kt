package com.tirhal.ai

import com.tirhal.ai.export.ReportExporters
import com.tirhal.ai.export.ReportFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class ReportExportersTest {
    private val rows = listOf(
        listOf("رقم الحجز", "اسم العميل", "الإجمالي"),
        listOf("TR-001", "أحمد علي & <اختبار>", "125.50"),
        listOf("TR-002", "صيغة نصية", "=1+1")
    )
    // Package writer tests use inert fixture bytes. Production exports only pass the
    // official logo after TarhalExportBranding has verified its SHA-256.
    private val logoFixture = byteArrayOf(0x50, 0x4e, 0x47, 0x01, 0x02)

    @Test
    fun createsExcelWorkbookWithArabicRightToLeftSheetAndLogoPart() {
        val output = ByteArrayOutputStream()
        ReportExporters.writeForTest(ReportFormat.EXCEL, rows, logoFixture, output)
        val entries = unzip(output.toByteArray())
        assertTrue(entries.keys.containsAll(listOf(
            "[Content_Types].xml", "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels", "xl/worksheets/sheet1.xml",
            "xl/worksheets/_rels/sheet1.xml.rels", "xl/drawings/drawing1.xml",
            "xl/drawings/_rels/drawing1.xml.rels", "xl/media/tarhal-logo.png"
        )))
        val sheet = entries.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheet.contains("rightToLeft=\"1\""))
        assertTrue(sheet.contains("أحمد علي &amp; &lt;اختبار&gt;"))
        assertTrue(sheet.contains("TR-001"))
        assertTrue(sheet.contains("r=\"A8\""))
        assertTrue(sheet.contains("t=\"inlineStr\""))
        assertTrue(entries.getValue("xl/media/tarhal-logo.png").isNotEmpty())
    }

    @Test
    fun createsWordDocumentWithRightToLeftTableAndEmbeddedLogo() {
        val output = ByteArrayOutputStream()
        ReportExporters.writeForTest(ReportFormat.WORD, rows, logoFixture, output)
        val entries = unzip(output.toByteArray())
        assertTrue(entries.containsKey("word/document.xml"))
        assertTrue(entries.containsKey("word/_rels/document.xml.rels"))
        assertTrue(entries.containsKey("word/media/tarhal-logo.png"))
        val document = entries.getValue("word/document.xml")
        assertTrue(document.contains("<w:bidi/>"))
        assertTrue(document.contains("<w:rtl/>"))
        assertTrue(document.contains("<w:tbl>"))
        assertTrue(document.contains("أحمد علي &amp; &lt;اختبار&gt;"))
        assertTrue(entries.getValue("word/media/tarhal-logo.png").isNotEmpty())
    }

    @Test
    fun allOfficeXmlPartsAreWellFormed() {
        listOf(ReportFormat.EXCEL, ReportFormat.WORD).forEach { format ->
            val output = ByteArrayOutputStream()
            ReportExporters.writeForTest(format, rows, logoFixture, output)
            val entries = unzip(output.toByteArray())
            entries.filterKeys { it.endsWith(".xml") || it.endsWith(".rels") }
                .forEach { (path, xml) ->
                    try {
                        DocumentBuilderFactory.newInstance().newDocumentBuilder()
                            .parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
                    } catch (error: Exception) {
                        throw AssertionError("Invalid OpenXML part: $path", error)
                    }
                }
        }
    }

    @Test
    fun keepsCsvAvailableAndDoesNotWrapValuesAsSpreadsheetFormulas() {
        assertEquals("xlsx", ReportFormat.EXCEL.extension)
        assertEquals("docx", ReportFormat.WORD.extension)
        assertEquals("pdf", ReportFormat.PDF.extension)
        val output = ByteArrayOutputStream()
        ReportExporters.writeForTest(ReportFormat.CSV, rows, logoFixture, output)
        val csv = output.toString("UTF-8")
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("=1+1"))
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
