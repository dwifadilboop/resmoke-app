package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SeedContent
import com.example.model.UserProfile
import com.example.util.ContentSafetyFilter
import com.example.viewmodel.AutoSaveStatus
import kotlinx.coroutines.delay

fun resolveMascotColorId(rawColorId: String): String {
    if (SeedContent.mascotColors.any { it.id == rawColorId }) return rawColorId
    return when (rawColorId) {
        "emerald" -> "lime"
        "indigo" -> "lavender"
        "rose" -> "coral"
        else -> "mint"
    }
}

fun resolveMascotAccessoryId(rawIconId: String): String {
    return if (SeedContent.mascotAccessories.any { it.id == rawIconId }) rawIconId else "none"
}

fun resolveAvatarColor(colorId: String): Color {
    val mascotId = resolveMascotColorId(colorId)
    val hex = SeedContent.mascotColors.firstOrNull { it.id == mascotId }?.bottomHex ?: 0xFF0D9488
    return Color(hex)
}

/**
 * Karakter Napi kustom pengguna sekarang sekaligus menjadi foto profil anonimnya
 * di Beranda, Editor Profil, dan seluruh Feed/Komentar/Ulasan Komunitas.
 */
@Composable
fun AnonymousAvatar(
    iconId: String,
    colorId: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val mascotColorId = resolveMascotColorId(colorId)
    val mascotAccessoryId = resolveMascotAccessoryId(iconId)
    val bgColor = resolveAvatarColor(mascotColorId)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.16f))
            .border(2.dp, bgColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        NapiMascot(
            mode = MascotSlideMode.HOME,
            size = size * 0.90f,
            colorId = mascotColorId,
            accessoryId = mascotAccessoryId
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileEditSheet(
    profile: UserProfile,
    autoSaveStatus: AutoSaveStatus,
    onAutoSave: (
        alias: String,
        iconId: String,
        colorId: String,
        mascotColorId: String,
        mascotAccessoryId: String,
        cigarettes: Long,
        spendIdr: Long
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMascotColor = resolveMascotColorId(profile.mascotColorId.ifBlank { profile.avatarColorId })
    val initialMascotAccessory = resolveMascotAccessoryId(profile.mascotAccessoryId.ifBlank { profile.avatarIconId })

    var alias by remember(profile.userId) { mutableStateOf(profile.anonymousAlias) }
    var selectedMascotColor by remember(profile.userId) { mutableStateOf(initialMascotColor) }
    var selectedMascotAccessory by remember(profile.userId) { mutableStateOf(initialMascotAccessory) }
    var cigarettesText by remember(profile.userId) { mutableStateOf(profile.dailyCigaretteBaseline.toString()) }
    var spendText by remember(profile.userId) { mutableStateOf(profile.dailySpendBaselineIdr.toString()) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Simpan otomatis setiap kali pengguna mengubah nama samaran, tampilan Napi (profil), atau data awal
    LaunchedEffect(
        alias,
        selectedMascotColor,
        selectedMascotAccessory,
        cigarettesText,
        spendText
    ) {
        val trimmed = alias.trim()
        if (trimmed.length < 2) {
            localError = "Nama samaran minimal 2 huruf ya."
            return@LaunchedEffect
        }
        val mod = ContentSafetyFilter.checkText(trimmed)
        if (!mod.isClean) {
            localError = mod.message
            return@LaunchedEffect
        }
        localError = null
        delay(500L)
        val cigs = (cigarettesText.toLongOrNull() ?: profile.dailyCigaretteBaseline).coerceIn(0L, 200L)
        val spend = (spendText.toLongOrNull() ?: profile.dailySpendBaselineIdr).coerceIn(0L, 5_000_000L)
        if (trimmed != profile.anonymousAlias ||
            selectedMascotColor != initialMascotColor ||
            selectedMascotAccessory != initialMascotAccessory ||
            selectedMascotColor != profile.avatarColorId ||
            selectedMascotAccessory != profile.avatarIconId ||
            cigs != profile.dailyCigaretteBaseline ||
            spend != profile.dailySpendBaselineIdr ||
            !profile.onboardingCompleted
        ) {
            onAutoSave(
                trimmed,
                selectedMascotAccessory,
                selectedMascotColor,
                selectedMascotColor,
                selectedMascotAccessory,
                cigs,
                spend
            )
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnonymousAvatar(
                    iconId = selectedMascotAccessory,
                    colorId = selectedMascotColor,
                    size = 62.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profil & Karakter Napi Kamu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Karakter Napi yang kamu dandanin otomatis jadi foto profilmu!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            val statusText = when {
                localError != null -> localError!!
                autoSaveStatus is AutoSaveStatus.Saving -> "Lagi nyimpen perubahanmu..."
                autoSaveStatus is AutoSaveStatus.Saved -> "Berhasil tersimpan otomatis!"
                autoSaveStatus is AutoSaveStatus.Error -> autoSaveStatus.message
                else -> "Ubah apa aja di sini, langsung tersimpan otomatis"
            }
            val statusContainerColor = when {
                localError != null || autoSaveStatus is AutoSaveStatus.Error -> MaterialTheme.colorScheme.errorContainer
                autoSaveStatus is AutoSaveStatus.Saved -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.secondaryContainer
            }
            Surface(
                color = statusContainerColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = alias,
                onValueChange = { if (it.length <= 30) alias = it },
                label = { Text("Nama Samaran Pilihanmu") },
                supportingText = { Text("2–30 karakter, bebas SARA, ejekan, atau kata bohong") },
                singleLine = true,
                trailingIcon = {
                    IconButton(
                        onClick = { alias = SeedContent.generateRandomAlias() },
                        modifier = Modifier.testTag("random_alias_button")
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = "Acak nama samaran")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alias_input")
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NapiMascot(
                            mode = MascotSlideMode.HOME,
                            size = 76.dp,
                            colorId = selectedMascotColor,
                            accessoryId = selectedMascotAccessory
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dandanin Profil Napi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pilih warna dan aksesoris biar profilmu makin unik!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Warna Karakter", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SeedContent.mascotColors.forEach { mc ->
                            val isSelected = selectedMascotColor == mc.id
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(mc.bottomHex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedMascotColor = mc.id }
                                    .testTag("mascot_color_${mc.id}")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Aksesoris Karakter", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SeedContent.mascotAccessories.forEach { acc ->
                            FilterChip(
                                selected = selectedMascotAccessory == acc.id,
                                onClick = { selectedMascotAccessory = acc.id },
                                label = { Text(acc.label) },
                                modifier = Modifier.testTag("mascot_acc_${acc.id}")
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider()
            Spacer(Modifier.height(14.dp))
            Text("Kebiasaan Awal Kamu (buat hitung tabungan)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = cigarettesText,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) cigarettesText = it },
                    label = { Text("Batang / Sesi per Hari") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = spendText,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 7) spendText = it },
                    label = { Text("Uang Harian (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))
            AnimatedVisibility(visible = true) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("close_profile_sheet_button")
                ) {
                    Text("Sip, Simpan & Lanjut!")
                }
            }
        }
    }
}
