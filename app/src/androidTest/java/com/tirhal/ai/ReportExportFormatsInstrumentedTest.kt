package com.tirhal.ai

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tirhal.ai.export.ReportExporters
import com.tirhal.ai.export.ReportFormat
import com.tirhal.ai.export.TarhalExportBranding
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

@RunWith(AndroidJUnit4::class)
class ReportExportFormatsInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val rows = listOf(
        listOf("رقم الحجز", "اسم العميل", "الإجمالي"),
        listOf("TR-001", "أحمد علي", "125.50"),
        listOf("TR-002", "سارة محمد", "89.00")
    )

    @Test
    fun pdfExportProducesReadablePdfWithVerifiedOfficialLogo() {
        val output = ByteArrayOutputStream()
        ReportExporters.write(context, ReportFormat.PDF, rows, output)
        val bytes = output.toByteArray()
        assertTrue(bytes.size > 1000)
        assertTrue(bytes.copyOfRange(0, 4).toString(Charsets.US_ASCII) == "%PDF")
        TarhalExportBranding.requireOfficialLogo(TarhalExportBranding.readOfficialLogo(context))
    }

    @Test
    fun excelAndWordEmbedVerifiedTarhalLogoAndArabicContent() {
        listOf(ReportFormat.EXCEL, ReportFormat.WORD).forEach { format ->
            val output = ByteArrayOutputStream()
            ReportExporters.write(context, format, rows, output)
            val entries = unzip(output.toByteArray())
            val logoPath = if (format == ReportFormat.EXCEL) "xl/media/tarhal-logo.png" else "word/media/tarhal-logo.png"
            assertTrue("Missing official logo in ${format.label}", entries.containsKey(logoPath))
            assertTrue(entries.getValue(logoPath).isNotEmpty())
            assertTrue("Embedded logo is not a decodable PNG", BitmapFactory.decodeByteArray(entries.getValue(logoPath), 0, entries.getValue(logoPath).size) != null)
            val document = entries.filterKeys { it.endsWith(".xml") }.values.joinToString("\n") { it.toString(Charsets.UTF_8) }
            assertTrue(document.contains("أحمد علي"))
            assertTrue(document.contains("ترحال"))
        }
    }

    @Test
    fun invalidOfficialLogoIsRejected() {
        var rejected = false
        try {
            TarhalExportBranding.requireOfficialLogo(byteArrayOf(1, 2, 3))
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue("Invalid logo must stop branded export", rejected)
    }

    private fun unzip(bytes: ByteArray): Map<String, ByteArray> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes()
                zip.closeEntry()
            }
        }
        return entries
    }
}
