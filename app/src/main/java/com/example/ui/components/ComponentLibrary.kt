package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.MasteryLevel
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAetherColors
import com.example.ui.theme.LocalAetherMotion

enum class AetherButtonVariant {
    PRIMARY, SECONDARY, GHOST, DESTRUCTIVE
}

@Composable
fun AetherButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AetherButtonVariant = AetherButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val reducedMotion = LocalAetherMotion.current.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "btn_scale"
    )

    val taggedModifier = modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .minimumInteractiveComponentSize()
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }

    val content: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = if (variant == AetherButtonVariant.PRIMARY) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }

    val handleClick = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
    }

    when (variant) {
        AetherButtonVariant.PRIMARY -> Button(
            onClick = handleClick,
            enabled = enabled && !loading,
            interactionSource = interactionSource,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = taggedModifier
        ) { content() }

        AetherButtonVariant.SECONDARY -> OutlinedButton(
            onClick = handleClick,
            enabled = enabled && !loading,
            interactionSource = interactionSource,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
            border = BorderStroke(1.dp, LocalAetherColors.current.subtleBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = taggedModifier
        ) { content() }

        AetherButtonVariant.GHOST -> TextButton(
            onClick = handleClick,
            enabled = enabled && !loading,
            interactionSource = interactionSource,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            ),
            modifier = taggedModifier
        ) { content() }

        AetherButtonVariant.DESTRUCTIVE -> Button(
            onClick = handleClick,
            enabled = enabled && !loading,
            interactionSource = interactionSource,
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LocalAetherColors.current.error,
                contentColor = Color.White
            ),
            modifier = taggedModifier
        ) { content() }
    }
}

@Composable
fun MasteryBadge(
    level: MasteryLevel,
    isUnlocked: Boolean = true,
    modifier: Modifier = Modifier
) {
    val extended = LocalAetherColors.current
    val (bg, fg, icon, text) = when {
        !isUnlocked -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Outlined.Lock,
            "Verrouillé"
        )
        level == MasteryLevel.EXPERT -> Quad(
            extended.successContainer,
            extended.success,
            Icons.Outlined.Star,
            level.labelFr
        )
        level == MasteryLevel.MASTERED || level == MasteryLevel.COMPETENT -> Quad(
            extended.successContainer,
            extended.success,
            Icons.Outlined.Verified,
            level.labelFr
        )
        level == MasteryLevel.FAMILIAR || level == MasteryLevel.SEEN -> Quad(
            extended.orangeLight,
            MaterialTheme.colorScheme.primary,
            Icons.Outlined.CheckCircle,
            level.labelFr
        )
        else -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Outlined.RadioButtonUnchecked,
            level.labelFr
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun AiApiKeyNoticeBanner(
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extended = LocalAetherColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = extended.infoContainer,
        border = BorderStroke(1.dp, extended.info.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Information IA",
                    tint = extended.info,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Mode local actif : ajoute ta clé API Gemini dans Paramètres pour activer le mentor IA en direct.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (onOpenSettings != null) {
                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("ai_banner_configure_button")
                ) {
                    Text("Configurer")
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    description: String,
    primaryCtaLabel: String,
    onPrimaryCta: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryCtaLabel: String? = null,
    onSecondaryCta: (() -> Unit)? = null,
    ctaTestTag: String? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val orangeLight = LocalAetherColors.current.orangeLight

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Minimalist geometric Canvas emblem (no fake data, pure Design System aesthetic)
        Canvas(modifier = Modifier.size(72.dp)) {
            drawCircle(color = orangeLight, radius = size.minDimension / 2f)
            val stroke = Stroke(width = 5f, cap = StrokeCap.Round)
            drawArc(
                color = primary,
                startAngle = -60f,
                sweepAngle = 240f,
                useCenter = false,
                style = stroke
            )
            drawCircle(
                color = primary,
                radius = 6f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        AetherButton(
            label = primaryCtaLabel,
            onClick = onPrimaryCta,
            icon = Icons.Outlined.AutoAwesome,
            testTag = ctaTestTag
        )
        if (secondaryCtaLabel != null && onSecondaryCta != null) {
            Spacer(modifier = Modifier.height(8.dp))
            AetherButton(
                label = secondaryCtaLabel,
                onClick = onSecondaryCta,
                variant = AetherButtonVariant.GHOST
            )
        }
    }
}

@Composable
fun InteractiveCodeEditorCard(
    code: String,
    onCodeChange: (String) -> Unit,
    languageLabel: String,
    highlightedLine: Int? = null,
    onRun: () -> Unit,
    onAskMentorReview: () -> Unit,
    modifier: Modifier = Modifier,
    editorTestTag: String = "code_editor_input",
    runButtonTestTag: String = "code_run_button"
) {
    val extended = LocalAetherColors.current
    val lines = remember(code) { code.split("\n") }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = extended.codeBackground,
        border = BorderStroke(1.dp, extended.subtleBorder.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Éditeur • $languageLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = CodeKeyword
                )
                if (highlightedLine != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Erreur ligne $highlightedLine",
                            tint = extended.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ligne $highlightedLine",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 320.dp)
                    .background(Color.Black.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                // Line numbers gutter
                Column(modifier = Modifier.padding(end = 10.dp)) {
                    lines.forEachIndexed { idx, _ ->
                        val lineNum = idx + 1
                        val isErr = highlightedLine == lineNum
                        Text(
                            text = lineNum.toString().padStart(2, ' '),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = if (isErr) extended.error else CodeComment
                        )
                    }
                }
                BasicTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = CodeText
                    ),
                    cursorBrush = SolidColor(CodeKeyword),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 120.dp)
                        .testTag(editorTestTag)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AetherButton(
                    label = "Exécuter",
                    onClick = onRun,
                    icon = Icons.Outlined.PlayArrow,
                    modifier = Modifier.weight(1f),
                    testTag = runButtonTestTag
                )
                AetherButton(
                    label = "Corriger / Expliquer",
                    onClick = onAskMentorReview,
                    variant = AetherButtonVariant.SECONDARY,
                    icon = Icons.Outlined.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    testTag = "code_review_button"
                )
            }
        }
    }
}
