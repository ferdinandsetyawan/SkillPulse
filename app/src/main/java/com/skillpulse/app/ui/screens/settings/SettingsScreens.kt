package com.skillpulse.app.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.SkillPulseApp
import com.skillpulse.app.notification.NotificationHelper
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.SkillBadgeIcon
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseOutlinedButton
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseTextField
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.components.SkillPulseTopBar
import com.skillpulse.app.ui.components.UserInitialAvatar

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onEditProfile: () -> Unit,
    onMyComments: () -> Unit,
    onMyBookmarks: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val userName = state.user?.name ?: "Learner"
    val userEmail = state.user?.email ?: ""
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasPermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = SkillPulseTokens.PageInset,
            vertical = SkillPulseTokens.PageInset
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (state.infoMessage != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.clearMessages() }
                ) {
                    Text(
                        text = state.infoMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                UserInitialAvatar(name = userName, size = 88.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = userName,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Mode", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Switch between light and dark theme",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isDarkMode,
                            onCheckedChange = viewModel::setDarkMode
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Study Plan Reminders", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Receive notifications before scheduled sessions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.studyRemindersEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setStudyRemindersEnabled(enabled)
                                if(enabled) ensureNotificationPermission()
                            }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    TextButton(
                        onClick = {
                            ensureNotificationPermission()
                            (context.applicationContext as SkillPulseApp).reminderScheduler.sendTestReminder()
                        }
                    ) {
                        Text("Send test reminder")
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingsNavigationRow(title = "Edit Profile", onClick = onEditProfile)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingsNavigationRow(
                    title = "My Comments & Replies (${state.myComments.size})",
                    onClick = onMyComments
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingsNavigationRow(
                    title = "My Bookmarks & Notes (${state.bookmarks.size})",
                    onClick = onMyBookmarks
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SkillPulseOutlinedButton(
                    text = "Log Out",
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth(0.58f)
                )
                SkillPulseOutlinedButton(
                    text = "Delete Account",
                    onClick = { showDeleteAccountDialog = true },
                    borderColor = MaterialTheme.colorScheme.error,
                    textColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(0.58f)
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log out of SkillPulse?") },
            text = { Text("You will return to the Sign In screen.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logOut(onLoggedOut)
                }) {
                    Text("Log Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete Account?") },
            text = { Text("This permanently deletes your account session and local study preferences.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteAccountDialog = false
                    viewModel.deleteAccount(onLoggedOut)
                }) {
                    Text("Delete Account", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EditProfileScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var name by remember(state.user?.uid) { mutableStateOf(state.user?.name ?: "") }
    var email by remember(state.user?.uid) { mutableStateOf(state.user?.email ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SkillPulseTopBar(title = "Edit Profile", onBackClick = onBack, showDivider = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.PageInset, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                UserInitialAvatar(name = name.ifBlank { "U" }, size = 86.dp)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Avatar badge",
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(22.dp))

            SkillPulseTextField(
                label = "Name",
                value = name,
                onValueChange = {
                    name = it
                    viewModel.clearMessages()
                },
                placeholder = "Your name",
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))
            SkillPulseTextField(
                label = "Email",
                value = email,
                onValueChange = {
                    email = it
                    viewModel.clearMessages()
                },
                placeholder = "user@example.com",
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))
            SkillPulseTextField(
                label = "Change Password",
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    viewModel.clearMessages()
                },
                placeholder = "Enter your password",
                isPassword = true,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))
            SkillPulseTextField(
                label = "Confirm Password",
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    viewModel.clearMessages()
                },
                placeholder = "Confirm your password",
                isPassword = true,
                imeAction = ImeAction.Done
            )

            if (state.errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            SkillPulsePrimaryButton(
                text = "Update Account",
                onClick = {
                    viewModel.updateProfile(name, email, newPassword, confirmPassword, onBack)
                },
                modifier = Modifier.fillMaxWidth(0.58f)
            )
        }
    }
}

@Composable
fun MyCommentsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenSkillOverview: (String) -> Unit,
    onOpenLesson: (skillId: String, lessonId: String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        SkillPulseTopBar(title = "My Comments", onBackClick = onBack, showDivider = false)

        if (state.myComments.isEmpty()) {
            EmptyStateView(
                title = "No comments posted yet",
                description = "Your questions and replies on skills or lessons will appear here.",
                modifier = Modifier.padding(SkillPulseTokens.PageInset)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(SkillPulseTokens.PageInset),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.myComments, key = { it.id }) { comment ->
                    Card(
                        shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val lessonId = comment.lessonId
                                if (lessonId != null) {
                                    onOpenLesson(comment.skillId, lessonId)
                                } else {
                                    onOpenSkillOverview(comment.skillId)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserInitialAvatar(name = comment.userName, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${comment.targetTitle} · ${comment.timestampLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = comment.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            IconButton(onClick = { viewModel.deleteComment(comment.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete comment",
                                    tint = MaterialTheme.colorScheme.onPrimary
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
fun MyBookmarksScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenLessonPage: (skillId: String, lessonId: String, pageNumber: Int) -> Unit,
    onOpenGlossarySearch: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        SkillPulseTopBar(title = "My Bookmarks", onBackClick = onBack, showDivider = false)

        if (state.bookmarks.isEmpty()) {
            EmptyStateView(
                title = "No bookmarks saved yet",
                description = "Tap the bookmark icon inside any lesson page or glossary lookup to save notes here.",
                modifier = Modifier.padding(SkillPulseTokens.PageInset)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(SkillPulseTokens.PageInset),
                verticalArrangement = Arrangement.spacedBy(SkillPulseTokens.GridGap)
            ) {
                items(state.bookmarks, key = { it.id }) { bookmark ->
                    var editedNote by remember(bookmark.id, bookmark.note) { mutableStateOf(bookmark.note) }
                    val hasChanges = editedNote.trim() != bookmark.note.trim()

                    SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Bookmark Location",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (bookmark.isGlossaryTerm || bookmark.lessonId == null) {
                                            onOpenGlossarySearch()
                                        } else {
                                            onOpenLessonPage(
                                                bookmark.skillId,
                                                bookmark.lessonId,
                                                bookmark.pageNumber ?: 1
                                            )
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SkillBadgeIcon(badgeText = bookmark.badgeCode, size = 42.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bookmark.skillTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = bookmark.lessonTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                        )
                                        if (bookmark.pageNumber != null && bookmark.totalPages != null) {
                                            Text(
                                                text = "Page ${bookmark.pageNumber}/${bookmark.totalPages}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Open bookmarked location",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Additional Notes",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = editedNote,
                                onValueChange = { editedNote = it },
                                placeholder = {
                                    Text(
                                        "Write your notes...",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)
                                    )
                                },
                                textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
                                shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { viewModel.deleteBookmark(bookmark.id) }) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                                if (hasChanges) {
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(onClick = {
                                        viewModel.updateBookmarkNote(bookmark.id, editedNote)
                                    }) {
                                        Text("Save Note")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
