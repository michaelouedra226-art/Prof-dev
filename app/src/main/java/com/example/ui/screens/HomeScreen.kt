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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.ProgressionEngine
import com.example.domain.model.MasteryLevel
import com.example.domain.model.Notion
import com.example.domain.model.ProgrammingLanguage
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.components.AiApiKeyNoticeBanner
import com.example.ui.components.MasteryBadge
import com.example.ui.theme.LocalAetherColors
import com.example.ui.viewmodel.TutorUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: TutorUiState,
    onOpenNotion: (String) -> Unit,
    onOpenChat: () -> Unit,
    onOpenCodeLab: (ProgrammingLanguage) -> Unit,
    onOpenApiSettings: () -> Unit = {}
) {
    val extended = LocalAetherColors.current
    val name = state.profile?.displayName?.ifBlank { "Apprenant" } ?: "Apprenant"
    val recommended = state.recommendedNotion
    val resumeNotion = state.preferences.lastActiveNotionId?.let { CurriculumCatalog.getNotion(it) }
    val primaryNotion = resumeNotion ?: recommended

    val primaryMastery = ProgressionEngine.getMasteryLevel(primaryNotion.id, state.masteryMap)
    val masteredCount = CurriculumCatalog.allNotions.count {
        ProgressionEngine.getMasteryLevel(it.id, state.masteryMap).allowsProgression()
    }
    val totalNotions = CurriculumCatalog.allNotions.size
    val percent = (state.globalMasteryRatio * 100f).roundToInt()

    val reviewNotions = CurriculumCatalog.allNotions.filter { n ->
        state.masteryMap[n.id]?.markedForReview == true
    }
    val favoriteNotions = CurriculumCatalog.allNotions.filter { n ->
        state.masteryMap[n.id]?.isFavorite == true
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (!state.isCloudAiConnected) {
                item { AiApiKeyNoticeBanner(onOpenSettings = onOpenApiSettings) }
            }

            item {
                Column {
                    Text(
                        text = "Bonjour $name,",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val mentorBrief = if (masteredCount == 0) {
                        "Ton parcours commence ici. Je suis prêt à te guider étape par étape sur ${primaryNotion.title}."
                    } else {
                        "Tu as validé $masteredCount notion(s) sur $totalNotions. Continuons avec précision."
                    }
                    Text(
                        text = mentorBrief,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Primary Recommended / Resume Card (single visual focus per UI_GUIDELINES.md)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = extended.orangeLight,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (resumeNotion != null && primaryMastery != MasteryLevel.UNSEEN) {
                                    "REPRENDRE LA SESSION"
                                } else {
                                    "PROCHAINE NOTION RECOMMANDÉE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            MasteryBadge(level = primaryMastery, isUnlocked = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = primaryNotion.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = primaryNotion.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${primaryNotion.language.displayName} • ~${primaryNotion.estimatedMinutes} min • ${primaryNotion.difficultyLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        AetherButton(
                            label = if (primaryMastery == MasteryLevel.UNSEEN) "Démarrer la notion" else "Continuer",
                            onClick = { onOpenNotion(primaryNotion.id) },
                            icon = Icons.AutoMirrored.Outlined.ArrowForward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "home_primary_cta"
                        )
                    }
                }
            }

            // Real Progression Metrics (Zero Demo Policy: starts cleanly at 0)
            item {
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
                                text = "Maîtrise globale",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "$percent% ($masteredCount/$totalNotions)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { state.globalMasteryRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${state.preferences.streakDays} jour(s) actif",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${state.preferences.totalMinutesStudied} min pratiquées",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick Actions: Mentor Chat + Code Lab
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AetherButton(
                        label = "Parler au mentor",
                        onClick = onOpenChat,
                        variant = AetherButtonVariant.SECONDARY,
                        icon = Icons.Outlined.AutoAwesome,
                        modifier = Modifier.weight(1f),
                        testTag = "home_open_chat_button"
                    )
                    AetherButton(
                        label = "Éditeur libre",
                        onClick = { onOpenCodeLab(primaryNotion.language) },
                        variant = AetherButtonVariant.SECONDARY,
                        icon = Icons.Outlined.Code,
                        modifier = Modifier.weight(1f),
                        testTag = "home_open_editor_button"
                    )
                }
            }

            if (reviewNotions.isNotEmpty()) {
                item {
                    Text(
                        text = "À revoir",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(reviewNotions, key = { "rev_${it.id}" }) { notion ->
                    QuickNotionRow(notion = notion, onClick = { onOpenNotion(notion.id) }, isReview = true)
                }
            }

            if (favoriteNotions.isNotEmpty()) {
                item {
                    Text(
                        text = "Favoris",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(favoriteNotions, key = { "fav_${it.id}" }) { notion ->
                    QuickNotionRow(notion = notion, onClick = { onOpenNotion(notion.id) }, isReview = false)
                }
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }
    }
}

@Composable
private fun QuickNotionRow(
    notion: Notion,
    onClick: () -> Unit,
    isReview: Boolean
) {
    val extended = LocalAetherColors.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isReview) Icons.Outlined.Refresh else Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = notion.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = notion.language.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "Ouvrir",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
