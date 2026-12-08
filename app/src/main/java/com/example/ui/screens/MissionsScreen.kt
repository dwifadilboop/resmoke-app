package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SeedContent
import com.example.model.BadgeDefinition
import com.example.model.ExerciseMission
import com.example.model.MissionProgress
import com.example.model.MissionTier
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.ExerciseHumanAnimator
import com.example.ui.components.MascotSlideMode
import com.example.ui.components.NapiMascot
import kotlin.math.ceil

@Composable
fun MissionsScreen(
    profileState: UiState<UserProfile?>,
    missionProgressState: UiState<List<MissionProgress>>,
    unlockedBadge: BadgeDefinition?,
    appreciationCount: Long?,
    onCompleteMission: (ExerciseMission) -> Unit,
    onDismissCelebration: () -> Unit,
    onWorkoutActiveChange: (Boolean) -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val progressList = (missionProgressState as? UiState.Success)?.data.orEmpty()
    val progressMap = remember(progressList) { progressList.associateBy { it.missionId } }

    var selectedTier by remember { mutableStateOf<MissionTier?>(null) }
    var activeMission by remember { mutableStateOf<ExerciseMission?>(null) }

    LaunchedEffect(activeMission != null) {
        onWorkoutActiveChange(activeMission != null)
    }

    DisposableEffect(Unit) {
        onDispose { onWorkoutActiveChange(false) }
    }

    val filteredMissions = remember(selectedTier) {
        if (selectedTier == null) SeedContent.exerciseMissions
        else SeedContent.exerciseMissions.filter { it.tier == selectedTier }
    }

    val earnedBadgeIds = profile?.earnedBadgeIds.orEmpty()
    val isCelebratingDialog = unlockedBadge != null || appreciationCount != null

    // Mode layar penuh langsung aktif saat pengguna memilih/menekan salah satu misi
    if (activeMission != null) {
        val currentMission = activeMission!!
        val projectedBadge = remember(currentMission.id, profile?.totalMissionsCompleted, earnedBadgeIds) {
            val newTotal = (profile?.totalMissionsCompleted ?: 0L) + 1L
            SeedContent.badgeDefinitions.firstOrNull { badge ->
                badge.id !in earnedBadgeIds &&
                    newTotal >= badge.requiredMissions &&
                    (!badge.requiresIntense || currentMission.tier == MissionTier.INTENSE)
            }
        }
        FullScreenWorkoutPlayer(
            mission = currentMission,
            potentialUnlockedBadge = projectedBadge,
            onMarkCompleted = {
                onCompleteMission(currentMission)
                activeMission = null
            },
            onExitConfirmed = {
                activeMission = null
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header dengan karakter Napi dalam mode olahraga
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Misi Gerak & Hadiah Apresiasi",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Kamu udah kelarin ${profile?.totalMissionsCompleted ?: 0} misi • ${earnedBadgeIds.size} lencana dikantongin!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            NapiMascot(
                                mode = MascotSlideMode.MISSIONS,
                                size = 78.dp,
                                colorId = profile?.mascotColorId?.ifBlank { "mint" } ?: "mint",
                                accessoryId = profile?.mascotAccessoryId?.ifBlank { "none" } ?: "none",
                                isCelebrating = isCelebratingDialog
                            )
                        }
                    }
                }

                // Rak Lencana Apresiasi
                item {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Koleksi Lencana Apresiasi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(SeedContent.badgeDefinitions, key = { it.id }) { badge ->
                                val unlocked = badge.id in earnedBadgeIds
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (unlocked) MaterialTheme.colorScheme.tertiaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.width(175.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (unlocked) "Diraih ✓" else "Terkunci",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (unlocked) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Tingkat Olahraga (Ringan -> Sedang -> Intens)
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = selectedTier == null,
                            onClick = { selectedTier = null },
                            label = { Text("Semua") }
                        )
                        MissionTier.entries.forEach { tier ->
                            FilterChip(
                                selected = selectedTier == tier,
                                onClick = { selectedTier = tier },
                                label = { Text(tier.label) },
                                modifier = Modifier.testTag("filter_tier_${tier.name.lowercase()}")
                            )
                        }
                    }
                }

                // Daftar Kartu Misi — ketuk langsung mulai mode olahraga layar penuh
                items(filteredMissions, key = { it.id }) { mission ->
                    val count = progressMap[mission.id]?.completedCount ?: 0L
                    val tierContainer = when (mission.tier) {
                        MissionTier.LIGHT -> MaterialTheme.colorScheme.primaryContainer
                        MissionTier.MODERATE -> MaterialTheme.colorScheme.secondaryContainer
                        MissionTier.INTENSE -> MaterialTheme.colorScheme.tertiaryContainer
                    }
                    val tierContent = when (mission.tier) {
                        MissionTier.LIGHT -> MaterialTheme.colorScheme.onPrimaryContainer
                        MissionTier.MODERATE -> MaterialTheme.colorScheme.onSecondaryContainer
                        MissionTier.INTENSE -> MaterialTheme.colorScheme.onTertiaryContainer
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { activeMission = mission }
                            .testTag("mission_card_${mission.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(color = tierContainer, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = "${mission.tier.label} • ${mission.durationSeconds / 60} Menit",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tierContent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (count > 0L) {
                                    Text(
                                        text = "Selesai ${count}x",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = mission.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = mission.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Manfaat Paru: ${mission.lungBenefit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { activeMission = mission },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_mission_${mission.id}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Mulai Olahraga Bareng")
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog apresiasi tambahan setelah menandai misi selesai
    if (unlockedBadge != null || appreciationCount != null) {
        AlertDialog(
            onDismissRequest = onDismissCelebration,
            icon = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mission_badge),
                        contentDescription = "Lencana apresiasi",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(48.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    NapiMascot(
                        mode = MascotSlideMode.MISSIONS,
                        size = 64.dp,
                        colorId = profile?.mascotColorId?.ifBlank { "mint" } ?: "mint",
                        accessoryId = profile?.mascotAccessoryId?.ifBlank { "none" } ?: "none",
                        isCelebrating = true
                    )
                }
            },
            title = {
                Text(
                    text = if (unlockedBadge != null) "Yeay! Lencana Baru: ${unlockedBadge.title}!"
                    else "Gokil! Kamu Udah Kelarin $appreciationCount Misi!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = unlockedBadge?.description
                        ?: "Keren abis! Setiap keringat dari olahragamu bantu paru-paru pulih dan bikin godaan rokok/vape minggat.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissCelebration,
                    modifier = Modifier.testTag("dismiss_appreciation_button")
                ) {
                    Text("Gas Lanjut!")
                }
            }
        )
    }
}

@Composable
private fun FullScreenWorkoutPlayer(
    mission: ExerciseMission,
    potentialUnlockedBadge: BadgeDefinition?,
    onMarkCompleted: () -> Unit,
    onExitConfirmed: () -> Unit
) {
    val totalMs = (mission.durationSeconds.coerceAtLeast(1) * 1000L)
    var remainingMs by remember(mission.id) { mutableLongStateOf(totalMs) }
    var animTimeSeconds by remember(mission.id) { mutableFloatStateOf(0f) }
    var isPaused by remember(mission.id) { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val isCompleted = remainingMs <= 0L

    // Tombol Back sistem meminta konfirmasi dulu sebelum keluar dari misi
    BackHandler {
        showExitConfirm = true
    }

    // Loop frame tunggal: saat Jeda ditekan, animasi dan timer berhenti tepat di posisi saat itu
    LaunchedEffect(mission.id, isPaused, isCompleted, showExitConfirm) {
        if (isPaused || showExitConfirm) return@LaunchedEffect
        var lastFrameNs = withFrameNanos { it }
        while (true) {
            withFrameNanos { nowNs ->
                val dtNs = (nowNs - lastFrameNs).coerceIn(0L, 100_000_000L)
                lastFrameNs = nowNs
                val dtSec = dtNs / 1_000_000_000f
                animTimeSeconds += dtSec
                if (!isCompleted) {
                    remainingMs = (remainingMs - (dtNs / 1_000_000L)).coerceAtLeast(0L)
                }
            }
        }
    }

    val remainingSeconds = ceil(remainingMs / 1000.0).toInt().coerceAtLeast(0)
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progressRatio = (1f - (remainingMs.toFloat() / totalMs.toFloat())).coerceIn(0f, 1f)

    // Tentukan instruksi aktif berdasarkan progres waktu
    val steps = mission.steps.ifEmpty { listOf("Ikuti gerakan bareng dengan nyaman!") }
    val stepIndex = ((progressRatio * steps.size).toInt()).coerceIn(0, steps.lastIndex)
    val activeInstruction = steps[stepIndex]

    val encouragementLine = when {
        isPaused -> "Istirahat sebentar nggak apa-apa, lanjut lagi kalau udah siap!"
        progressRatio < 0.34f -> "Ayo bareng, tarik napas!"
        progressRatio < 0.72f -> "Mantap banget! Terusin gerakannya bareng ya!"
        else -> "Dikit lagi kelar nih, napas kamu makin kuat!"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.30f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bagian Atas: Nama Misi & Timer Hitung Mundur Besar dalam Satu Baris + Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isPaused) "Sedang Dijeda" else "${mission.tier.label} • Ayo gerak bareng",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPaused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("workout_countdown_timer")
                )
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .testTag("workout_progress_bar")
            )

            // Bagian Tengah: Animasi Karakter Orang Berolahraga / Merayakan
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                ExerciseHumanAnimator(
                    missionId = mission.id,
                    animTimeSeconds = animTimeSeconds,
                    isCelebrating = isCompleted,
                    isPaused = isPaused && !isCompleted,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isCompleted) {
                // Setelah Timer Habis: Animasi merayakan + Lencana (jika diraih) + Tombol Tandai Misi Selesai
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Keren Abis! Misi Selesai!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Kamu baru aja ngasih napas segar ke paru-parumu dan menang lawan godaan rokok/vape!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )

                        if (potentialUnlockedBadge != null) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "Lencana diraih",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Lencana Diraih: ${potentialUnlockedBadge.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = potentialUnlockedBadge.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onMarkCompleted,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("finish_active_mission_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Tandai Misi Selesai", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                // Bagian Bawah: Satu instruksi langkah berjalan + Kalimat penyemangat + Tombol Jeda/Lanjut & Keluar
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = encouragementLine,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = activeInstruction,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { showExitConfirm = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("workout_exit_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Keluar")
                    }
                    Button(
                        onClick = { isPaused = !isPaused },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("workout_pause_resume_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPaused) "Lanjut" else "Jeda")
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Yakin mau keluar dari misi?") },
            text = { Text("Sayang banget lho kalau berhenti di tengah jalan. Yuk lanjut sebentar lagi demi paru-paru sehat!") },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitConfirm = false },
                    modifier = Modifier.testTag("cancel_exit_workout_button")
                ) {
                    Text("Lanjut Olahraga")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitConfirmed()
                    },
                    modifier = Modifier.testTag("confirm_exit_workout_button")
                ) {
                    Text("Ya, Keluar")
                }
            }
        )
    }
}
