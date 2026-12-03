package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.ProgressionEngine
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.theme.LocalAetherColors
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.TutorUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    state: TutorUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetAiProactivity: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onResetAllData: () -> Unit
) {
    val extended = LocalAetherColors.current
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val profile = state.profile
    val masteredCount = CurriculumCatalog.allNotions.count {
        ProgressionEngine.getMasteryLevel(it.id, state.masteryMap).allowsProgression()
    }
    val activeErrors = state.errorPatterns.filter { !it.resolved }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = profile?.displayName?.ifBlank { "Profil" } ?: "Profil",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    if (profile != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${profile.evaluatedLevel} • Style ${profile.learningStyle.labelFr} • Objectif ${profile.dailyGoalMinutes} min/j",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Real Statistics
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Statistiques réelles",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Notions maîtrisées : $masteredCount / ${CurriculumCatalog.allNotions.size}", style = MaterialTheme.typography.bodyMedium)
                        Text("Temps total pratiqué : ${state.preferences.totalMinutesStudied} min", style = MaterialTheme.typography.bodyMedium)
                        Text("Projets créés : ${state.projects.size}", style = MaterialTheme.typography.bodyMedium)
                        Text("Notes enregistrées : ${state.notes.size}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Error Memory
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Mémoire des points à consolider",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeErrors.isEmpty()) {
                            Text(
                                text = "Aucun blocage actif enregistré pour le moment.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            activeErrors.take(5).forEach { err ->
                                Text(
                                    text = "• ${err.notionId} (${err.frequency}x) : ${err.description}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Personal Notes Summary
            if (state.notes.isNotEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Mes notes récentes",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            state.notes.take(4).forEach { note ->
                                val title = CurriculumCatalog.getNotion(note.notionId)?.title ?: note.notionId
                                Text(
                                    text = "• $title : ${note.content}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Appearance & Accessibility Settings (SETTINGS.md + ACCESSIBILITY.md)
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Apparence et accessibilité",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Thème", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ThemeMode.SYSTEM to "Système",
                                ThemeMode.LIGHT to "Clair",
                                ThemeMode.DARK to "Sombre"
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = state.preferences.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        val percentFont = (state.preferences.fontScaleMultiplier * 100f).roundToInt()
                        Text("Taille de police : $percentFont%", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = state.preferences.fontScaleMultiplier,
                            onValueChange = onSetFontScale,
                            valueRange = 0.85f..1.35f,
                            steps = 4
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Réduire les animations", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = state.preferences.reducedMotion,
                                onCheckedChange = onSetReducedMotion
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Proactivité élevée du mentor", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = state.preferences.aiProactivityHigh,
                                onCheckedChange = onSetAiProactivity
                            )
                        }
                    }
                }
            }

            // Data & Privacy Controls (AI_MEMORY.md / SECURITY.md)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AetherButton(
                        label = "Effacer l'historique du chat",
                        onClick = onClearChat,
                        variant = AetherButtonVariant.SECONDARY,
                        icon = Icons.Outlined.DeleteOutline,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AetherButton(
                        label = "Réinitialiser toutes mes données",
                        onClick = { showResetDialog = true },
                        variant = AetherButtonVariant.DESTRUCTIVE,
                        icon = Icons.Outlined.DeleteOutline,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Réinitialiser ton profil ?") },
            text = { Text("Toutes tes progressions, notes, projets et conversations locales seront supprimés.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAllData()
                    }
                ) {
                    Text("Confirmer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
