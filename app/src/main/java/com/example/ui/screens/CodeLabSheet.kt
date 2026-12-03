package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.model.ProgrammingLanguage
import com.example.ui.components.AiApiKeyNoticeBanner
import com.example.ui.components.InteractiveCodeEditorCard
import com.example.ui.render.SandboxedHtmlPreviewCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherColors
import com.example.ui.viewmodel.CodeLabState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CodeLabScreen(
    codeLab: CodeLabState,
    isCloudAiConnected: Boolean,
    onClose: () -> Unit,
    onOpenApiSettings: () -> Unit = {},
    onCodeChange: (String) -> Unit,
    onLanguageChange: (ProgrammingLanguage) -> Unit,
    onRun: () -> Unit,
    onReview: () -> Unit
) {
    BackHandler(onBack = onClose)
    val extended = LocalAetherColors.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Éditeur & Console", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Fermer l'éditeur"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isCloudAiConnected) {
                    AiApiKeyNoticeBanner(onOpenSettings = onOpenApiSettings)
                }

                if (codeLab.instructions.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = extended.orangeLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = codeLab.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProgrammingLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = codeLab.language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.displayName) }
                        )
                    }
                }

                InteractiveCodeEditorCard(
                    code = codeLab.code,
                    onCodeChange = onCodeChange,
                    languageLabel = codeLab.language.displayName,
                    highlightedLine = codeLab.highlightedLine,
                    onRun = onRun,
                    onAskMentorReview = onReview
                )

                if (codeLab.language == ProgrammingLanguage.HTML_CSS && codeLab.code.isNotBlank()) {
                    SandboxedHtmlPreviewCard(
                        title = "Prévisualisation HTML/CSS",
                        htmlBody = codeLab.code
                    )
                }

                if (codeLab.consoleOutput.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = extended.codeBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Sortie console",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.CodeKeyword
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = codeLab.consoleOutput,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = com.example.ui.theme.CodeString
                            )
                        }
                    }
                }

                if (codeLab.reviewFeedback.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (codeLab.isValid == false) extended.errorContainer else extended.successContainer,
                        border = BorderStroke(1.dp, extended.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = codeLab.reviewFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
