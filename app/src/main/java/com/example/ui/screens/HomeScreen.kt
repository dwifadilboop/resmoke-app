package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SeedContent
import com.example.model.CravingLog
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AnonymousAvatar
import com.example.ui.components.MascotSlideMode
import com.example.ui.components.NapiMascot

@Composable
fun HomeScreen(
    profileState: UiState<UserProfile?>,
    cravingLogsState: UiState<List<CravingLog>>,
    actionMessage: String?,
    onClearActionMessage: () -> Unit,
    onOpenProfileEdit: () -> Unit,
    onOpenEmergencyBreathing: () -> Unit,
    onSubmitCravingLog: (
        urgeFrequency: Long,
        intensity: String,
        resistedCount: Long,
        estimatedSpendIdr: Long,
        estimatedSavedIdr: Long,
        triggerNote: String
    ) -> Unit,
    onSignOutClick: () -> Unit,
    computeStats: (UserProfile?, List<CravingLog>) -> Triple<Long, Double, Long>
) {
    val profile = (profileState as? UiState.Success)?.data
    val logs = (cravingLogsState as? UiState.Success)?.data.orEmpty()
    val (daysSmokeFree, hoursSmokeFree, totalSavedIdr) = computeStats(profile, logs)

    var urgeFreqText by remember { mutableStateOf("2") }
    var resistedText by remember { mutableStateOf("2") }
    var spendTodayText by remember { mutableStateOf("0") }
    var selectedIntensity by remember { mutableStateOf("RINGAN") }
    var triggerNote by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Identity Card + Constant Napi Mascot
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val profileAccessory = profile?.mascotAccessoryId?.ifBlank { profile.avatarIconId } ?: "none"
                        val profileColor = profile?.mascotColorId?.ifBlank { profile.avatarColorId } ?: "mint"
                        AnonymousAvatar(
                            iconId = profileAccessory,
                            colorId = profileColor,
                            size = 58.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(29.dp))
                                .clickable(onClick = onOpenProfileEdit)
                                .testTag("open_edit_avatar")
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.anonymousAlias ?: "Lagi nyiapin...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "RESMOKE • Ketuk profil Napi buat ubah gaya",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable(onClick = onOpenProfileEdit)
                            )
                        }
                        IconButton(
                            onClick = onOpenProfileEdit,
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Ubah nama samaran dan profil Napi")
                        }
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = "Keluar akun")
                        }
                    }
                }
            }

            if (profileState is UiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = profileState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Hero Recovery & Savings Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_breath),
                            contentDescription = "Ilustrasi paru segar bebas asap",
                            contentScale = ContentScale.Crop,
                            alpha = 0.25f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Text(
                                text = "Hai Pejuang! Ini Progres Bebas Rokok & Vape Kamu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "$daysSmokeFree Hari Bersih",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Savings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Uang Dihemat", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                SeedContent.formatRupiah(totalSavedIdr),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Streak & Misi", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                "${profile?.currentStreakDays ?: 1} hr • ${profile?.totalMissionsCompleted ?: 0} misi",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Emergency Craving Relief Button
            item {
                Button(
                    onClick = onOpenEmergencyBreathing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("emergency_breath_button")
                ) {
                    Icon(Icons.Rounded.Air, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "DARURAT: Lagi Pengin Ngerokok? Klik Sini!",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (actionMessage != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = actionMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onClearActionMessage) {
                                Text("Siap!")
                            }
                        }
                    }
                }
            }

            // Daily Craving & Spending Input Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ceritain Keinginan & Pengeluaran Hari Ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Isi jujur aja ya—berapa kali muncul godaan merokok/vape hari ini dan kira-kira uang yang kepakai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = urgeFreqText,
                                onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) urgeFreqText = it },
                                label = { Text("Berapa kali ingin") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("urge_frequency_input")
                            )
                            OutlinedTextField(
                                value = resistedText,
                                onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) resistedText = it },
                                label = { Text("Berhasil ditahan") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("resisted_count_input")
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Tingkat Dorongan", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("RINGAN", "SEDANG", "KUAT").forEach { tier ->
                                FilterChip(
                                    selected = selectedIntensity == tier,
                                    onClick = { selectedIntensity = tier },
                                    label = { Text(tier.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = spendTodayText,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 7) spendTodayText = it },
                            label = { Text("Uang rokok/vape terpakai hari ini (Rp, isi 0 jika bersih)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_spend_input")
                        )

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = triggerNote,
                            onValueChange = { if (it.length <= 160) triggerNote = it },
                            label = { Text("Pemicu hari ini (opsional, misal: stres / ajakan teman)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val freq = (urgeFreqText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                val resisted = (resistedText.toLongOrNull() ?: 0L).coerceIn(0L, 100L)
                                val spend = (spendTodayText.toLongOrNull() ?: 0L).coerceIn(0L, 5_000_000L)
                                val baseline = profile?.dailySpendBaselineIdr ?: 25000L
                                val saved = (baseline - spend).coerceAtLeast(0L)
                                onSubmitCravingLog(freq, selectedIntensity, resisted, spend, saved, triggerNote)
                                triggerNote = ""
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_craving_log_button")
                        ) {
                            Text("Simpan Catatan Hari Ini")
                        }
                    }
                }
            }

            // Body Recovery Timeline
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Timeline Pemulihan Tubuh",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        SeedContent.recoveryMilestones.forEach { milestone ->
                            val ratio = (hoursSmokeFree / milestone.hoursRequired).toFloat().coerceIn(0f, 1f)
                            val unlocked = ratio >= 1f
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${milestone.timeLabel} — ${milestone.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (unlocked) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Tercapai",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${(ratio * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = milestone.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Recent Craving Logs Header
            item {
                Text(
                    text = "Riwayat Catatan Harian Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (cravingLogsState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (logs.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Belum ada catatan hari ini. Isi data keinginan & uangmu di atas untuk mulai memantau pola pemicu!",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(logs.take(5), key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Ingin ${log.urgeFrequency}x • Ditahan ${log.resistedCount}x (${log.intensity})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "+${SeedContent.formatRupiah(log.estimatedSavedIdr)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (log.triggerNote.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Pemicu: ${log.triggerNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
