package com.tirhal.ai

import com.tirhal.ai.export.TarhalExportBranding
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
