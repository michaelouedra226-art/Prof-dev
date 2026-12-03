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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.ProgressionEngine
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.theme.LocalAetherColors
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.ApiKeyTestUiState
import com.example.ui.viewmodel.TutorUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    state: TutorUiState,
    onSaveGeminiApiKey: (String) -> Unit,
    onClearGeminiApiKey: () -> Unit,
    onTestGeminiApiKey: (String) -> Unit,
    onSelectGeminiModel: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetAiProactivity: (Boolean) -> Unit,
    onClearChat: () -> Unit,
    onResetAllData: () -> Unit
) {
    val extended = LocalAetherColors.current
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var apiKeyInput by rememberSaveable { mutableStateOf("") }
    var showApiKey by rememberSaveable { mutableStateOf(false) }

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
                .widthIn(max = 660.dp)
                .testTag("settings_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = profile?.displayName?.ifBlank { "Paramètres & Profil" } ?: "Paramètres & Profil",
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

            // Gemini API Key Configuration (User-provided key, local encrypted storage)
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Clé API Gemini (IA)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (state.preferences.hasGeminiApiKey) extended.successContainer else extended.orangeLight,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = if (state.preferences.hasGeminiApiKey) {
                                        "Active (${state.preferences.maskedApiKey})"
                                    } else {
                                        "Mode local"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.preferences.hasGeminiApiKey) extended.success else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Entre ta propre clé API Google AI Studio (Gemini) pour activer le mentor intelligent, la correction de code et les projets sur mesure.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = {
                                Text(
                                    if (state.preferences.hasGeminiApiKey) {
                                        "Remplacer la clé API Gemini"
                                    } else {
                                        "Clé API Gemini"
                                    }
                                )
                            },
                            placeholder = { Text("AIza…") },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                autoCorrectEnabled = false
                            ),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (showApiKey) "Masquer la clé" else "Afficher la clé"
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_api_key_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Modèle Gemini", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        val presetModels = listOf(
                            "gemini-2.5-flash" to "Gemini 2.5 Flash",
                            "gemini-2.5-pro" to "Gemini 2.5 Pro"
                        )
                        val isCustomModel = presetModels.none { it.first == state.preferences.geminiModelId }
                        var showCustomModelInput by rememberSaveable(state.preferences.geminiModelId) {
                            mutableStateOf(isCustomModel)
                        }
                        var customModelDraft by rememberSaveable(state.preferences.geminiModelId) {
                            mutableStateOf(state.preferences.geminiModelId)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presetModels.forEach { (modelId, label) ->
                                FilterChip(
                                    selected = !showCustomModelInput && state.preferences.geminiModelId == modelId,
                                    onClick = {
                                        showCustomModelInput = false
                                        onSelectGeminiModel(modelId)
                                    },
                                    label = { Text(label) }
                                )
                            }
                            FilterChip(
                                selected = showCustomModelInput || isCustomModel,
                                onClick = { showCustomModelInput = !showCustomModelInput },
                                label = { Text("Personnalisé") }
                            )
                        }
                        if (showCustomModelInput) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customModelDraft,
                                    onValueChange = { customModelDraft = it },
                                    label = { Text("ID du modèle") },
                                    placeholder = { Text("ex : gemini-2.5-flash-lite") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_custom_model_input")
                                )
                                AetherButton(
                                    label = "OK",
                                    onClick = { onSelectGeminiModel(customModelDraft) },
                                    variant = AetherButtonVariant.SECONDARY,
                                    enabled = customModelDraft.isNotBlank()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AetherButton(
                                label = "Enregistrer",
                                onClick = {
                                    val keyToSave = apiKeyInput.trim()
                                    if (keyToSave.isNotEmpty()) {
                                        onSaveGeminiApiKey(keyToSave)
                                        apiKeyInput = ""
                                    }
                                },
                                enabled = apiKeyInput.trim().isNotEmpty(),
                                icon = Icons.Outlined.Key,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_save_api_key_button"
                            )
                            AetherButton(
                                label = "Tester",
                                onClick = { onTestGeminiApiKey(apiKeyInput) },
                                variant = AetherButtonVariant.SECONDARY,
                                enabled = apiKeyInput.trim().isNotEmpty() || state.preferences.hasGeminiApiKey,
                                loading = state.apiKeyTestState is ApiKeyTestUiState.Testing,
                                modifier = Modifier.weight(1f),
                                testTag = "settings_test_api_key_button"
                            )
                        }

                        if (state.preferences.hasGeminiApiKey) {
                            Spacer(modifier = Modifier.height(6.dp))
                            AetherButton(
                                label = "Supprimer la clé enregistrée",
                                onClick = {
                                    apiKeyInput = ""
                                    onClearGeminiApiKey()
                                },
                                variant = AetherButtonVariant.GHOST,
                                icon = Icons.Outlined.DeleteOutline,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "settings_clear_api_key_button"
                            )
                        }

                        when (val testState = state.apiKeyTestState) {
                            is ApiKeyTestUiState.Success -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = extended.successContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = extended.success,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = testState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = extended.success
                                        )
                                    }
                                }
                            }
                            is ApiKeyTestUiState.Error -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = extended.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = extended.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = testState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = extended.error
                                        )
                                    }
                                }
                            }
                            else -> Unit
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Chiffrée localement sur ton appareil (Android Keystore) et utilisée uniquement pour appeler l'API Gemini.",
                            style = MaterialTheme.typography.labelSmall,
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
            text = { Text("Toutes tes progressions, notes, projets, clé API et conversations locales seront supprimés.") },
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
