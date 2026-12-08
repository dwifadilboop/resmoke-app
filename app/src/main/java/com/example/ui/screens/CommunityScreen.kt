package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import com.example.model.AppReview
import com.example.model.CommunityComment
import com.example.model.CommunityPost
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AnonymousAvatar
import com.example.ui.components.MascotSlideMode
import com.example.ui.components.NapiMascot

@Composable
fun CommunityScreen(
    profile: UserProfile?,
    daysSmokeFree: Long,
    moneySavedIdr: Long,
    highestBadgeLabel: String,
    postsState: UiState<List<CommunityPost>>,
    reviewsState: UiState<List<AppReview>>,
    selectedPostIdForComments: String?,
    commentsState: UiState<List<CommunityComment>>,
    feedbackBanner: String?,
    isErrorBanner: Boolean,
    showCreatorThankYou: Boolean,
    onDismissCreatorThankYou: () -> Unit,
    onClearBanner: () -> Unit,
    onOpenProfileEdit: () -> Unit,
    onPublishPost: (String) -> Unit,
    onSupportPost: (String) -> Unit,
    onToggleComments: (String) -> Unit,
    onAddTypedComment: (postId: String, commentText: String, onSuccess: () -> Unit) -> Unit,
    onSubmitReview: (rating: Int, suggestionText: String, onSuccess: () -> Unit) -> Unit
) {
    var postMessage by remember { mutableStateOf("") }
    var commentDraft by remember(selectedPostIdForComments) { mutableStateOf("") }
    var selectedRating by remember { mutableIntStateOf(5) }
    var suggestionDraft by remember { mutableStateOf("") }

    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val comments = (commentsState as? UiState.Success)?.data.orEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Napi in Community Mode + Editable Anonymous Identity
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ruang Bareng Komunitas Anonim",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Yuk saling semangatin tanpa bongkar identitas asli! Komentar SARA, ejekan, atau kata bohong otomatis ditolak.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            NapiMascot(
                                mode = MascotSlideMode.COMMUNITY,
                                size = 72.dp,
                                colorId = profile?.mascotColorId?.ifBlank { "mint" } ?: "mint",
                                accessoryId = profile?.mascotAccessoryId?.ifBlank { "none" } ?: "none"
                            )
                        }

                        if (profile != null) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenProfileEdit)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    AnonymousAvatar(
                                        iconId = profile.mascotAccessoryId.ifBlank { profile.avatarIconId },
                                        colorId = profile.mascotColorId.ifBlank { profile.avatarColorId },
                                        size = 38.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Tampil sebagai: ${profile.anonymousAlias}",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Edit nama samaran & avatar",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (feedbackBanner != null) {
                item {
                    Surface(
                        color = if (isErrorBanner) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = feedbackBanner,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isErrorBanner) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onClearBanner) {
                                Text("OK")
                            }
                        }
                    }
                }
            }

            // Publish Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Bagikan Perkembanganmu Hari Ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ringkasan otomatis: $daysSmokeFree hari bersih • ${SeedContent.formatRupiah(moneySavedIdr)} hemat • ${profile?.totalMissionsCompleted ?: 0} misi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = postMessage,
                            onValueChange = { if (it.length <= 280) postMessage = it },
                            label = { Text("Ceritakan progres atau semangatmu hari ini...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_post_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (profile != null && postMessage.isNotBlank()) {
                                    onPublishPost(postMessage)
                                    postMessage = ""
                                }
                            },
                            enabled = profile != null && postMessage.trim().length >= 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("publish_post_button")
                        ) {
                            Text("Bagikan Secara Anonim")
                        }
                    }
                }
            }

            // Feed Title
            item {
                Text(
                    text = "Postingan Perkembangan Pengguna Lain",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (postsState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (postsState is UiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(postsState.message, modifier = Modifier.padding(14.dp))
                    }
                }
            } else if (posts.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada postingan perkembangan. Jadilah yang pertama berbagi semangat secara anonim!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    val isExpanded = selectedPostIdForComments == post.id
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnonymousAvatar(
                                    iconId = post.authorAvatarId,
                                    colorId = post.authorAvatarColorId,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = post.authorAlias,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${post.daysSmokeFree} hr bersih • ${SeedContent.formatRupiah(post.moneySavedIdr)} • ${post.missionsCount} misi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = post.badgeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = post.progressMessage,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilledTonalButton(
                                    onClick = { onSupportPost(post.id) },
                                    modifier = Modifier.testTag("support_post_${post.id}")
                                ) {
                                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Dukung (${post.supportCount})")
                                }
                                OutlinedButton(
                                    onClick = { onToggleComments(post.id) },
                                    modifier = Modifier.testTag("toggle_comments_${post.id}")
                                ) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isExpanded) "Tutup Balasan" else "Beri Komentar")
                                }
                            }

                            // Typed Comments Section (with Anti-SARA Filter)
                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    HorizontalDivider()
                                    Spacer(Modifier.height(8.dp))
                                    if (commentsState is UiState.Loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                    } else if (comments.isEmpty()) {
                                        Text(
                                            text = "Belum ada komentar dukungan. Tulis pesan penyemangat pertama!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        comments.forEach { comment ->
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                modifier = Modifier.padding(vertical = 5.dp)
                                            ) {
                                                AnonymousAvatar(
                                                    iconId = comment.authorAvatarId,
                                                    colorId = comment.authorAvatarColorId,
                                                    size = 28.dp
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        Text(
                                                            text = comment.authorAlias,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = comment.commentText,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = commentDraft,
                                            onValueChange = { if (it.length <= 200) commentDraft = it },
                                            placeholder = { Text("Ketik dukungan positif (anti-SARA, ejekan, & bohong)...") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("comment_input_${post.id}")
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        IconButton(
                                            onClick = {
                                                if (commentDraft.trim().length >= 2) {
                                                    onAddTypedComment(post.id, commentDraft) {
                                                        commentDraft = ""
                                                    }
                                                }
                                            },
                                            enabled = commentDraft.trim().length >= 2,
                                            modifier = Modifier.testTag("send_comment_${post.id}")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim komentar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Below the Feed: App Rating & Suggestions Section
            item {
                Spacer(Modifier.height(6.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))
                val avgRating = if (reviews.isNotEmpty()) {
                    String.format("%.1f", reviews.map { it.rating }.average())
                } else "5.0"

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Penilaian Aplikasi & Saran",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$avgRating (${reviews.size})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Kasih bintang dan tulis saranmu biar RESMOKE makin keren buat kita semua (identitasmu tetap aman!).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                IconButton(
                                    onClick = { selectedRating = star },
                                    modifier = Modifier.testTag("rating_star_$star")
                                ) {
                                    Icon(
                                        imageVector = if (star <= selectedRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = "$star bintang",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = suggestionDraft,
                            onValueChange = { if (it.length <= 280) suggestionDraft = it },
                            label = { Text("Tulis ulasan & saran fitur aplikasi...") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("app_suggestion_input")
                        )

                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (profile != null && suggestionDraft.trim().length >= 3) {
                                    onSubmitReview(selectedRating, suggestionDraft) {
                                        suggestionDraft = ""
                                    }
                                }
                            },
                            enabled = profile != null && suggestionDraft.trim().length >= 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_review_button")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Kirim Penilaian & Saran")
                        }
                    }
                }
            }

            if (reviews.isNotEmpty()) {
                items(reviews, key = { it.id }) { rev ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnonymousAvatar(
                                    iconId = rev.authorAvatarId,
                                    colorId = rev.authorAvatarColorId,
                                    size = 34.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = rev.authorAlias,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    repeat(rev.rating.toInt().coerceIn(1, 5)) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = rev.suggestionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreatorThankYou) {
        AlertDialog(
            onDismissRequest = onDismissCreatorThankYou,
            icon = {
                NapiMascot(
                    mode = MascotSlideMode.COMMUNITY,
                    size = 76.dp,
                    colorId = profile?.mascotColorId?.ifBlank { "mint" } ?: "mint",
                    accessoryId = profile?.mascotAccessoryId?.ifBlank { "none" } ?: "none",
                    isCelebrating = true
                )
            },
            title = {
                Text(
                    text = "Makasih Banyak dari Pembuat RESMOKE!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Terima kasih ya udah kasih penilaian dan saran buat RESMOKE!\n\nUcapan terima kasih tulus dari pembuat aplikasi:\nDWI FADIL\n\nSemangat terus hidup sehat tanpa asap rokok & vape!",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissCreatorThankYou,
                    modifier = Modifier.testTag("dismiss_creator_thanks_button")
                ) {
                    Text("Sama-sama, DWI FADIL!")
                }
            }
        )
    }
}
