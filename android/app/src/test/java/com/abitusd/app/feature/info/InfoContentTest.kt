package com.abitusd.app.feature.info

import com.abitusd.app.R
import com.abitusd.app.feature.data.domain.RoutineFile
import com.abitusd.app.feature.data.domain.SetsCsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Guards the content of every information sheet: complete, localized and without empty text. */
class InfoContentTest {
    private val names: Map<Int, String> =
        R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private fun texts(folder: String): Map<String, String> {
        val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val result = mutableMapOf<String, String>()
        File("src/main/res/$folder").listFiles { f -> f.name.endsWith(".xml") }.orEmpty().forEach { file ->
            val items = builder.parse(file).getElementsByTagName("string")
            for (i in 0 until items.length) {
                val node = items.item(i)
                result[node.attributes.getNamedItem("name").nodeValue] = unescape(node.textContent)
            }
        }
        return result
    }

    /** What aapt makes of a value: surrounding quotes dropped and the backslash escapes resolved. */
    private fun unescape(raw: String): String =
        raw
            .removeSurrounding("\"")
            .replace("\\n", "\n")
            .replace("\\\"", "\"")
            .replace("\\'", "'")

    private val spanish = texts("values")
    private val english = texts("values-en")

    @Test
    fun everyScreenHasAnInfoSheetWithContent() {
        assertTrue(InfoCatalog.all.size >= MIN_SCREENS)
        InfoCatalog.all.forEach { (screen, info) ->
            assertTrue("$screen has no sections", info.sections.isNotEmpty())
            info.sections.forEach { s ->
                val body = listOfNotNull(s.text).size + s.points.size + s.steps.size
                assertTrue("$screen: section without text", body > 0)
            }
        }
    }

    @Test
    fun noStringIsEmptyInSpanishOrEnglish() {
        InfoCatalog.all.forEach { (screen, info) ->
            info.strings().forEach { id ->
                val name = names.getValue(id)
                assertFalse("$screen: $name empty in es", spanish[name].isNullOrBlank())
                assertFalse("$screen: $name empty in en", english[name].isNullOrBlank())
            }
        }
    }

    @Test
    fun routineImportExplainsTheRealFormatWithAnExample() {
        val info = InfoCatalog.all.getValue("import routine")
        val example = requireNotNull(info.example)
        val code = spanish.getValue(names.getValue(example.code))
        listOf("abitus-d-routine", "\"version\"", "\"name\"", "\"exercises\"", "\"exerciseId\"").forEach {
            assertTrue("example misses $it", code.contains(it))
        }
        assertFalse(english.getValue(names.getValue(example.code)).isBlank())
        assertTrue(InfoCatalog.all.getValue("routines").example != null)
    }

    @Test
    fun theRoutineExampleIsReadByTheRealImporter() {
        listOf(spanish, english).forEach { texts ->
            val example = requireNotNull(InfoCatalog.all.getValue("import routine").example)
            val code = texts.getValue(names.getValue(example.code))
            val known = setOf(PUSH_UP, PULL_UP)
            val read = requireNotNull(RoutineFile.decode(code, known))
            assertEquals(2, read.exercises.size)
            assertEquals(0, read.skipped)
            assertEquals(8, read.exercises.first().targetRepsMin)
            assertEquals(90, read.exercises.first().restSeconds)
            assertEquals(2, read.exercises.last().targetRir)
        }
    }

    @Test
    fun theCsvExampleIsReadByTheRealImporter() {
        listOf(spanish, english).forEach { texts ->
            val example = requireNotNull(InfoCatalog.all.getValue("settings").example)
            val read = requireNotNull(SetsCsv.read(texts.getValue(names.getValue(example.code)), 0L))
            assertEquals(2, read.sets.size)
            assertEquals(0, read.skipped)
            assertEquals(10, read.sets.first().reps)
            assertEquals(8.0, read.sets.first().rpe!!, 0.0)
        }
    }

    @Test
    fun setsCsvSheetListsTheExactHeader() {
        val example = requireNotNull(InfoCatalog.all.getValue("settings").example)
        val header = spanish.getValue(names.getValue(example.code)).lines().first()
        assertEquals(SetsCsv.HEADER.joinToString(","), header)
    }

    private companion object {
        const val MIN_SCREENS = 30
        const val PUSH_UP = "b1d8fb33-2d8e-59f6-9109-6665a040fc44"
        const val PULL_UP = "e61ef84f-3ffd-5cbe-852d-d0c2859baa47"
    }
}
