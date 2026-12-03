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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.engine.ProgressionEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MasteryBadge
import com.example.ui.theme.LocalAetherColors
import com.example.ui.viewmodel.TutorUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PathsScreen(
    state: TutorUiState,
    onOpenNotion: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var selectedCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val extended = LocalAetherColors.current
    val filteredNotions = CurriculumCatalog.allNotions.filter { notion ->
        val matchesCourse = selectedCourseId == null || notion.courseId == selectedCourseId
        val matchesQuery = searchQuery.isBlank() ||
            notion.title.contains(searchQuery, ignoreCase = true) ||
            notion.description.contains(searchQuery, ignoreCase = true) ||
            notion.language.displayName.contains(searchQuery, ignoreCase = true)
        matchesCourse && matchesQuery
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Parcours d'apprentissage",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Chaque notion se débloque après maîtrise réelle des prérequis.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Rechercher une notion (variables, boucles, CSS...)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Rechercher"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Effacer la recherche"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paths_search_input")
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCourseId == null,
                        onClick = { selectedCourseId = null },
                        label = { Text("Tous") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extended.orangeLight,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    CurriculumCatalog.courses.forEach { course ->
                        FilterChip(
                            selected = selectedCourseId == course.id,
                            onClick = {
                                selectedCourseId = if (selectedCourseId == course.id) null else course.id
                            },
                            label = { Text(course.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extended.orangeLight,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }

            if (filteredNotions.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Aucune notion trouvée",
                        description = "Essaie un autre mot-clé ou réinitialise les filtres.",
                        primaryCtaLabel = "Tout afficher",
                        onPrimaryCta = {
                            searchQuery = ""
                            selectedCourseId = null
                        }
                    )
                }
            } else {
                items(filteredNotions, key = { it.id }) { notion ->
                    val unlocked = ProgressionEngine.isNotionUnlocked(notion, state.masteryMap)
                    val mastery = ProgressionEngine.getMasteryLevel(notion.id, state.masteryMap)
                    val isFav = state.masteryMap[notion.id]?.isFavorite == true
                    val prereqNames = notion.prerequisites.mapNotNull { CurriculumCatalog.getNotion(it)?.title }

                    Surface(
                        onClick = { onOpenNotion(notion.id) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, extended.subtleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notion_card_${notion.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${notion.language.displayName} • ${notion.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MasteryBadge(level = mastery, isUnlocked = unlocked)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(onClick = { onToggleFavorite(notion.id) }) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = if (isFav) "Retirer des favoris" else "Ajouter aux favoris",
                                            tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = notion.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = notion.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!unlocked && prereqNames.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Prérequis requis : ${prereqNames.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.warning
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
