package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.MascotSlideMode
import com.example.ui.components.NapiMascot
import kotlinx.coroutines.delay

@Composable
fun EmergencyBreathingModal(
    mascotColorId: String = "mint",
    mascotAccessoryId: String = "none",
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    // Siklus 4-4-6: 0..3 Tarik (4d), 4..7 Tahan (4d), 8..13 Embus (6d) -> total 14d
    var cycleSecond by remember { mutableIntStateOf(0) }
    var completedCycles by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            val next = (cycleSecond + 1) % 14
            if (next == 0) completedCycles += 1
            cycleSecond = next
        }
    }

    val (phaseTitle, phaseHint, phaseCountdown, breathProgress) = when {
        cycleSecond < 4 -> {
            val rem = 4 - cycleSecond
            Quad("Tarik Napas Pelan", "Hirup udara bersih lewat hidung bareng Napi...", rem, (cycleSecond + 1) / 4f)
        }
        cycleSecond < 8 -> {
            val rem = 8 - cycleSecond
            Quad("Tahan Sebentar", "Rasakan paru-parumu mengembang tenang", rem, 1.0f)
        }
        else -> {
            val rem = 14 - cycleSecond
            val prog = 1f - ((cycleSecond - 8 + 1) / 6f)
            Quad("Embuskan Perlahan", "Lepasin keinginan ngerokok/vape lewat embusan napas", rem, prog.coerceIn(0.15f, 1f))
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .safeDrawingPadding()
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("close_breathing_button")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup latihan napas")
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Mode Darurat: Tahan Bareng Yuk!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tenang, rasa pengin merokok cuma memuncak 3–5 menit kok. Ikutin napas Napi dulu ya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                NapiMascot(
                    mode = MascotSlideMode.BREATHING,
                    size = 180.dp,
                    colorId = mascotColorId,
                    accessoryId = mascotAccessoryId,
                    breathProgress = breathProgress
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "$phaseCountdown",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = phaseTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = phaseHint,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(20.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "Udah $completedCycles siklus nih • Abis ini minum air dingin yuk!",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("breathing_done_button")
                ) {
                    Text("Aku Udah Jauh Lebih Tenang")
                }
            }
        }
    }
}

private data class Quad(
    val title: String,
    val hint: String,
    val countdown: Int,
    val progress: Float
)
