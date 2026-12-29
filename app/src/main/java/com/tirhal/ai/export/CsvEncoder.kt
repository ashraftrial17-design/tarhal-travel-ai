package com.tirhal.ai.export

/**
 * RFC-4180-style CSV encoder with UTF-8 BOM for spreadsheet compatibility.
 * Every field is quoted so commas, quotes, CR/LF and Arabic text remain intact.
 * Text starting with a formula trigger is prefixed with an apostrophe so spreadsheets
 * do not execute it; plain numbers such as -12.5 are left unchanged.
 */
internal object CsvEncoder {
    fun encode(rows: List<List<String>>): ByteArray {
        val text = buildString {
            append('\uFEFF')
            rows.forEach { row ->
                append(row.joinToString(",") { field ->
                    "\"${neutralizeFormula(field).replace("\"", "\"\"")}\""
                })
                append("\r\n")
            }
        }
        return text.toByteArray(Charsets.UTF_8)
    }

    private fun neutralizeFormula(field: String): String {
        val startsFormula = field.isNotEmpty() && field[0] in "=+-@\t\r"
        return if (startsFormula && field.toDoubleOrNull() == null) "'$field" else field
    }
}
