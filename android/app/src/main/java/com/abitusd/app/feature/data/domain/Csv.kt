package com.abitusd.app.feature.data.domain

/** RFC 4180 CSV: comma separated, fields quoted when needed, quotes doubled. Pure. */
object Csv {
    private val BOM = Char(0xFEFF).toString()
    private val SPECIAL = setOf(',', '"', '\n', '\r')

    fun line(fields: List<String>): String =
        fields.joinToString(",") { f -> if (f.any { it in SPECIAL }) "\"" + f.replace("\"", "\"\"") + "\"" else f }

    /** Rows of [text]; quoted fields may hold commas, quotes and line breaks. Blank lines are dropped. */
    fun parse(text: String): List<List<String>> = CsvReader(text.removePrefix(BOM)).read()
}

private class CsvReader(
    private val src: String,
) {
    private val rows = mutableListOf<List<String>>()
    private val row = mutableListOf<String>()
    private val field = StringBuilder()
    private var quoted = false
    private var i = 0

    fun read(): List<List<String>> {
        while (i < src.length) {
            if (quoted) inQuotes(src[i]) else outside(src[i])
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }

    private fun inQuotes(c: Char) {
        when {
            c == '"' && src.getOrNull(i + 1) == '"' -> field.append('"').also { i++ }
            c == '"' -> quoted = false
            else -> field.append(c)
        }
    }

    private fun outside(c: Char) {
        when (c) {
            '"' -> quoted = true
            ',' -> endField()
            '\r' -> if (src.getOrNull(i + 1) != '\n') endRow()
            '\n' -> endRow()
            else -> field.append(c)
        }
    }

    private fun endField() {
        row.add(field.toString())
        field.clear()
    }

    private fun endRow() {
        endField()
        if (row.any { it.isNotEmpty() }) rows.add(row.toList())
        row.clear()
    }
}
