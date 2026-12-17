package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BaseLanguage
import com.example.data.Exercise
import com.example.data.KokQuestJsonParser
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.data.StarterDataset
import com.example.ui.components.AiTutorBottomSheet
import com.example.ui.components.Chunky3DButton
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.RisaPatternStrip
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.viewmodel.AiTutorViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongsScreen(
    songLessons: List<LessonUnit>,
    scriptMode: ScriptMode,
    baseLanguage: BaseLanguage,
    aiTutorViewModel: AiTutorViewModel,
    onAwardBonusXp: (xpDelta: Int, missedExerciseId: String?) -> Unit,
    onSaveCustomizedTrack: (LessonUnit, (Result<Unit>) -> Unit) -> Unit
) {
    val ext = LocalKokQuestColors.current
    val tutorState by aiTutorViewModel.uiState.collectAsStateWithLifecycle()

    val availableSongs = remember(songLessons) {
        songLessons.ifEmpty { listOf(StarterDataset.starterUnits.last()) }
    }
    var selectedSongIdx by remember { mutableIntStateOf(0) }
    val activeSong = availableSongs.getOrElse(selectedSongIdx) { availableSongs.first() }
    val lyricLines = remember(activeSong) { activeSong.exercises.sortedBy { it.timestampSec } }
    val videoId = remember(activeSong) {
        lyricLines.firstOrNull { it.youtubeId.isNotBlank() }?.youtubeId ?: "M7lc1UVf-VE"
    }

    // Playback state: Embedded YouTube WebView + Fallback Timed Lyric Mode
    var useFallbackTimer by remember { mutableStateOf(true) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var currentSec by remember { mutableIntStateOf(0) }
    var sessionXp by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackPositive by remember { mutableStateOf(true) }
    val lineStatus = remember(activeSong.lessonId) { mutableStateMapOf<String, Boolean>() }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var aiTargetExercise by remember { mutableStateOf<Exercise?>(null) }
    var aiTargetAnswer by remember { mutableStateOf("") }

    val maxTrackSec = remember(lyricLines) {
        (lyricLines.maxOfOrNull { it.timestampSec } ?: 38) + 8
    }

    // Synchronized Fallback Clock
    LaunchedEffect(useFallbackTimer, isTimerRunning, activeSong.lessonId) {
        if (useFallbackTimer && isTimerRunning) {
            while (isTimerRunning) {
                delay(1000L)
                if (currentSec < maxTrackSec) {
                    currentSec += 1
                } else {
                    isTimerRunning = false
                }
            }
        }
    }

    // Determine active lyric line based on timestamp
    val activeLineIndex = remember(currentSec, lyricLines) {
        val idx = lyricLines.indexOfFirst { ex ->
            val answered = lineStatus.containsKey(ex.id)
            !answered && currentSec <= ex.timestampSec + 6
        }
        if (idx >= 0) idx else (lyricLines.lastIndex.coerceAtLeast(0))
    }
    val activeLine = lyricLines.getOrNull(activeLineIndex)

    if (aiTargetExercise != null) {
        AiTutorBottomSheet(
            exercise = aiTargetExercise!!,
            userAnswer = aiTargetAnswer,
            baseLanguage = baseLanguage,
            scriptMode = scriptMode,
            tutorState = tutorState,
            onRetry = {
                aiTutorViewModel.explainAnswer(
                    exercise = aiTargetExercise!!,
                    userAnswer = aiTargetAnswer,
                    wasCorrect = lineStatus[aiTargetExercise!!.id] == true,
                    baseLanguage = baseLanguage
                )
            },
            onDismiss = { aiTargetExercise = null }
        )
    }

    if (showCustomizeDialog) {
        CustomizeSongTrackDialog(
            currentSong = activeSong,
            currentVideoId = videoId,
            onDismiss = { showCustomizeDialog = false },
            onSave = { updatedLesson ->
                onSaveCustomizedTrack(updatedLesson) { res ->
                    if (res.isSuccess) {
                        showCustomizeDialog = false
                        currentSec = 0
                        lineStatus.clear()
                    }
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Banner
            Chunky3DCard(
                cornerRadius = 20.dp,
                borderColor = ext.crimson.copy(alpha = 0.35f),
                lipColor = ext.crimsonDeep.copy(alpha = 0.25f),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rwachak_songs_banner_1797234495483),
                        contentDescription = "Tripuri folk instruments banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(14.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RWACHAK • LYRIC-FILL MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.marigold
                                )
                                Text(
                                    text = activeSong.lessonSubtitle.ifBlank { activeSong.unitTitle },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable { showCustomizeDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("customize_track_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Customize track", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit ID", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }
                RisaPatternStrip(height = 8.dp)
            }

            // Song Selector Chips if multiple song units exist
            if (availableSongs.size > 1) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableSongs.forEachIndexed { idx, song ->
                        val selected = idx == selectedSongIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) ext.crimson else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    selectedSongIdx = idx
                                    currentSec = 0
                                    isTimerRunning = false
                                    lineStatus.clear()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = song.lessonSubtitle.ifBlank { song.lessonId },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Mode Toggle: Embedded YouTube Player vs Timed Lyric Fallback
            Chunky3DCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (useFallbackTimer) Icons.Rounded.Timer else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = ext.crimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (useFallbackTimer) "Timed Lyric Mode (Offline-Ready)" else "YouTube IFrame Player ($videoId)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (useFallbackTimer) "Switch off to load embedded YouTube video" else "Switch on if video restricts embedding",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = useFallbackTimer,
                        onCheckedChange = {
                            useFallbackTimer = it
                            isTimerRunning = false
                        },
                        modifier = Modifier.testTag("song_fallback_mode_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!useFallbackTimer) {
                    YouTubeIFrameEmbed(
                        videoId = videoId,
                        onTimestampUpdate = { sec -> currentSec = sec }
                    )
                } else {
                    // Built-in synchronized timer bar & play/pause/restart controls
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LinearProgressIndicator(
                            progress = { (currentSec.toFloat() / maxTrackSec.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = ext.crimson,
                            trackColor = ext.cardBorder,
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0:${currentSec.toString().padStart(2, '0')} / 0:${maxTrackSec.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.crimson,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Chunky3DButton(
                                    onClick = { isTimerRunning = !isTimerRunning },
                                    containerColor = if (isTimerRunning) ext.marigold else ext.crimson,
                                    shadowColor = if (isTimerRunning) ext.marigoldDeep else ext.crimsonDeep,
                                    contentColor = if (isTimerRunning) Color(0xFF1F1A17) else Color.White,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .width(124.dp)
                                        .testTag("song_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isTimerRunning) "Pause" else "Play",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isTimerRunning) "Pause" else "Play")
                                }
                                Chunky3DButton(
                                    onClick = {
                                        currentSec = 0
                                        isTimerRunning = true
                                        lineStatus.clear()
                                        comboCount = 0
                                        feedbackMessage = null
                                    },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    shadowColor = ext.cardBorder,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .width(56.dp)
                                        .testTag("song_restart_button")
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = "Restart song", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Score & Combo Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ext.marigoldSoft)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Session Bonus: +$sessionXp XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.marigoldDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ext.emeraldSoft)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Lyric Combo: ${comboCount}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.emeraldDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Active Blanked-Out Lyric Line & Word Chips
            if (activeLine != null) {
                val targetWord = activeLine.lyricBlankTarget(scriptMode)
                val fullLine = activeLine.kokborokFor(scriptMode)
                val answeredCorrectly = lineStatus[activeLine.id]
                val displayLine = if (answeredCorrectly == true) {
                    fullLine
                } else {
                    fullLine.replace(targetWord, " ______ ", ignoreCase = true)
                }

                val chips = remember(activeLine.id, scriptMode) {
                    val dists = if (scriptMode == ScriptMode.BENGALI && activeLine.distractorsBengali.isNotEmpty()) {
                        activeLine.distractorsBengali
                    } else {
                        activeLine.distractors
                    }
                    (listOf(targetWord) + dists).distinct().shuffled(java.util.Random(activeLine.id.hashCode().toLong()))
                }

                Chunky3DCard(
                    borderColor = ext.marigold,
                    lipColor = ext.marigoldDeep.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LINE ${activeLineIndex + 1}/${lyricLines.size} • @ 0:${activeLine.timestampSec.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.crimson,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeLine.needsNativeReview) {
                            Text(
                                text = "Editable Demo Timing",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.marigoldDeep
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = displayLine,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.headlineSmall.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = activeLine.translations.forLanguage(baseLanguage),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Tap the missing Kokborok word before the beat passes:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        chips.forEachIndexed { idx, chip ->
                            Chunky3DButton(
                                onClick = {
                                    val isHit = chip.equals(targetWord, ignoreCase = true)
                                    lineStatus[activeLine.id] = isHit
                                    if (isHit) {
                                        comboCount += 1
                                        val bonus = 15 + (comboCount * 2)
                                        sessionXp += bonus
                                        feedbackPositive = true
                                        feedbackMessage = "Kaham! +$bonus Bonus XP — '$targetWord' matched!"
                                        onAwardBonusXp(bonus, null)
                                        if (activeLineIndex + 1 < lyricLines.size) {
                                            currentSec = lyricLines[activeLineIndex + 1].timestampSec - 2
                                        }
                                    } else {
                                        comboCount = 0
                                        feedbackPositive = false
                                        feedbackMessage = "Missed! The lyric word was '$targetWord' (saved to Review)."
                                        onAwardBonusXp(0, activeLine.id)
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                shadowColor = ext.cardShadowLip,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .widthIn(min = 120.dp)
                                    .testTag("lyric_chip_$idx")
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleSmall.fontFamily
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (feedbackMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (feedbackPositive) ext.emeraldSoft else ext.errorSoft)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = feedbackMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (feedbackPositive) ext.emeraldDeep else ext.errorDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    aiTargetExercise = activeLine
                                    aiTargetAnswer = targetWord
                                    aiTutorViewModel.explainAnswer(
                                        exercise = activeLine,
                                        userAnswer = targetWord,
                                        wasCorrect = feedbackPositive,
                                        baseLanguage = baseLanguage
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.crimson)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI Tutor", color = ext.crimson)
                            }
                        }
                    }
                }
            }

            // Full Song Lyric Timeline Preview
            Text(
                text = "Synced Lyric Lines",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            lyricLines.forEachIndexed { idx, line ->
                val done = lineStatus[line.id]
                val isCurrent = idx == activeLineIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                done == true -> ext.emeraldSoft
                                isCurrent -> ext.marigoldSoft
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                        .border(1.dp, if (isCurrent) ext.marigold else ext.cardBorder, RoundedCornerShape(14.dp))
                        .clickable { currentSec = line.timestampSec }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "0:${line.timestampSec.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.crimson,
                        fontWeight = FontWeight.Bold
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (done == true) line.kokborokFor(scriptMode)
                            else line.kokborokFor(scriptMode).replace(line.lyricBlankTarget(scriptMode), "____", ignoreCase = true),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
                            ),
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = line.translations.forLanguage(baseLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeIFrameEmbed(
    videoId: String,
    onTimestampUpdate: (Int) -> Unit
) {
    val html = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <body style="margin:0;padding:0;background:#1A1412;">
          <div id="player" style="width:100vw;height:100vh;"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                width: '100%',
                height: '100%',
                videoId: '$videoId',
                playerVars: { 'playsinline': 1, 'rel': 0, 'modestbranding': 1 },
                events: {
                  'onReady': function() {
                    setInterval(function() {
                      if (player && player.getCurrentTime) {
                        KokQuestBridge.onTime(Math.floor(player.getCurrentTime()));
                      }
                    }, 1000);
                  }
                }
              });
            }
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onTime(sec: Int) {
                            post { onTimestampUpdate(sec) }
                        }
                    },
                    "KokQuestBridge"
                )
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { webView ->
            if (webView.tag != videoId) {
                webView.tag = videoId
                webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(14.dp))
    )
}

@Composable
private fun CustomizeSongTrackDialog(
    currentSong: LessonUnit,
    currentVideoId: String,
    onDismiss: () -> Unit,
    onSave: (LessonUnit) -> Unit
) {
    var videoIdInput by remember { mutableStateOf(currentVideoId) }
    var jsonInput by remember { mutableStateOf(KokQuestJsonParser.toPrettyJson(currentSong)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Song & Lyrics") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Update the YouTube Video ID or adjust timestamped Kokborok lyric exercises below:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = videoIdInput,
                    onValueChange = { videoIdInput = it.trim() },
                    label = { Text("YouTube Video ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_youtube_id_input")
                )
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Timestamped Lyric JSON") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 260.dp)
                        .testTag("edit_lyrics_json_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = KokQuestJsonParser.parseUnitsFromJson(jsonInput, markCustom = true)
                    parsed.onSuccess { units ->
                        val baseUnit = units.first()
                        val updated = baseUnit.copy(
                            exercises = baseUnit.exercises.map { ex ->
                                ex.copy(youtubeId = videoIdInput.ifBlank { ex.youtubeId })
                            }
                        )
                        onSave(updated)
                    }.onFailure { err ->
                        errorMsg = err.message
                    }
                },
                modifier = Modifier.testTag("save_custom_song_button")
            ) {
                Text("Save Track", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
