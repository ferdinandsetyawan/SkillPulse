package com.skillpulse.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.ui.theme.BottomSheetScrim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    comments: List<Comment>,
    currentUserId: String,
    currentUserName: String,
    onAddComment: (content: String, parentCommentId: String?) -> Unit,
    onEditComment: (commentId: String, newContent: String) -> Unit,
    onDeleteComment: (commentId: String) -> Unit,
    onReportComment: (Comment) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<Comment?>(null) }
    var editingComment by remember { mutableStateOf<Comment?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    val expandedReplies = remember { mutableStateMapOf<String, Boolean>() }

    val topLevelComments = remember(comments) {
        comments.filter { it.parentCommentId == null }
    }
    val repliesByParent = remember(comments) {
        comments.filter { it.parentCommentId != null }.groupBy { it.parentCommentId }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = SkillPulseTokens.SheetTopRadius,
            topEnd = SkillPulseTokens.SheetTopRadius
        ),
        scrimColor = BottomSheetScrim,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SkillPulseTokens.PageInset)
                .padding(bottom = 24.dp)
        ) {
            ModalSheetHeader(
                title = "Comment",
                countBadge = comments.size,
                onDismiss = onDismiss
            )

            if (statusNotice != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = statusNotice ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (replyTarget != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Replying to ${replyTarget?.userName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { replyTarget = null }) {
                            Text("Cancel")
                        }
                    }
                }
            }

            if (editingComment != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Editing your comment",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            editingComment = null
                            inputText = ""
                        }) {
                            Text("Cancel")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserInitialAvatar(name = currentUserName, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "Add a comment...",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)
                        )
                    },
                    textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    maxLines = 3
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotEmpty()) {
                            val edit = editingComment
                            if (edit != null) {
                                onEditComment(edit.id, trimmed)
                                editingComment = null
                                statusNotice = "Comment updated."
                            } else {
                                onAddComment(trimmed, replyTarget?.id)
                                if (replyTarget != null) {
                                    expandedReplies[replyTarget!!.id] = true
                                    statusNotice = "Reply posted."
                                } else {
                                    statusNotice = "Comment posted."
                                }
                                replyTarget = null
                            }
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            Spacer(Modifier.height(10.dp))

            if (topLevelComments.isEmpty()) {
                EmptyStateView(
                    title = "No comments yet",
                    description = "Share a question or tip to start the discussion."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(topLevelComments, key = { it.id }) { parent ->
                        val childReplies = repliesByParent[parent.id].orEmpty()
                        val showReplies = expandedReplies[parent.id] ?: false

                        Column(modifier = Modifier.fillMaxWidth()) {
                            CommentRowItem(
                                comment = parent,
                                isOwn = parent.userId == currentUserId,
                                onReply = {
                                    editingComment = null
                                    replyTarget = parent
                                },
                                onEdit = {
                                    replyTarget = null
                                    editingComment = parent
                                    inputText = parent.content
                                },
                                onDelete = {
                                    onDeleteComment(parent.id)
                                    statusNotice = "Comment deleted."
                                },
                                onReport = { onReportComment(parent) }
                            )

                            if (showReplies && childReplies.isNotEmpty()) {
                                // Thread connector line matching Figma Overview Comments Reply
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 18.dp, top = 8.dp)
                                        .height(IntrinsicSize.Min)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .fillMaxHeight()
                                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        childReplies.forEach { reply ->
                                            CommentRowItem(
                                                comment = reply,
                                                isOwn = reply.userId == currentUserId,
                                                onReply = {
                                                    editingComment = null
                                                    replyTarget = parent
                                                },
                                                onEdit = {
                                                    replyTarget = null
                                                    editingComment = reply
                                                    inputText = reply.content
                                                },
                                                onDelete = {
                                                    onDeleteComment(reply.id)
                                                    statusNotice = "Reply deleted."
                                                },
                                                onReport = { onReportComment(reply) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (childReplies.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .padding(start = 46.dp, top = 6.dp)
                                        .clickable { expandedReplies[parent.id] = !showReplies }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (showReplies) "Hide replies" else "Show replies (${childReplies.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (showReplies) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Toggle replies",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentRowItem(
    comment: Comment,
    isOwn: Boolean,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        UserInitialAvatar(name = comment.userName, size = 36.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isOwn) "${comment.userName} (You)" else comment.userName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = comment.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Reply",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable(onClick = onReply)
                    .padding(vertical = 2.dp)
            )
        }
        if (isOwn) {
            IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit comment",
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete comment",
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            IconButton(onClick = onReport, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Report,
                    contentDescription = "Report comment",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkNoteBottomSheet(
    skillTitle: String,
    badgeCode: String,
    lessonTitle: String,
    pageLabel: String,
    initialNote: String = "",
    onSaveBookmark: (note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember(initialNote) { mutableStateOf(initialNote) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = SkillPulseTokens.SheetTopRadius,
            topEnd = SkillPulseTokens.SheetTopRadius
        ),
        scrimColor = BottomSheetScrim,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SkillPulseTokens.PageInset)
                .padding(bottom = 26.dp)
        ) {
            ModalSheetHeader(title = "Add Bookmark & Notes", onDismiss = onDismiss)

            Text(
                text = "Bookmark Location",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkillBadgeIcon(badgeText = badgeCode, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = skillTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = lessonTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                        )
                        Text(
                            text = pageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SkillPulseTextField(
                label = "Additional Notes",
                value = note,
                onValueChange = { note = it },
                placeholder = "Write your notes...",
                singleLine = false
            )
            Spacer(Modifier.height(20.dp))

            SkillPulsePrimaryButton(
                text = "Add Bookmark & Notes",
                onClick = {
                    onSaveBookmark(note.trim())
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportProblemBottomSheet(
    skillTitle: String,
    badgeCode: String,
    locationSubtitle: String,
    locationDetail: String,
    onSubmitReport: (message: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var problemText by remember { mutableStateOf("") }
    var showValidationError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = SkillPulseTokens.SheetTopRadius,
            topEnd = SkillPulseTokens.SheetTopRadius
        ),
        scrimColor = BottomSheetScrim,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SkillPulseTokens.PageInset)
                .padding(bottom = 26.dp)
        ) {
            ModalSheetHeader(title = "Report A Problem", onDismiss = onDismiss)

            Text(
                text = "Report Location",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkillBadgeIcon(badgeText = badgeCode, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = skillTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = locationSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                        )
                        Text(
                            text = locationDetail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SkillPulseTextField(
                label = "What is the problem and how can we help?",
                value = problemText,
                onValueChange = {
                    problemText = it
                    if (showValidationError && it.isNotBlank()) showValidationError = false
                },
                placeholder = "Write your problem...",
                errorMessage = if (showValidationError) "Please describe the problem before submitting." else null,
                singleLine = false
            )
            Spacer(Modifier.height(20.dp))

            SkillPulsePrimaryButton(
                text = "Submit Report",
                onClick = {
                    if (problemText.isBlank()) {
                        showValidationError = true
                    } else {
                        onSubmitReport(problemText.trim())
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryTermBottomSheet(
    termQuery: String,
    isLoading: Boolean,
    errorMessage: String?,
    term: GlossaryTerm?,
    onRetry: () -> Unit,
    onBookmarkTerm: (GlossaryTerm) -> Unit,
    onOpenReferenceUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = SkillPulseTokens.SheetTopRadius,
            topEnd = SkillPulseTokens.SheetTopRadius
        ),
        scrimColor = BottomSheetScrim,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SkillPulseTokens.PageInset)
                .padding(bottom = 26.dp)
        ) {
            ModalSheetHeader(title = "Glossary Lookup", onDismiss = onDismiss)

            when {
                isLoading -> LoadingStateView(message = "Looking up \"$termQuery\"...")
                errorMessage != null -> ErrorStateView(message = errorMessage, onRetry = onRetry)
                term == null -> EmptyStateView(
                    title = "Term not found",
                    description = "No definition matched \"$termQuery\" in the glossary."
                )
                else -> {
                    SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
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
                            val meta = listOfNotNull(term.phonetic, term.partOfSpeech).joinToString(" · ")
                            if (meta.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                                    onClick = { onBookmarkTerm(term) },
                                    modifier = Modifier.weight(1f)
                                )
                                SkillPulsePrimaryButton(
                                    text = "Read Article",
                                    onClick = { onOpenReferenceUrl(term.referenceUrl) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
