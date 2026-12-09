package com.skillpulse.app.ui.screens.lesson

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.ui.components.BookmarkNoteBottomSheet
import com.skillpulse.app.ui.components.CommentsBottomSheet
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.GlossaryTermBottomSheet
import com.skillpulse.app.ui.components.ReportProblemBottomSheet
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonDetailScreen(
    viewModel: LessonDetailViewModel,
    onExitToLearn: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val skill = state.skill
    val lesson = state.lesson
    val page = state.currentPage

    var showCommentsSheet by remember { mutableStateOf(false) }
    var showBookmarkSheet by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }
    var reportCommentTarget by remember { mutableStateOf<Comment?>(null) }

    if (skill == null || lesson == null || page == null) {
        Column(modifier = Modifier.fillMaxSize().padding(SkillPulseTokens.PageInset)) {
            EmptyStateView(
                title = "Lesson not found",
                description = "This lesson could not be loaded.",
                actionLabel = "Back to Learning Hub",
                onActionClick = onExitToLearn
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousPageOrExit(onExitToLearn) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous page"
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${page.pageNumber}/${state.totalPages}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onExitToLearn) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Exit lesson"
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (state.pageIndex + 1).toFloat() / state.totalPages.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.ReaderInset, vertical = 20.dp)
        ) {
            if (state.feedbackMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clickable { viewModel.clearFeedback() }
                ) {
                    Text(
                        text = state.feedbackMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                text = page.subtopic,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(14.dp))

            // Visual Concept Card sized harmoniously with Figma reader media block (~158dp min height, 8dp-16dp radius)
            Card(
                shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 144.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "KEY CONCEPT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = page.summaryPoint,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = page.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (page.keyTerms.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Key Terms (tap to inspect definition)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    page.keyTerms.forEach { term ->
                        AssistChip(
                            onClick = { viewModel.openGlossaryTerm(term) },
                            label = { Text(term, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = SkillPulseTokens.MinTouchTarget)
                        .clickable { showCommentsSheet = true }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "Comments"
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = state.comments.size.toString(),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showBookmarkSheet = true }) {
                    Icon(
                        imageVector = if (state.isPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark and notes",
                        tint = if (state.isPageBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { showReportSheet = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Report,
                        contentDescription = "Report a problem"
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            SkillPulsePrimaryButton(
                text = if (state.isLastPage) "Complete Lesson" else "Next",
                onClick = { viewModel.nextPageOrComplete(onExitToLearn) },
                modifier = Modifier.fillMaxWidth(0.58f)
            )
        }
    }

    if (showCommentsSheet) {
        CommentsBottomSheet(
            comments = state.comments,
            currentUserId = state.currentUserId,
            currentUserName = state.currentUserName,
            onAddComment = viewModel::addComment,
            onEditComment = viewModel::editComment,
            onDeleteComment = viewModel::deleteComment,
            onReportComment = { comment ->
                showCommentsSheet = false
                reportCommentTarget = comment
            },
            onDismiss = { showCommentsSheet = false }
        )
    }

    if (showBookmarkSheet) {
        BookmarkNoteBottomSheet(
            skillTitle = skill.title,
            badgeCode = skill.badgeCode,
            lessonTitle = lesson.title,
            pageLabel = "Page ${page.pageNumber}/${state.totalPages}",
            initialNote = state.existingBookmarkNote,
            onSaveBookmark = viewModel::saveBookmark,
            onDismiss = { showBookmarkSheet = false }
        )
    }

    if (showReportSheet) {
        ReportProblemBottomSheet(
            skillTitle = skill.title,
            badgeCode = skill.badgeCode,
            locationSubtitle = lesson.title,
            locationDetail = "Page ${page.pageNumber}/${state.totalPages}",
            onSubmitReport = viewModel::submitProblemReport,
            onDismiss = { showReportSheet = false }
        )
    }

    val commentToReport = reportCommentTarget
    if (commentToReport != null) {
        ReportProblemBottomSheet(
            skillTitle = skill.title,
            badgeCode = skill.badgeCode,
            locationSubtitle = "Comment by ${commentToReport.userName}",
            locationDetail = commentToReport.content.take(60),
            onSubmitReport = { reason ->
                viewModel.reportComment(commentToReport, reason)
                reportCommentTarget = null
            },
            onDismiss = { reportCommentTarget = null }
        )
    }

    val glossaryQuery = state.glossarySheetTermQuery
    if (glossaryQuery != null) {
        GlossaryTermBottomSheet(
            termQuery = glossaryQuery,
            isLoading = state.isGlossaryLoading,
            errorMessage = state.glossaryError,
            term = state.glossaryResult,
            onRetry = { viewModel.openGlossaryTerm(glossaryQuery) },
            onBookmarkTerm = { term ->
                viewModel.bookmarkGlossaryTerm(term)
                viewModel.closeGlossarySheet()
            },
            onOpenReferenceUrl = { url ->
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(intent)
                }
            },
            onDismiss = viewModel::closeGlossarySheet
        )
    }
}
