package com.tirhal.ai.export

/**
 * RFC-4180-style CSV encoder with UTF-8 BOM for spreadsheet compatibility.
 * Every field is quoted so commas, quotes, CR/LF and Arabic text remain intact.
 * Text cells beginning with spreadsheet formula markers are prefixed with an apostrophe.
 * Numeric values (including negative numbers) remain unchanged.
 */
internal object CsvEncoder {
    fun encode(rows: List<List<String>>): ByteArray {
        val text = buildString {
            append('\\uFEFF')
            rows.forEach { row ->
                append(row.joinToString(",") { field ->
                    "\"" + neutralizeFormula(field).replace("\"", "\"\"") + "\""
                })
                append("\\r\\n")
            }
        }
        return text.toByteArray(Charsets.UTF_8)
    }

    private fun neutralizeFormula(field: String): String {
        val firstMeaningfulCharacter = field.trimStart().firstOrNull()
        val startsWithFormulaMarker = firstMeaningfulCharacter in setOf('=', '+', '-', '@')
        val isNumeric = field.trim().isNotEmpty() && field.trim().toDoubleOrNull() != null
        return if (startsWithFormulaMarker && !isNumeric) "'$field" else field
    }
}
