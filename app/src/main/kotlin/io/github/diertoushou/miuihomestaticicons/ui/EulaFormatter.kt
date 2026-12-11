package io.github.diertoushou.miuihomestaticicons.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

fun formatEulaAnnotatedString(
    rawMarkdown: String,
    headingColor: Color,
    accentColor: Color,
): AnnotatedString {
    val lines = rawMarkdown.lines()
    return buildAnnotatedString {
        var started = false
        for (line in lines) {
            val trimmed = line.trim()
            if (!started) {
                if (trimmed.startsWith("# ") || trimmed.isEmpty() || trimmed.startsWith("**语言") || trimmed.startsWith("**語言") || trimmed.startsWith("**Language") || trimmed.startsWith("**言語") || trimmed.startsWith("**언어")) {
                    continue
                }
                started = true
            }

            when {
                trimmed == "---" -> {
                    append("\n")
                }

                trimmed.startsWith("## ") -> {
                    val heading = trimmed.removePrefix("## ").trim()
                    append("\n")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = headingColor,
                        ),
                    ) {
                        append(heading)
                    }
                    append("\n")
                }

                else -> {
                    val cleanLine = if (trimmed.startsWith("> ")) trimmed.removePrefix("> ") else trimmed
                    appendInlineMarkdown(cleanLine, headingColor, accentColor)
                    append("\n")
                }
            }
        }
    }
}

private fun AnnotatedString.Builder.appendInlineMarkdown(
    text: String,
    headingColor: Color,
    accentColor: Color,
) {
    // Strip markdown link targets: [label](target) -> label
    val withoutLinks = text.replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1")
    // Strip inline code backticks cleanly
    val clean = withoutLinks.replace("`", "")

    var i = 0
    while (i < clean.length) {
        val boldStart = clean.indexOf("**", i)
        if (boldStart < 0) {
            append(clean.substring(i))
            break
        }
        val boldEnd = clean.indexOf("**", boldStart + 2)
        if (boldEnd < 0) {
            append(clean.substring(i))
            break
        }
        if (boldStart > i) {
            append(clean.substring(i, boldStart))
        }
        val boldContent = clean.substring(boldStart + 2, boldEnd)
        withStyle(
            SpanStyle(
                fontWeight = FontWeight.Normal,
                color = if (boldContent.startsWith("与开源") || boldContent.startsWith("與開源") || boldContent.startsWith("Relationship") || boldContent.startsWith("オープンソースライセンス") || boldContent.startsWith("오픈소스 라이선스")) {
                    accentColor
                } else {
                    headingColor
                },
            ),
        ) {
            append(boldContent)
        }
        i = boldEnd + 2
    }
}
