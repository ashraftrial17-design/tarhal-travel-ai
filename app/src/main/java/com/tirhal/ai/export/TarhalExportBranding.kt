package com.tirhal.ai.export

import android.content.Context
import com.tirhal.ai.R
import org.json.JSONObject
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Single source of truth for Tarhal export branding.
 * The official WebP bytes are bundled without conversion and verified before export.
 */
object TarhalExportBranding {
    const val OFFICIAL_LOGO_SHA256 = "b10d348e0f36a2d9e67d0ec1d5e06f69cf94742b7a24d5075dd8f0a4dfa8f3da"
    const val OFFICIAL_LOGO_FILE_NAME = "tarhal-logo-original.webp"
    const val OFFICIAL_LOGO_MIME_TYPE = "image/webp"
    private const val BASE64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    fun readOfficialLogo(context: Context): ByteArray {
        val bytes = context.resources.openRawResource(R.raw.tarhal_logo_original).use { it.readBytes() }
        requireOfficialLogo(bytes)
        return bytes
    }

    fun requireOfficialLogo(bytes: ByteArray) {
        require(bytes.isNotEmpty()) { "الشعار الرسمي غير موجود؛ تم إيقاف التصدير." }
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        require(actual == OFFICIAL_LOGO_SHA256) {
            "ملف الشعار لا يطابق الأصل المعتمد؛ تم إيقاف التصدير."
        }
    }

    private fun encodeBase64(bytes: ByteArray): String {
        val output = StringBuilder(((bytes.size + 2) / 3) * 4)
        var index = 0
        while (index < bytes.size) {
            val first = bytes[index].toInt() and 0xff
            val hasSecond = index + 1 < bytes.size
            val hasThird = index + 2 < bytes.size
            val second = if (hasSecond) bytes[index + 1].toInt() and 0xff else 0
            val third = if (hasThird) bytes[index + 2].toInt() and 0xff else 0
            output.append(BASE64_ALPHABET[first ushr 2])
            output.append(BASE64_ALPHABET[((first and 0x03) shl 4) or (second ushr 4)])
            output.append(if (hasSecond) BASE64_ALPHABET[((second and 0x0f) shl 2) or (third ushr 6)] else '=')
            output.append(if (hasThird) BASE64_ALPHABET[third and 0x3f] else '=')
            index += 3
        }
        return output.toString()
    }

    /** Additive metadata leaves the existing clients/trips/bookings restore contract unchanged. */
    fun createBackupMetadata(logoBytes: ByteArray): JSONObject {
        requireOfficialLogo(logoBytes)
        return JSONObject().apply {
            put("schema", "tarhal-export-branding/v1")
            put("logo", JSONObject().apply {
                put("fileName", OFFICIAL_LOGO_FILE_NAME)
                put("mimeType", OFFICIAL_LOGO_MIME_TYPE)
                put("sha256", OFFICIAL_LOGO_SHA256)
                put("base64", encodeBase64(logoBytes))
            })
        }
    }

    /**
     * CSV has no standard image embedding. Keep it valid as a CSV entry and
     * package it with the original logo and manifest in a ZIP container.
     * This method owns and closes the supplied output stream.
     */
    fun writeCsvBundle(csvText: String, logoBytes: ByteArray, outputStream: OutputStream) {
        requireOfficialLogo(logoBytes)
        ZipOutputStream(outputStream).use { zip ->
            zip.putNextEntry(ZipEntry("report/tarhal-report.csv"))
            zip.write(csvText.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("brand/$OFFICIAL_LOGO_FILE_NAME"))
            zip.write(logoBytes)
            zip.closeEntry()

            val manifest = JSONObject().apply {
                put("schema", "tarhal-export-branding/v1")
                put("logoFile", "brand/$OFFICIAL_LOGO_FILE_NAME")
                put("logoMimeType", OFFICIAL_LOGO_MIME_TYPE)
                put("logoSha256", OFFICIAL_LOGO_SHA256)
                put("reportFile", "report/tarhal-report.csv")
            }
            zip.putNextEntry(ZipEntry("brand/manifest.json"))
            zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            zip.finish()
        }
    }
}
