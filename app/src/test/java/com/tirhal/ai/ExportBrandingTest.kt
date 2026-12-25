package com.tirhal.ai

import com.tirhal.ai.export.TarhalExportBranding
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class ExportBrandingTest {
    private fun officialLogo(): ByteArray =
        javaClass.getResourceAsStream("/tarhal-logo-original.webp")?.use { it.readBytes() }
            ?: error("Official logo test fixture is missing")

    @Test
    fun officialLogoFixtureMatchesApprovedSha256() {
        TarhalExportBranding.requireOfficialLogo(officialLogo())
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLogoBlocksExport() {
        TarhalExportBranding.requireOfficialLogo("not-the-official-logo".toByteArray())
    }

    @Test
    fun backupMetadataEmbedsOriginalLogoWithoutChangingItsBytes() {
        val logo = officialLogo()
        val metadata = TarhalExportBranding.createBackupMetadata(logo)
        val logoMetadata = metadata.getJSONObject("logo")
        assertEquals(TarhalExportBranding.OFFICIAL_LOGO_SHA256, logoMetadata.getString("sha256"))
        assertEquals(TarhalExportBranding.OFFICIAL_LOGO_FILE_NAME, logoMetadata.getString("fileName"))
        assertTrue(java.util.Base64.getDecoder().decode(logoMetadata.getString("base64")).contentEquals(logo))
    }

    @Test
    fun csvBundleContainsCsvOriginalLogoAndManifest() {
        val logo = officialLogo()
        val output = ByteArrayOutputStream()
        TarhalExportBranding.writeCsvBundle("Booking,Status\nB-1,Confirmed\n", logo, output)

        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(output.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes()
                zip.closeEntry()
            }
        }

        val logoPath = "brand/${TarhalExportBranding.OFFICIAL_LOGO_FILE_NAME}"
        assertTrue(entries.containsKey("report/tarhal-report.csv"))
        assertTrue(entries.containsKey(logoPath))
        assertTrue(entries.containsKey("brand/manifest.json"))
        assertTrue(entries.getValue(logoPath).contentEquals(logo))
        assertTrue(entries.getValue("report/tarhal-report.csv").toString(Charsets.UTF_8).startsWith("Booking,Status"))
        val manifest = JSONObject(entries.getValue("brand/manifest.json").toString(Charsets.UTF_8))
        assertEquals(TarhalExportBranding.OFFICIAL_LOGO_SHA256, manifest.getString("logoSha256"))
        assertFalse(manifest.getString("reportFile").isBlank())
    }
}
