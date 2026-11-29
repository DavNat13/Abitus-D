package com.abitusd.app.feature.legal

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.theme.AppTheme

/** A piece of a bundled Markdown document, ready to draw. */
internal sealed interface LegalBlock {
    data class Heading(
        val text: String,
    ) : LegalBlock

    data class Paragraph(
        val text: String,
        val bullet: Boolean,
    ) : LegalBlock

    /** Table body rows (the header row is dropped); each row is drawn as one list row. */
    data class Table(
        val rows: List<List<String>>,
    ) : LegalBlock
}

/** Parses the small Markdown subset of the legal files: headings, bullets, paragraphs and tables. */
internal fun parseLegal(lines: List<String>): List<LegalBlock> {
    val blocks = mutableListOf<LegalBlock>()
    var table = mutableListOf<List<String>>()

    fun flush() {
        if (table.isNotEmpty()) blocks += LegalBlock.Table(table.drop(1))
        table = mutableListOf()
    }
    lines.map { it.replace("`", "") }.filter { it.isNotBlank() }.forEach { line ->
        when {
            line.startsWith("|---") -> {
                Unit
            }

            line.startsWith("|") -> {
                table += line.split('|').map { it.trim() }.filter { it.isNotEmpty() }
            }

            else -> {
                flush()
                blocks +=
                    when {
                        line.startsWith("## ") -> LegalBlock.Heading(line.removePrefix("## "))
                        line.startsWith("- ") -> LegalBlock.Paragraph(line.removePrefix("- "), bullet = true)
                        else -> LegalBlock.Paragraph(line, bullet = false)
                    }
            }
        }
    }
    flush()
    return blocks
}

@Composable
internal fun LegalBlockView(block: LegalBlock) {
    val colors = AppTheme.colors
    when (block) {
        is LegalBlock.Heading -> {
            Text(
                block.text,
                style = AppTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier =
                    Modifier
                        .semantics {
                            heading()
                        },
            )
        }

        is LegalBlock.Paragraph -> {
            val text = if (block.bullet) BULLET + block.text else block.text
            Text(text, style = AppTheme.typography.body, color = colors.textPrimary)
        }

        is LegalBlock.Table -> {
            GroupList {
                block.rows.forEachIndexed { index, cells ->
                    if (index > 0) GroupDivider()
                    val title = cells.firstOrNull() ?: return@forEachIndexed
                    GroupRow(title, supporting = cells.drop(1).joinToString("\n").ifEmpty { null })
                }
            }
        }
    }
}

private const val BULLET = "• "
