package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.UserProjectRecord
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.components.AiApiKeyNoticeBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InteractiveCodeEditorCard
import com.example.ui.render.SandboxedHtmlPreviewCard
import com.example.ui.theme.LocalAetherColors
import com.example.ui.viewmodel.TutorUiState

@Composable
fun ProjectsScreen(
    state: TutorUiState,
    onProposeProject: () -> Unit,
    onUpdateProjectCode: (UserProjectRecord, String) -> Unit,
    onToggleChecklist: (UserProjectRecord, Int) -> Unit,
    onReviewProject: (UserProjectRecord) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onOpenInCodeLab: (ProgrammingLanguage, String, String) -> Unit,
    onOpenApiSettings: () -> Unit = {}
) {
    val extended = LocalAetherColors.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (state.projects.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (!state.isCloudAiConnected) {
                    AiApiKeyNoticeBanner(onOpenSettings = onOpenApiSettings)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                EmptyStateView(
                    title = "Tu n'as pas encore de projet",
                    description = "Le mentor peut te proposer un mini-projet concret adapté à ton parcours et à tes notions maîtrisées.",
                    primaryCtaLabel = "Me proposer un projet",
                    onPrimaryCta = onProposeProject,
                    ctaTestTag = "projects_empty_propose_button"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 660.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!state.isCloudAiConnected) {
                    item { AiApiKeyNoticeBanner(onOpenSettings = onOpenApiSettings) }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Projets guidés",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = "Mets tes notions en pratique sur du code réel.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        AetherButton(
                            label = "Nouveau",
                            onClick = onProposeProject,
                            variant = AetherButtonVariant.SECONDARY,
                            icon = Icons.Outlined.AutoAwesome,
                            loading = state.isProjectGenerating
                        )
                    }
                }

                items(state.projects, key = { it.id }) { project ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${project.language.displayName} • ${project.status.labelFr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = { onDeleteProject(project.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Supprimer le projet",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = project.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (project.checklistItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Checklist de réalisation",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                project.checklistItems.forEachIndexed { idx, label ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Checkbox(
                                            checked = idx in project.completedChecklistIndices,
                                            onCheckedChange = { onToggleChecklist(project, idx) }
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            InteractiveCodeEditorCard(
                                code = project.code,
                                onCodeChange = { onUpdateProjectCode(project, it) },
                                languageLabel = project.language.displayName,
                                onRun = {
                                    onOpenInCodeLab(project.language, project.code, project.title)
                                },
                                onAskMentorReview = { onReviewProject(project) }
                            )

                            if (project.language == ProgrammingLanguage.HTML_CSS) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SandboxedHtmlPreviewCard(
                                    title = "Aperçu HTML du projet",
                                    htmlBody = project.code
                                )
                            }

                            if (project.aiReviewNotes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = extended.orangeLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = project.aiReviewNotes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}
