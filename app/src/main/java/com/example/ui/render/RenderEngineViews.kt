package com.example.ui.render

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schema
import androidx.compose.material.icons.outlined.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.domain.model.CodeExample
import com.example.domain.model.DiagramSpec
import com.example.ui.theme.CodeBackgroundDark
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeNumber
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherColors

@Composable
fun CodeBlockCard(
    example: CodeExample,
    modifier: Modifier = Modifier,
    onTryInEditor: (() -> Unit)? = null
) {
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val extendedColors = LocalAetherColors.current
    var copied by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = extendedColors.codeBackground,
        border = BorderStroke(1.dp, extendedColors.subtleBorder.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = example.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeKeyword
                    )
                    Text(
                        text = example.language.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = CodeComment
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onTryInEditor != null) {
                        IconButton(onClick = onTryInEditor) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = "Ouvrir dans l'éditeur",
                                tint = CodeKeyword
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(example.code))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            copied = true
                        }
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = "Copier le code",
                            tint = if (copied) CodeString else CodeText
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = highlightSyntax(example.code),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            }
            if (example.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = example.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CodeText.copy(alpha = 0.85f)
                )
            }
            if (example.expectedOutput.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CodeBackgroundDark.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = "Sortie : ${example.expectedOutput}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = CodeString,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DiagramFlowCard(
    diagram: DiagramSpec,
    modifier: Modifier = Modifier
) {
    val extended = LocalAetherColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = diagram.altDescription },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extended.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schema,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = diagram.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                diagram.nodes.forEachIndexed { index, node ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (node.isHighlighted) extended.orangeLight else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (node.isHighlighted) 1.5.dp else 1.dp,
                            color = if (node.isHighlighted) MaterialTheme.colorScheme.primary else extended.subtleBorder
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = node.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (node.isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (node.subLabel.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = node.subLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (index < diagram.nodes.lastIndex) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "vers",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = diagram.altDescription,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxedHtmlPreviewCard(
    title: String,
    htmlBody: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalAetherColors.current
    val bgHex = if (extended.isDark) "#1A1A1A" else "#FFFFFF"
    val fgHex = if (extended.isDark) "#F5F5F5" else "#1A1A1A"
    val wrappedHtml = remember(htmlBody, bgHex, fgHex) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            body { margin: 0; padding: 12px; background: $bgHex; color: $fgHex; font-family: sans-serif; }
          </style>
        </head>
        <body>$htmlBody</body>
        </html>
        """.trimIndent()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Web,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.small)
                    .border(1.dp, extended.subtleBorder, MaterialTheme.shapes.small)
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewClient = WebViewClient()
                            settings.apply {
                                javaScriptEnabled = false
                                allowFileAccess = false
                                allowContentAccess = false
                                cacheMode = WebSettings.LOAD_NO_CACHE
                                setSupportZoom(false)
                            }
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(null, wrappedHtml, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

fun highlightSyntax(code: String): AnnotatedString {
    val keywords = setOf(
        "def", "return", "if", "elif", "else", "for", "while", "in", "range", "print",
        "True", "False", "None", "and", "or", "not", "const", "let", "var", "val",
        "fun", "data", "class", "println", "null", "import", "true", "false"
    )
    return buildAnnotatedString {
        code.lines().forEachIndexed { lineIdx, line ->
            if (lineIdx > 0) append("\n")
            val trimmed = line.trimStart()
            if (trimmed.startsWith("#") || trimmed.startsWith("//") || trimmed.startsWith("<!--")) {
                withStyle(SpanStyle(color = CodeComment)) { append(line) }
            } else {
                var i = 0
                while (i < line.length) {
                    val ch = line[i]
                    if (ch == '"' || ch == '\'' || ch == '`') {
                        val quote = ch
                        var end = i + 1
                        while (end < line.length && line[end] != quote) {
                            if (line[end] == '\\' && end + 1 < line.length) end += 2 else end++
                        }
                        if (end < line.length) end++
                        withStyle(SpanStyle(color = CodeString)) {
                            append(line.substring(i, end))
                        }
                        i = end
                    } else if (ch.isLetter() || ch == '_') {
                        var end = i + 1
                        while (end < line.length && (line[end].isLetterOrDigit() || line[end] == '_')) end++
                        val word = line.substring(i, end)
                        if (word in keywords) {
                            withStyle(SpanStyle(color = CodeKeyword, fontWeight = FontWeight.Medium)) { append(word) }
                        } else {
                            withStyle(SpanStyle(color = CodeText)) { append(word) }
                        }
                        i = end
                    } else if (ch.isDigit()) {
                        var end = i + 1
                        while (end < line.length && (line[end].isDigit() || line[end] == '.')) end++
                        withStyle(SpanStyle(color = CodeNumber)) { append(line.substring(i, end)) }
                        i = end
                    } else {
                        withStyle(SpanStyle(color = CodeText)) { append(ch) }
                        i++
                    }
                }
            }
        }
    }
}
