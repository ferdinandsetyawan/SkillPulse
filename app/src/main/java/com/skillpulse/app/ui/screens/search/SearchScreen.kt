package com.skillpulse.app.ui.screens.search

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.model.SkillCategory
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.ErrorStateView
import com.skillpulse.app.ui.components.LoadingStateView
import com.skillpulse.app.ui.components.SkillBadgeIcon
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseOutlinedButton
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseSearchBar
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.components.SkillPulseWordmark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenSkillOverview: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = SkillPulseTokens.PageInset,
            vertical = SkillPulseTokens.PageInset
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                SkillPulseWordmark(fontSizeSp = 26)
                Spacer(Modifier.height(12.dp))
                SearchModeSwitcher(
                    selectedMode = state.mode,
                    onSelectMode = viewModel::setMode
                )
            }
        }

        if (state.mode == SearchMode.Skills) {
            item {
                SkillPulseSearchBar(
                    query = state.skillQuery,
                    onQueryChange = viewModel::onSkillQueryChange,
                    placeholder = "Search skill"
                )
            }

            item {
                Text(
                    text = if (state.skillQuery.isBlank()) "Trending" else "Search Results",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.trendingSkills.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No matching skills",
                        description = "Try another keyword or clear the search text to browse all categories."
                    )
                }
            } else {
                val trendingRows = state.trendingSkills.chunked(2)
                items(trendingRows) { pair ->
                    SkillGridRow(skills = pair, onSkillClick = onOpenSkillOverview)
                }
            }

            if (state.skillQuery.isBlank()) {
                item {
                    Column {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                CategoryTabLabel(
                                    label = "All",
                                    selected = state.selectedCategory == null,
                                    onClick = { viewModel.selectCategory(null) }
                                )
                            }
                            items(SkillCategory.entries) { category ->
                                CategoryTabLabel(
                                    label = category.label,
                                    selected = state.selectedCategory == category,
                                    onClick = { viewModel.selectCategory(category) }
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }

                val gridRows = state.filteredSkills.chunked(2)
                items(gridRows) { pair ->
                    SkillGridRow(skills = pair, onSkillClick = onOpenSkillOverview)
                }
            }
        } else {
            item {
                SkillPulseSearchBar(
                    query = state.glossaryQuery,
                    onQueryChange = viewModel::onGlossaryQueryChange,
                    placeholder = "Search term (e.g. Wireframe, SQL, Coroutine)...",
                    onSearch = { viewModel.lookupGlossaryTerm() }
                )
            }

            item {
                Column {
                    Text(
                        text = "Popular & Recent Terms",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.recentTerms.forEach { term ->
                            FilterChip(
                                selected = state.glossaryResult?.term.equals(term, ignoreCase = true),
                                onClick = { viewModel.lookupGlossaryTerm(term) },
                                label = { Text(term) }
                            )
                        }
                    }
                }
            }

            if (state.infoMessage != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.infoMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = viewModel::clearInfoMessage,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss message")
                            }
                        }
                    }
                }
            }

            item {
                when {
                    state.isGlossaryLoading -> LoadingStateView(message = "Searching glossary...")
                    state.glossaryError != null -> ErrorStateView(
                        message = state.glossaryError ?: "Could not load term.",
                        onRetry = { viewModel.lookupGlossaryTerm() }
                    )
                    state.hasSearchedGlossary && state.glossaryResult == null -> EmptyStateView(
                        title = "Term not found",
                        description = "No definition matched \"${state.glossaryQuery}\". Try one of the suggested terms above."
                    )
                    state.glossaryResult != null -> {
                        val term = state.glossaryResult!!
                        GlossaryResultCard(
                            term = term,
                            onBookmark = { viewModel.bookmarkTerm(term) },
                            onReadMore = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, term.referenceUrl.toUri())
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchModeSwitcher(
    selectedMode: SearchMode,
    onSelectMode: (SearchMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            SearchMode.entries.forEach { mode ->
                val selected = selectedMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillGridRow(
    skills: List<Skill>,
    onSkillClick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SkillPulseTokens.GridGap)
    ) {
        skills.forEach { skill ->
            SkillCatalogCard(
                skill = skill,
                onClick = { onSkillClick(skill.id) },
                modifier = Modifier.weight(1f)
            )
        }
        if (skills.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SkillCatalogCard(
    skill: Skill,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = modifier
            .heightIn(min = 79.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 79.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkillBadgeIcon(badgeText = skill.badgeCode, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = skill.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${skill.title}",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CategoryTabLabel(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(2.5.dp)
                .width(if (selected) 40.dp else 0.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun GlossaryResultCard(
    term: GlossaryTerm,
    onBookmark: () -> Unit,
    onReadMore: () -> Unit
) {
    SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = term.term,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = term.sourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            val meta = listOfNotNull(term.phonetic, term.partOfSpeech, term.shortDescription).joinToString(" · ")
            if (meta.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            Spacer(Modifier.height(10.dp))
            Text(
                text = term.definition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!term.example.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Example: ${term.example}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SkillPulseOutlinedButton(
                    text = "Bookmark Term",
                    onClick = onBookmark,
                    modifier = Modifier.weight(1f)
                )
                SkillPulsePrimaryButton(
                    text = "Read Article",
                    onClick = onReadMore,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
