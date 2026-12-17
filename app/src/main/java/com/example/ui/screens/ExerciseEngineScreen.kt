package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BaseLanguage
import com.example.data.Exercise
import com.example.data.ExerciseType
import com.example.data.KokToken
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.ui.components.AiTutorBottomSheet
import com.example.ui.components.Chunky3DButton
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.PitchContourBadge
import com.example.ui.components.RisaPatternStrip
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.viewmodel.AiTutorViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseEngineScreen(
    lesson: LessonUnit,
    isReviewSession: Boolean,
    hearts: Long,
    scriptMode: ScriptMode,
    baseLanguage: BaseLanguage,
    aiTutorViewModel: AiTutorViewModel,
    onMistake: (String) -> Unit,
    onComplete: (earnedXp: Int, masteredIds: List<String>) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val ext = LocalKokQuestColors.current
    val tutorState by aiTutorViewModel.uiState.collectAsStateWithLifecycle()

    val exercises = remember(lesson) { lesson.exercises }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    val masteredIds = remember { mutableStateListOf<String>() }

    // Per-card answer states
    var selectedChoice by remember { mutableStateOf<String?>(null) }
    val assembledTokens = remember { mutableStateListOf<KokToken>() }
    var submitted by remember { mutableStateOf(false) }
    var isCurrentCorrect by remember { mutableStateOf(false) }
    var showPhoneticGuide by remember { mutableStateOf(false) }
    var isPlayingAudio by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var isCompletedScreen by remember { mutableStateOf(false) }

    val mediaPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.value?.release()
            mediaPlayer.value = null
            aiTutorViewModel.reset()
        }
    }

    if (isCompletedScreen) {
        val earnedXp = (correctCount * 10 + 15).coerceAtLeast(15)
        LessonCompleteCelebration(
            lessonTitle = if (isReviewSession) "Quick Review Complete!" else lesson.lessonSubtitle.ifBlank { lesson.unitTitle },
            correctCount = correctCount,
            totalCount = exercises.size,
            earnedXp = earnedXp,
            isReviewSession = isReviewSession,
            onContinue = { onComplete(earnedXp, masteredIds.toList()) }
        )
        return
    }

    val exercise = exercises.getOrNull(currentIndex) ?: run {
        onClose()
        return
    }

    // Build deterministic shuffled choices per exercise
    val choiceOptions = remember(exercise.id, scriptMode, baseLanguage) {
        when (exercise.type) {
            ExerciseType.DIALOGUE_ROLEPLAY -> {
                val correct = exercise.kokborokFor(scriptMode)
                val dists = if (scriptMode == ScriptMode.BENGALI && exercise.distractorsBengali.isNotEmpty()) {
                    exercise.distractorsBengali
                } else {
                    exercise.distractors
                }
                (listOf(correct) + dists).distinct().shuffled(java.util.Random(exercise.id.hashCode().toLong()))
            }
            else -> {
                val correct = exercise.translations.forLanguage(baseLanguage)
                (listOf(correct) + exercise.distractors).distinct().shuffled(java.util.Random(exercise.id.hashCode().toLong()))
            }
        }
    }

    // Word bank for Snap-the-Suffix
    val suffixBank = remember(exercise.id) {
        val distractorTokens = exercise.distractors.mapIndexed { idx, txt ->
            KokToken(
                textRoman = txt,
                textBengali = exercise.distractorsBengali.getOrElse(idx) { txt },
                role = if (txt.startsWith("-")) "suffix" else "root",
                gloss = "extra tile"
            )
        }
        (exercise.tokens + distractorTokens).shuffled(java.util.Random(exercise.id.hashCode().toLong() + 7))
    }

    val progressFraction by animateFloatAsState(
        targetValue = (currentIndex + if (submitted) 1 else 0).toFloat() / exercises.size.coerceAtLeast(1),
        label = "lesson_progress"
    )

    fun triggerAudioOrPhoneticGuide() {
        if (exercise.audioUrl.isNotBlank()) {
            try {
                mediaPlayer.value?.release()
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(exercise.audioUrl)
                    setOnPreparedListener {
                        isPlayingAudio = true
                        start()
                    }
                    setOnCompletionListener {
                        isPlayingAudio = false
                    }
                    setOnErrorListener { _, _, _ ->
                        isPlayingAudio = false
                        showPhoneticGuide = true
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer.value = mp
            } catch (_: Exception) {
                isPlayingAudio = false
                showPhoneticGuide = true
            }
        } else {
            showPhoneticGuide = !showPhoneticGuide
        }
    }

    fun evaluateSubmission() {
        if (submitted) return
        val correct = when (exercise.type) {
            ExerciseType.SNAP_SUFFIX -> {
                assembledTokens.map { it.textRoman } == exercise.tokens.map { it.textRoman }
            }
            ExerciseType.DIALOGUE_ROLEPLAY -> {
                selectedChoice == exercise.kokborokFor(scriptMode)
            }
            else -> {
                selectedChoice == exercise.translations.forLanguage(baseLanguage)
            }
        }
        submitted = true
        isCurrentCorrect = correct
        if (correct) {
            correctCount++
            masteredIds.add(exercise.id)
        } else {
            onMistake(exercise.id)
        }
    }

    fun currentUserAnswerString(): String = when (exercise.type) {
        ExerciseType.SNAP_SUFFIX -> assembledTokens.joinToString(" ") { it.textFor(scriptMode) }
        else -> selectedChoice.orEmpty()
    }

    fun advanceToNextCard() {
        showPhoneticGuide = false
        submitted = false
        selectedChoice = null
        assembledTokens.clear()
        aiTutorViewModel.reset()
        if (currentIndex + 1 < exercises.size) {
            currentIndex++
        } else {
            isCompletedScreen = true
        }
    }

    if (showAiSheet) {
        AiTutorBottomSheet(
            exercise = exercise,
            userAnswer = currentUserAnswerString(),
            baseLanguage = baseLanguage,
            scriptMode = scriptMode,
            tutorState = tutorState,
            onRetry = {
                aiTutorViewModel.explainAnswer(
                    exercise = exercise,
                    userAnswer = currentUserAnswerString(),
                    wasCorrect = isCurrentCorrect,
                    baseLanguage = baseLanguage
                )
            },
            onDismiss = { showAiSheet = false }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Progress Bar & Hearts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_lesson_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit lesson",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction.coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = ext.emerald,
                        trackColor = ext.cardBorder,
                        strokeCap = StrokeCap.Round
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.crimsonSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Hearts remaining",
                            tint = ext.crimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$hearts",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.crimson,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Main Card Scroll Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Exercise Mode Label
                    val modeHeader = when (exercise.type) {
                        ExerciseType.MULTIPLE_CHOICE -> "Meaning & Context"
                        ExerciseType.SNAP_SUFFIX -> "Snap-the-Suffix Builder"
                        ExerciseType.TONE_QUIZ -> "Tone & Pitch Quiz"
                        ExerciseType.DIALOGUE_ROLEPLAY -> "Dialogue Roleplay"
                        ExerciseType.LYRIC_FILL -> "Lyric Challenge"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = modeHeader.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.crimson,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${currentIndex + 1} / ${exercises.size} • ${exercise.dialect}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Mechanic-Specific Prompt & Interaction
                    when (exercise.type) {
                        ExerciseType.SNAP_SUFFIX -> {
                            Chunky3DCard(
                                borderColor = ext.marigold,
                                lipColor = ext.marigoldDeep.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Tap roots & suffixes in order to build:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = exercise.translations.forLanguage(baseLanguage),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.headlineSmall.fontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LegendChip("Root", ext.crimson, ext.crimsonSoft)
                                    LegendChip("Suffix", ext.marigoldDeep, ext.marigoldSoft)
                                    LegendChip("Verb", ext.teal, ext.tealSoft)
                                }
                            }

                            // Assembly Tray
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 96.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(2.dp, ext.cardBorder, RoundedCornerShape(18.dp))
                                    .padding(12.dp)
                            ) {
                                if (assembledTokens.isEmpty()) {
                                    Text(
                                        text = "Tap word tiles below to snap the Kokborok phrase together...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        assembledTokens.forEachIndexed { idx, tok ->
                                            SuffixTile(
                                                token = tok,
                                                scriptMode = scriptMode,
                                                showGloss = true,
                                                enabled = !submitted,
                                                onClick = { assembledTokens.removeAt(idx) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Available Tile Bank
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                suffixBank.forEach { tok ->
                                    val alreadyUsed = assembledTokens.count { it == tok } >= suffixBank.count { it == tok }
                                    if (!alreadyUsed) {
                                        SuffixTile(
                                            token = tok,
                                            scriptMode = scriptMode,
                                            showGloss = false,
                                            enabled = !submitted,
                                            onClick = { assembledTokens.add(tok) }
                                        )
                                    }
                                }
                            }
                        }

                        ExerciseType.DIALOGUE_ROLEPLAY -> {
                            Chunky3DCard(
                                containerColor = ext.marigoldSoft,
                                borderColor = ext.marigold,
                                lipColor = ext.marigoldDeep.copy(alpha = 0.25f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = "Speaker dialogue",
                                        tint = ext.crimson,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (scriptMode == ScriptMode.BENGALI && exercise.dialoguePromptBengali.isNotBlank())
                                                exercise.dialoguePromptBengali else exercise.dialoguePromptRoman,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        exercise.dialoguePromptTranslations?.let { tr ->
                                            Text(
                                                text = tr.forLanguage(baseLanguage),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Choose the culturally natural Kokborok reply:",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            choiceOptions.forEachIndexed { idx, option ->
                                AnswerChoiceCard(
                                    label = option,
                                    isSelected = selectedChoice == option,
                                    submitted = submitted,
                                    isCorrectOption = option == exercise.kokborokFor(scriptMode),
                                    useBengaliFont = scriptMode == ScriptMode.BENGALI,
                                    testTag = "answer_option_$idx",
                                    onClick = { if (!submitted) selectedChoice = option }
                                )
                            }
                        }

                        ExerciseType.TONE_QUIZ, ExerciseType.MULTIPLE_CHOICE, ExerciseType.LYRIC_FILL -> {
                            Chunky3DCard(
                                borderColor = ext.crimson.copy(alpha = 0.35f),
                                lipColor = ext.crimsonDeep.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercise.kokborokFor(scriptMode),
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.headlineMedium.fontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (scriptMode == ScriptMode.ROMAN && exercise.kokborokBengali.isNotBlank()) {
                                            Text(
                                                text = exercise.kokborokBengali,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoBengaliFontFamily),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    // Speaker / Pronunciation Guide Button
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(ext.crimsonSoft)
                                            .border(1.5.dp, ext.crimson.copy(alpha = 0.4f), CircleShape)
                                            .clickable { triggerAudioOrPhoneticGuide() }
                                            .testTag("pronunciation_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAudio) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Play pronunciation or show phonetic pitch guide",
                                            tint = ext.crimson,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                if (exercise.type == ExerciseType.TONE_QUIZ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    PitchContourBadge(
                                        isHighTone = exercise.highToneCue,
                                        label = if (exercise.highToneCue) "HIGH TONE (Rising pitch / -h mark)" else "LOW / LEVEL TONE (Steady pitch)",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Phonetic Guide & Pitch Curve Fallback
                                AnimatedVisibility(visible = showPhoneticGuide) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ext.marigoldSoft)
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Phonetic & Pitch Guide",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.marigoldDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (exercise.tokens.isNotEmpty()) {
                                            Text(
                                                text = exercise.tokens.joinToString(" • ") { "${it.textRoman} (${it.gloss})" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (exercise.toneNote.isNotBlank()) {
                                            Text(
                                                text = exercise.toneNote,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        PitchContourBadge(
                                            isHighTone = exercise.highToneCue,
                                            label = if (exercise.highToneCue) "Rising High Pitch" else "Steady Level Pitch"
                                        )
                                    }
                                }
                            }

                            choiceOptions.forEachIndexed { idx, option ->
                                AnswerChoiceCard(
                                    label = option,
                                    isSelected = selectedChoice == option,
                                    submitted = submitted,
                                    isCorrectOption = option == exercise.translations.forLanguage(baseLanguage),
                                    useBengaliFont = baseLanguage == BaseLanguage.BN,
                                    testTag = "answer_option_$idx",
                                    onClick = { if (!submitted) selectedChoice = option }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Action Bar OR Slide-Up Feedback Banner
                val canSubmit = when (exercise.type) {
                    ExerciseType.SNAP_SUFFIX -> assembledTokens.isNotEmpty()
                    else -> selectedChoice != null
                }

                if (!submitted) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Chunky3DButton(
                            onClick = { evaluateSubmission() },
                            enabled = canSubmit,
                            containerColor = ext.emerald,
                            shadowColor = ext.emeraldDeep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("check_answer_button")
                        ) {
                            Text("CHECK ANSWER", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    AnimatedVisibility(
                        visible = true,
                        enter = slideInVertically { it },
                        exit = slideOutVertically { it }
                    ) {
                        val bannerBg = if (isCurrentCorrect) ext.emeraldSoft else ext.errorSoft
                        val bannerAccent = if (isCurrentCorrect) ext.emeraldDeep else ext.errorDeep
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bannerBg)
                                .border(1.5.dp, bannerAccent.copy(alpha = 0.35f))
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                    contentDescription = if (isCurrentCorrect) "Correct" else "Incorrect",
                                    tint = bannerAccent
                                )
                                Text(
                                    text = if (isCurrentCorrect) "Kaham! Correct!" else "Not quite! -1 Heart",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = bannerAccent
                                )
                            }
                            if (!isCurrentCorrect) {
                                Text(
                                    text = "Correct: ${exercise.kokborokFor(scriptMode)} — ${exercise.translations.forLanguage(baseLanguage)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (exercise.culturalNote.isNotBlank()) {
                                Text(
                                    text = exercise.culturalNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Chunky3DButton(
                                    onClick = {
                                        showAiSheet = true
                                        aiTutorViewModel.explainAnswer(
                                            exercise = exercise,
                                            userAnswer = currentUserAnswerString(),
                                            wasCorrect = isCurrentCorrect,
                                            baseLanguage = baseLanguage
                                        )
                                    },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    shadowColor = ext.cardShadowLip,
                                    contentColor = ext.crimson,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ask_ai_tutor_button")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Why? Ask AI", maxLines = 1)
                                }
                                Chunky3DButton(
                                    onClick = { advanceToNextCard() },
                                    containerColor = if (isCurrentCorrect) ext.emerald else ext.crimson,
                                    shadowColor = if (isCurrentCorrect) ext.emeraldDeep else ext.crimsonDeep,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("continue_exercise_button")
                                ) {
                                    Text("CONTINUE", fontWeight = FontWeight.ExtraBold)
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
private fun AnswerChoiceCard(
    label: String,
    isSelected: Boolean,
    submitted: Boolean,
    isCorrectOption: Boolean,
    useBengaliFont: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    val bg = when {
        submitted && isCorrectOption -> ext.emeraldSoft
        submitted && isSelected && !isCorrectOption -> ext.errorSoft
        isSelected -> ext.marigoldSoft
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        submitted && isCorrectOption -> ext.emerald
        submitted && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
        isSelected -> ext.marigold
        else -> ext.cardBorder
    }
    val lip = when {
        submitted && isCorrectOption -> ext.emeraldDeep
        submitted && isSelected && !isCorrectOption -> ext.errorDeep
        isSelected -> ext.marigoldDeep
        else -> ext.cardShadowLip
    }

    Chunky3DCard(
        onClick = onClick,
        containerColor = bg,
        borderColor = border,
        lipColor = lip,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = if (useBengaliFont) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SuffixTile(
    token: KokToken,
    scriptMode: ScriptMode,
    showGloss: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    val (bg, border, fg) = when (token.role) {
        "suffix" -> Triple(ext.marigoldSoft, ext.marigold, ext.marigoldDeep)
        "verb" -> Triple(ext.tealSoft, ext.teal, ext.tealDeep)
        "particle" -> Triple(ext.emeraldSoft, ext.emerald, ext.emeraldDeep)
        else -> Triple(ext.crimsonSoft, ext.crimson, ext.crimsonDeep)
    }
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(border.copy(alpha = 0.6f))
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(bg)
            .border(1.5.dp, border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = token.textFor(scriptMode),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily
                ),
                color = fg,
                fontWeight = FontWeight.Bold
            )
            if (showGloss && token.gloss.isNotBlank()) {
                Text(
                    text = token.gloss,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun LegendChip(label: String, fg: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LessonCompleteCelebration(
    lessonTitle: String,
    correctCount: Int,
    totalCount: Int,
    earnedXp: Int,
    isReviewSession: Boolean,
    onContinue: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ConfettiBurstOverlay(trigger = true)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(ext.marigoldSoft)
                        .border(4.dp, ext.marigold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Lesson complete trophy",
                        tint = ext.marigold,
                        modifier = Modifier.size(56.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Kaham! Lesson Complete!",
                    style = MaterialTheme.typography.displaySmall,
                    color = ext.crimson,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lessonTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Chunky3DCard(
                    borderColor = ext.marigold,
                    lipColor = ext.marigoldDeep.copy(alpha = 0.25f)
                ) {
                    RisaPatternStrip(height = 8.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EARNED XP", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("+$earnedXp", style = MaterialTheme.typography.headlineMedium, color = ext.marigoldDeep)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ACCURACY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            val pct = if (totalCount > 0) (correctCount * 100 / totalCount) else 100
                            Text("$pct%", style = MaterialTheme.typography.headlineMedium, color = ext.emerald)
                        }
                    }
                    if (isReviewSession) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "+1 Heart restored from Spaced Review!",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.crimson,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Chunky3DButton(
                    onClick = onContinue,
                    containerColor = ext.emerald,
                    shadowColor = ext.emeraldDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_complete_continue_button")
                ) {
                    Text("CONTINUE QUEST", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
