package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.model.LearningPace
import com.example.domain.model.LearningStyle
import com.example.ui.components.AetherButton
import com.example.ui.components.AetherButtonVariant
import com.example.ui.components.AiApiKeyNoticeBanner
import com.example.ui.theme.LocalAetherColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    isCloudAiConnected: Boolean,
    onFinishOnboarding: (
        displayName: String,
        primaryGoal: String,
        focusCourseId: String,
        learningStyle: LearningStyle,
        pace: LearningPace,
        dailyGoalMinutes: Int,
        diagnosticScore: Int,
        geminiApiKey: String
    ) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var primaryGoal by rememberSaveable { mutableStateOf("") }
    var focusCourseId by rememberSaveable { mutableStateOf("python") }
    var learningStyle by rememberSaveable { mutableStateOf(LearningStyle.MIXED) }
    var pace by rememberSaveable { mutableStateOf(LearningPace.MEDIUM) }
    var dailyMinutes by rememberSaveable { mutableIntStateOf(30) }
    var q1Selection by rememberSaveable { mutableIntStateOf(-1) }
    var q2Selection by rememberSaveable { mutableIntStateOf(-1) }
    var onboardingApiKey by rememberSaveable { mutableStateOf("") }
    var showApiKey by rememberSaveable { mutableStateOf(false) }

    val extended = LocalAetherColors.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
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
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (step > 0) {
                        IconButton(onClick = { step-- }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Étape précédente"
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                    Text(
                        text = "Étape ${step + 1} sur 4",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                if (!isCloudAiConnected) {
                    AiApiKeyNoticeBanner()
                    Spacer(modifier = Modifier.height(20.dp))
                }

                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    when (currentStep) {
                        0 -> Column {
                            Text(
                                text = "Bienvenue dans Aether Tutor.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tu vas apprendre à ton rythme avec un mentor exigeant et bienveillant : on ne passe jamais à la suite tant que la notion n'est pas maîtrisée.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("Comment dois-je t'appeler ?") },
                                placeholder = { Text("Ton prénom") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = primaryGoal,
                                onValueChange = { primaryGoal = it },
                                label = { Text("Quel est ton objectif principal ?") },
                                placeholder = { Text("Ex : automatiser avec Python, créer une app Android…") },
                                minLines = 2,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_goal_input")
                            )
                            Spacer(modifier = Modifier.height(28.dp))
                            AetherButton(
                                label = "Continuer",
                                onClick = { step = 1 },
                                enabled = displayName.trim().isNotEmpty(),
                                icon = Icons.AutoMirrored.Outlined.ArrowForward,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_next_0"
                            )
                        }

                        1 -> Column {
                            Text(
                                text = "Parlons de ta façon d'apprendre",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Je m'adapte à tes préférences dès la première session.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(22.dp))

                            Text(
                                text = "Parcours prioritaire",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CurriculumCatalog.courses.forEach { course ->
                                    val selected = focusCourseId == course.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { focusCourseId = course.id },
                                        label = { Text(course.title) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = extended.orangeLight,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Style d'explication préféré",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LearningStyle.entries.forEach { style ->
                                val selected = learningStyle == style
                                Surface(
                                    onClick = { learningStyle = style },
                                    shape = MaterialTheme.shapes.small,
                                    color = if (selected) extended.orangeLight else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else extended.subtleBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = style.labelFr,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = style.descriptionFr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Sélectionné",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "Objectif quotidien & rythme",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15, 30, 45, 60).forEach { mins ->
                                    FilterChip(
                                        selected = dailyMinutes == mins,
                                        onClick = { dailyMinutes = mins },
                                        label = { Text("$mins min / jour") }
                                    )
                                }
                                LearningPace.entries.forEach { p ->
                                    FilterChip(
                                        selected = pace == p,
                                        onClick = { pace = p },
                                        label = { Text(p.labelFr) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            AetherButton(
                                label = "Passer au test rapide",
                                onClick = { step = 2 },
                                icon = Icons.AutoMirrored.Outlined.ArrowForward,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_next_1"
                            )
                        }

                        2 -> Column {
                            Text(
                                text = "Évaluation rapide",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Deux courtes questions pour mesurer ton niveau réel sans pression. Si tu ne sais pas, sélectionne simplement « Je découvre ».",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            DiagnosticQuestionBlock(
                                title = "1. En programmation, que fait `score = 10` suivi de `score = score + 5` ?",
                                options = listOf(
                                    "score vaut maintenant 15",
                                    "Cela provoque une erreur mathématique",
                                    "score reste égal à 10",
                                    "Je découvre encore ce concept"
                                ),
                                selectedIndex = q1Selection,
                                onSelect = { q1Selection = it }
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            DiagnosticQuestionBlock(
                                title = "2. À quoi sert une condition `if` ?",
                                options = listOf(
                                    "À exécuter un bloc de code uniquement si un test est vrai",
                                    "À répéter une action 100 fois",
                                    "À sauvegarder un fichier sur le disque",
                                    "Je découvre encore ce concept"
                                ),
                                selectedIndex = q2Selection,
                                onSelect = { q2Selection = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            AetherButton(
                                label = "Voir mon parcours personnalisé",
                                onClick = { step = 3 },
                                enabled = q1Selection >= 0 && q2Selection >= 0,
                                icon = Icons.Outlined.AutoAwesome,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_next_2"
                            )
                        }

                        else -> {
                            val score = (if (q1Selection == 0) 1 else 0) + (if (q2Selection == 0) 1 else 0)
                            val detectedLevel = when (score) {
                                0 -> "Débutant complet — on part des bases solides"
                                1 -> "Bases partielles — on consolide la logique"
                                else -> "Initié motivé — on avance avec des défis ciblés"
                            }
                            val firstCourse = CurriculumCatalog.getCourse(focusCourseId)
                                ?: CurriculumCatalog.courses.first()

                            Column {
                                Text(
                                    text = "Ton parcours est prêt, ${displayName.trim()}.",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = extended.orangeLight,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text(
                                            text = "PROFIL DÉTECTÉ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = detectedLevel,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Parcours initial : ${firstCourse.title} • ${dailyMinutes} min/jour • Style ${learningStyle.labelFr}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                                OutlinedTextField(
                                    value = onboardingApiKey,
                                    onValueChange = { onboardingApiKey = it },
                                    label = { Text("Clé API Gemini (optionnel)") },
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
                                    supportingText = {
                                        Text("Chiffrée localement. Modifiable à tout moment dans Paramètres.")
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_api_key_input")
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                AetherButton(
                                    label = "Commencer ma première session",
                                    onClick = {
                                        onFinishOnboarding(
                                            displayName,
                                            primaryGoal,
                                            focusCourseId,
                                            learningStyle,
                                            pace,
                                            dailyMinutes,
                                            score,
                                            onboardingApiKey
                                        )
                                    },
                                    icon = Icons.AutoMirrored.Outlined.ArrowForward,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "onboarding_complete_button"
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                AetherButton(
                                    label = "Modifier mes choix",
                                    onClick = { step = 1 },
                                    variant = AetherButtonVariant.GHOST,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticQuestionBlock(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val extended = LocalAetherColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        options.forEachIndexed { index, option ->
            val selected = selectedIndex == index
            Surface(
                onClick = { onSelect(index) },
                shape = MaterialTheme.shapes.small,
                color = if (selected) extended.orangeLight else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else extended.subtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
