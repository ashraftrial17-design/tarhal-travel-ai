package com.tirhal.ai.export

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ReportFormat(val extension: String, val mimeType: String, val label: String) {
    EXCEL("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "Excel"),
    WORD("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Word"),
    PDF("pdf", "application/pdf", "PDF"),
    CSV("csv", "text/csv", "CSV")
}

internal object ReportExporters {
    fun write(format: ReportFormat, rows: List<List<String>>, output: OutputStream) {
        require(rows.isNotEmpty()) { "لا توجد بيانات لتصديرها" }
        when (format) {
            ReportFormat.CSV -> output.write(CsvEncoder.encode(rows))
            ReportFormat.EXCEL -> writeXlsx(rows, output)
            ReportFormat.WORD -> writeDocx(rows, output)
            ReportFormat.PDF -> writePdf(rows, output)
        }
        output.flush()
    }

    private fun writeXlsx(rows: List<List<String>>, output: OutputStream) {
        ZipOutputStream(output).use { z ->
            z.text("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""")
            z.text("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            z.text("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="تقرير ترحال" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            z.text("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""")
            val sheet = buildString {
                append("""<?xml version="1.0" encoding="UTF-8"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetViews><sheetView rightToLeft="1" workbookViewId="0"/></sheetViews><sheetData>""")
                rows.forEachIndexed { ri, row ->
                    append("<row r=\"${ri + 1}\">")
                    row.forEachIndexed { ci, value ->
                        append("<c r=\"${column(ci + 1)}${ri + 1}\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${xml(value)}</t></is></c>")
                    }
                    append("</row>")
                }
                append("</sheetData></worksheet>")
            }
            z.text("xl/worksheets/sheet1.xml", sheet)
        }
    }

    private fun writeDocx(rows: List<List<String>>, output: OutputStream) {
        ZipOutputStream(output).use { z ->
            z.text("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>""")
            z.text("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>""")
            val body = buildString {
                append("""<?xml version="1.0" encoding="UTF-8"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
                append(paragraph("ترحال AI — تقرير الحجوزات", true))
                append("""<w:tbl><w:tblPr><w:bidiVisual/><w:tblBorders><w:top w:val="single" w:sz="4"/><w:left w:val="single" w:sz="4"/><w:bottom w:val="single" w:sz="4"/><w:right w:val="single" w:sz="4"/><w:insideH w:val="single" w:sz="4"/><w:insideV w:val="single" w:sz="4"/></w:tblBorders></w:tblPr>""")
                rows.forEachIndexed { index, row ->
                    append("<w:tr>")
                    row.forEach { cell -> append(wordCell(cell, index == 0)) }
                    append("</w:tr>")
                }
                append("</w:tbl>")
                append("""<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="900" w:right="900" w:bottom="900" w:left="900"/></w:sectPr></w:body></w:document>""")
            }
            z.text("word/document.xml", body)
        }
    }

    private fun paragraph(value: String, bold: Boolean): String {
        val boldXml = if (bold) "<w:b/>" else ""
        return "<w:p><w:pPr><w:bidi/></w:pPr><w:r><w:rPr>$boldXml<w:rtl/><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\" w:cs=\"Arial\"/></w:rPr><w:t xml:space=\"preserve\">${xml(value)}</w:t></w:r></w:p>"
    }

    private fun wordCell(value: String, bold: Boolean): String {
        val boldXml = if (bold) "<w:b/>" else ""
        return "<w:tc><w:tcPr><w:tcW w:w=\"2400\" w:type=\"dxa\"/></w:tcPr><w:p><w:pPr><w:bidi/></w:pPr><w:r><w:rPr>$boldXml<w:rtl/><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\" w:cs=\"Arial\"/></w:rPr><w:t xml:space=\"preserve\">${xml(value)}</w:t></w:r></w:p></w:tc>"
    }

    private fun writePdf(rows: List<List<String>>, output: OutputStream) {
        val pdf = PdfDocument()
        val width = 595
        val height = 842
        val margin = 36
        val regular = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 11f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
        val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 18f; typeface = Typeface.create("sans-serif", Typeface.BOLD) }
        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber).create())
        var y = margin
        fun draw(value: String, paint: TextPaint) {
            val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width - margin * 2)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setTextDirection(android.text.TextDirectionHeuristics.RTL)
                .setIncludePad(true).build()
            if (y + layout.height > height - margin) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber).create())
                y = margin
            }
            page.canvas.save()
            page.canvas.translate(margin.toFloat(), y.toFloat())
            layout.draw(page.canvas)
            page.canvas.restore()
            y += layout.height + 10
        }
        draw("ترحال AI — تقرير الحجوزات", title)
        rows.forEach { draw(it.joinToString("     |     "), regular) }
        pdf.finishPage(page)
        pdf.writeTo(output)
        pdf.close()
    }

    private fun column(number: Int): String {
        var n = number
        val result = StringBuilder()
        while (n > 0) { result.insert(0, ('A'.code + (n - 1) % 26).toChar()); n = (n - 1) / 26 }
        return result.toString()
    }

    private fun xml(value: String) = value.replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")

    private fun ZipOutputStream.text(path: String, value: String) {
        putNextEntry(ZipEntry(path)); write(value.toByteArray(Charsets.UTF_8)); closeEntry()
    }
}
