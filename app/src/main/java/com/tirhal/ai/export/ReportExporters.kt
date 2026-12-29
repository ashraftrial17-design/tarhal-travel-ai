package com.tirhal.ai.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.ByteArrayOutputStream
import java.io.FilterOutputStream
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
    fun write(context: Context, format: ReportFormat, rows: List<List<String>>, output: OutputStream) {
        require(rows.isNotEmpty()) { "لا توجد بيانات لتصديرها" }
        if (format == ReportFormat.CSV) {
            output.write(CsvEncoder.encode(rows))
            output.flush()
            return
        }
        val logoBytes = TarhalExportBranding.readOfficialLogo(context)
        val logo = BitmapFactory.decodeByteArray(logoBytes, 0, logoBytes.size)
            ?: error("تعذر قراءة الشعار الرسمي؛ تم إيقاف التصدير.")
        val png = ByteArrayOutputStream().use { buffer ->
            check(logo.compress(Bitmap.CompressFormat.PNG, 100, buffer))
            buffer.toByteArray()
        }
        writeInternal(format, rows, png, logo, output)
    }

    internal fun writeForTest(format: ReportFormat, rows: List<List<String>>, logoPng: ByteArray, output: OutputStream) {
        require(rows.isNotEmpty()) { "لا توجد بيانات لتصديرها" }
        writeInternal(format, rows, logoPng, null, output)
    }

    private fun writeInternal(format: ReportFormat, rows: List<List<String>>, logoPng: ByteArray, logo: Bitmap?, output: OutputStream) {
        when (format) {
            ReportFormat.CSV -> {
                output.write(CsvEncoder.encode(rows))
                output.flush()
            }
            ReportFormat.EXCEL -> writeXlsx(rows, logoPng, output)
            ReportFormat.WORD -> writeDocx(rows, logoPng, output)
            ReportFormat.PDF -> {
                writePdf(rows, requireNotNull(logo) { "PDF export requires the verified official logo bitmap" }, output)
                output.flush()
            }
        }
    }

    private fun writeXlsx(rows: List<List<String>>, logoPng: ByteArray, output: OutputStream) {
        ZipOutputStream(NonClosingOutputStream(output)).use { z ->
            z.text("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Default Extension="png" ContentType="image/png"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""")
            z.text("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            z.text("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="تقرير ترحال" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            z.text("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""")
            val sheet = buildString {
                append("""<?xml version="1.0" encoding="UTF-8"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheetViews><sheetView rightToLeft="1" workbookViewId="0"/></sheetViews><sheetData>""")
                rows.forEachIndexed { ri, row ->
                    val excelRow = ri + 8
                    append("<row r=\"$excelRow\">")
                    row.forEachIndexed { ci, value ->
                        append("<c r=\"${column(ci + 1)}$excelRow\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${xml(value)}</t></is></c>")
                    }
                    append("</row>")
                }
                append("""</sheetData><drawing r:id="rId1"/></worksheet>""")
            }
            z.text("xl/worksheets/sheet1.xml", sheet)
            z.text("xl/worksheets/_rels/sheet1.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/drawing" Target="../drawings/drawing1.xml"/></Relationships>""")
            z.text("xl/drawings/drawing1.xml", """<?xml version="1.0" encoding="UTF-8"?><xdr:wsDr xmlns:xdr="http://schemas.openxmlformats.org/drawingml/2006/spreadsheetDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><xdr:oneCellAnchor><xdr:from><xdr:col>0</xdr:col><xdr:colOff>0</xdr:colOff><xdr:row>0</xdr:row><xdr:rowOff>0</xdr:rowOff></xdr:from><xdr:ext cx="1800000" cy="1347656"/><xdr:pic><xdr:nvPicPr><xdr:cNvPr id="1" name="Tarhal Official Logo"/><xdr:cNvPicPr/></xdr:nvPicPr><xdr:blipFill><a:blip r:embed="rId1"/><a:stretch><a:fillRect/></a:stretch></xdr:blipFill><xdr:spPr><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></xdr:spPr></xdr:pic><xdr:clientData/></xdr:oneCellAnchor></xdr:wsDr>""")
            z.text("xl/drawings/_rels/drawing1.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="../media/tarhal-logo.png"/></Relationships>""")
            z.bytes("xl/media/tarhal-logo.png", logoPng)
        }
    }

    private fun writeDocx(rows: List<List<String>>, logoPng: ByteArray, output: OutputStream) {
        ZipOutputStream(output).use { z ->
            z.text("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Default Extension="png" ContentType="image/png"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>""")
            z.text("_rels/.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>""")
            val body = buildString {
                append("""<?xml version="1.0" encoding="UTF-8"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture"><w:body>""")
                append(logoParagraph())
                append(paragraph("ترحال AI — تقرير الحجوزات", true))
                append("""<w:tbl><w:tblPr><w:bidiVisual/><w:tblBorders><w:top w:val="single" w:sz="4"/><w:left w:val="single" w:sz="4"/><w:bottom w:val="single" w:sz="4"/><w:right w:val="single" w:sz="4"/><w:insideH w:val="single" w:sz="4"/><w:insideV w:val="single" w:sz="4"/></w:tblBorders></w:tblPr>""")
                val columns = rows.maxOfOrNull { it.size } ?: 0
                if (columns > 0) {
                    append("<w:tblGrid>")
                    repeat(columns) { append("<w:gridCol w:w=\"1800\"/>") }
                    append("</w:tblGrid>")
                }
                rows.forEachIndexed { index, row ->
                    append("<w:tr>")
                    row.forEach { cell -> append(wordCell(cell, index == 0)) }
                    append("</w:tr>")
                }
                append("</w:tbl>")
                append("""<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="900" w:right="900" w:bottom="900" w:left="900"/></w:sectPr></w:body></w:document>""")
            }
            z.text("word/document.xml", body)
            z.text("word/_rels/document.xml.rels", """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/tarhal-logo.png"/></Relationships>""")
            z.bytes("word/media/tarhal-logo.png", logoPng)
        }
    }

    private fun logoParagraph(): String =
        """<w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:drawing><wp:inline><wp:extent cx="1900000" cy="1422526"/><wp:docPr id="1" name="Tarhal Official Logo"/><wp:cNvGraphicFramePr/><a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:pic><pic:nvPicPr><pic:cNvPr id="0" name="tarhal-logo.png"/><pic:cNvPicPr/></pic:nvPicPr><pic:blipFill><a:blip r:embed="rId1"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill><pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="1900000" cy="1400000"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r></w:p>"""

    private fun paragraph(value: String, bold: Boolean): String {
        val boldXml = if (bold) "<w:b/>" else ""
        return "<w:p><w:pPr><w:bidi/></w:pPr><w:r><w:rPr>$boldXml<w:rtl/><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\" w:cs=\"Arial\"/></w:rPr><w:t xml:space=\"preserve\">${xml(value)}</w:t></w:r></w:p>"
    }

    private fun wordCell(value: String, bold: Boolean): String {
        val boldXml = if (bold) "<w:b/>" else ""
        return "<w:tc><w:tcPr><w:tcW w:w=\"1800\" w:type=\"dxa\"/></w:tcPr><w:p><w:pPr><w:bidi/></w:pPr><w:r><w:rPr>$boldXml<w:rtl/><w:rFonts w:ascii=\"Arial\" w:hAnsi=\"Arial\" w:cs=\"Arial\"/></w:rPr><w:t xml:space=\"preserve\">${xml(value)}</w:t></w:r></w:p></w:tc>"
    }

    private fun writePdf(rows: List<List<String>>, logo: Bitmap, output: OutputStream) {
        val pdf = PdfDocument()
        try {
            val width = 595
            val height = 842
            val margin = 36
            val regular = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 11f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
            val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 18f; typeface = Typeface.create("sans-serif", Typeface.BOLD) }
            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber).create())
            var y = margin
            fun newPage() {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber).create())
                y = margin
            }
            val logoWidth = 150f
            val logoHeight = logoWidth * logo.height / logo.width
            page.canvas.drawBitmap(logo, null, android.graphics.RectF(margin.toFloat(), y.toFloat(), margin + logoWidth, y + logoHeight), Paint(Paint.ANTI_ALIAS_FLAG))
            y += logoHeight.toInt() + 16
            fun draw(value: String, paint: TextPaint) {
                val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width - margin * 2)
                    .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                    .setTextDirection(android.text.TextDirectionHeuristics.RTL)
                    .setIncludePad(true).build()
                if (y + layout.height > height - margin && y > margin) newPage()
                page.canvas.save()
                page.canvas.translate(margin.toFloat(), y.toFloat())
                layout.draw(page.canvas)
                page.canvas.restore()
                y += layout.height + 10
            }
            draw("ترحال AI — تقرير الحجوزات", title)
            rows.forEach { row -> draw(row.joinToString("     |     "), regular) }
            pdf.finishPage(page)
            pdf.writeTo(output)
        } finally {
            pdf.close()
        }
    }

    private fun column(number: Int): String {
        var n = number
        val result = StringBuilder()
        while (n > 0) { result.insert(0, ('A'.code + (n - 1) % 26).toChar()); n = (n - 1) / 26 }
        return result.toString()
    }

    private fun xml(value: String): String = value
        .filter { it == '\t' || it == '\n' || it == '\r' || it.code >= 0x20 }
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private class NonClosingOutputStream(output: OutputStream) : FilterOutputStream(output) {
        override fun close() {
            flush()
        }
    }

    private fun ZipOutputStream.text(path: String, value: String) {
        putNextEntry(ZipEntry(path)); write(value.toByteArray(Charsets.UTF_8)); closeEntry()
    }

    private fun ZipOutputStream.bytes(path: String, value: ByteArray) {
        putNextEntry(ZipEntry(path)); write(value); closeEntry()
    }
}
