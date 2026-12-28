package com.tirhal.ai.export

/**
 * RFC-4180-style CSV encoder with UTF-8 BOM for spreadsheet compatibility.
 * Every field is quoted so commas, quotes, CR/LF and Arabic text remain intact.
 */
internal object CsvEncoder {
    fun encode(rows: List<List<String>>): ByteArray {
        val text = buildString {
            append('\uFEFF')
            rows.forEach { row ->
                append(row.joinToString(",") { field ->
                    "\"${field.replace("\"", "\"\"")}\""
                })
                append("\r\n")
            }
        }
        return text.toByteArray(Charsets.UTF_8)
    }
}
