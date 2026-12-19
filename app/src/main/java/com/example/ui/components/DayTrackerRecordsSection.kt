package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.AppHaptics
import com.example.util.DayTrackerAudioPlayer
import com.example.util.DayTrackerStorage
import com.example.util.VoiceNoteEntry
import kotlinx.coroutines.delay

@Composable
fun DayTrackerRecordsSection(
    cardNumber: Int?,
    themeColor: Color,
    includeVoiceNotes: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (cardNumber == null || cardNumber <= 0) return

    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        DayTrackerStorage.ensureLoaded(context)
    }

    LaunchedEffect(DayTrackerAudioPlayer.isPlaying, DayTrackerAudioPlayer.playingId) {
        while (DayTrackerAudioPlayer.isPlaying) {
            DayTrackerAudioPlayer.refreshProgress()
            delay(100L)
        }
    }

    DisposableEffect(cardNumber) {
        onDispose {
            DayTrackerAudioPlayer.stop()
        }
    }

    // recordsVersion okunarak ekleme/silmelerde otomatik yeniden çizim sağlanır
    val version = DayTrackerStorage.recordsVersion
    val noteVoicePaths = com.example.ui.notes.NotesDocumentStore.voiceBlockPathsForKey(cardNumber.toString())
    val voiceNotes = if (includeVoiceNotes) {
        DayTrackerStorage.getVoiceNotes(cardNumber).filterNot { it.filePath in noteVoicePaths }
    } else {
        emptyList()
    }
    val sleepRecords = DayTrackerStorage.getSleepRecords(cardNumber)

    if (voiceNotes.isEmpty() && sleepRecords.isEmpty() && version >= 0) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("day_tracker_records_section_$cardNumber"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (sleepRecords.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerSectionHeader(title = "UYKU KAYITLARI", themeColor = themeColor)

                sleepRecords.forEach { rec ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = themeColor.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.20f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sleep_record_card_${rec.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(themeColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bedtime,
                                            contentDescription = "Uyku Kaydı",
                                            tint = themeColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "${rec.startLabel} – ${rec.endLabel}",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                        )
                                        Text(
                                            text = buildString {
                                                append("Toplam: ${DayTrackerStorage.formatDurationShort(rec.durationSec)}")
                                                if (rec.snoreClips.isNotEmpty()) {
                                                    append(" · ${rec.snoreClips.size} gece ses klibi")
                                                }
                                            },
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 12.sp,
                                                color = Color(0xFF475569)
                                            )
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            AppHaptics.performClick(view, haptic)
                                            DayTrackerStorage.deleteSleepRecord(context, cardNumber, rec.id)
                                        }
                                        .padding(6.dp)
                                        .testTag("delete_sleep_record_${rec.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Uyku Kaydını Sil",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            if (rec.snoreClips.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    rec.snoreClips.forEachIndexed { idx, clip ->
                                        AudioClipRow(
                                            entry = clip,
                                            title = "Gece Sesi #${idx + 1} · ${clip.timeLabel}",
                                            isSnore = true,
                                            themeColor = themeColor,
                                            onDelete = null
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (voiceNotes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TrackerSectionHeader(title = "SESLİ NOTLAR", themeColor = themeColor)

                voiceNotes.forEach { note ->
                    AudioClipRow(
                        entry = note,
                        title = "Sesli Not · ${note.timeLabel}",
                        isSnore = false,
                        themeColor = themeColor,
                        onDelete = {
                            AppHaptics.performClick(view, haptic)
                            DayTrackerStorage.deleteVoiceNote(context, cardNumber, note.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackerSectionHeader(
    title: String,
    themeColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        themeColor.copy(alpha = 0.14f),
                        themeColor.copy(alpha = 0.06f),
                        themeColor.copy(alpha = 0.015f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            themeColor,
                            themeColor.copy(alpha = 0.70f)
                        )
                    ),
                    RoundedCornerShape(2.dp)
                )
        )
        Text(
            text = title,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.1.sp,
                color = Color(0xFF475569)
            )
        )
    }
}

@Composable
private fun AudioClipRow(
    entry: VoiceNoteEntry,
    title: String,
    isSnore: Boolean,
    themeColor: Color,
    onDelete: (() -> Unit)?
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val isActiveEntry = DayTrackerAudioPlayer.playingId == entry.id
    val isCurrentlyPlaying = isActiveEntry && DayTrackerAudioPlayer.isPlaying
    val playProgress = if (isActiveEntry) DayTrackerAudioPlayer.progress else 0f

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(
            width = 1.dp,
            color = if (isActiveEntry) themeColor.copy(alpha = 0.45f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audio_clip_row_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(themeColor)
                    .clickable {
                        AppHaptics.performClick(view, haptic)
                        DayTrackerAudioPlayer.togglePlay(entry)
                    }
                    .testTag("play_audio_btn_${entry.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCurrentlyPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isCurrentlyPlaying) "Duraklat" else "Oynat",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isSnore) Icons.Default.GraphicEq else Icons.Default.Mic,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = title,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Color(0xFF0F172A)
                            )
                        )
                    }
                    Text(
                        text = DayTrackerStorage.formatDurationClock(entry.durationSec),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(themeColor.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(playProgress.coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(themeColor)
                    )
                }
            }

            if (onDelete != null) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onDelete() }
                        .padding(6.dp)
                        .testTag("delete_voice_note_${entry.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Sesli Notu Sil",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
