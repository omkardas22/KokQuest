package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseType
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.ui.components.RisaPatternStrip
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.viewmodel.KokQuestUiState

@Composable
fun LearnPathScreen(
    uiState: KokQuestUiState,
    onStartLesson: (LessonUnit) -> Unit,
    onOpenSongLesson: (LessonUnit) -> Unit,
    onLockedNodeClicked: (LessonUnit) -> Unit
) {
    val ext = LocalKokQuestColors.current
    val completedSet = uiState.profile.completedLessonIds.toSet()
    val unlockedSet = (uiState.profile.unlockedLessonIds + listOf("u1_l1", "u3_l1")).toSet()

    val unitColors = listOf(
        Triple(ext.crimson, ext.crimsonDeep, Icons.Rounded.WavingHand),
        Triple(ext.teal, ext.tealDeep, Icons.Rounded.Restaurant),
        Triple(ext.marigoldDeep, Color(0xFF8A5404), Icons.Rounded.MusicNote),
        Triple(ext.emeraldDeep, Color(0xFF0E5329), Icons.Rounded.Star)
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            uiState.groupedUnits.forEachIndexed { unitIndex, (unitTitle, lessons) ->
                val (bannerColor, bannerLip, unitIcon) = unitColors[unitIndex % unitColors.size]
                val completedInUnit = lessons.count { it.lessonId in completedSet }

                item(key = "unit_header_$unitIndex") {
                    UnitHeaderCard(
                        unitNumber = unitIndex + 1,
                        title = unitTitle,
                        progressText = "$completedInUnit/${lessons.size} completed",
                        bannerColor = bannerColor,
                        lipColor = bannerLip,
                        icon = unitIcon,
                        scriptMode = uiState.scriptMode
                    )
                }

                items(lessons.size, key = { idx -> lessons[idx].lessonId }) { idx ->
                    val lesson = lessons[idx]
                    val isSongLesson = lesson.exercises.any { it.type == ExerciseType.LYRIC_FILL }
                    val isCompleted = lesson.lessonId in completedSet
                    val isUnlocked = lesson.lessonId in unlockedSet || lesson.customImported || isCompleted
                    val isActive = isUnlocked && !isCompleted

                    // Winding horizontal wave pattern
                    val waveOffsets = listOf(0.dp, (-64).dp, 0.dp, 64.dp)
                    val horizontalOffset = waveOffsets[(unitIndex * 2 + idx) % waveOffsets.size]

                    LessonPathNode(
                        lesson = lesson,
                        isCompleted = isCompleted,
                        isActive = isActive,
                        isUnlocked = isUnlocked,
                        isSongLesson = isSongLesson,
                        accentColor = bannerColor,
                        accentLip = bannerLip,
                        horizontalOffset = horizontalOffset,
                        scriptMode = uiState.scriptMode,
                        onClick = {
                            when {
                                !isUnlocked -> onLockedNodeClicked(lesson)
                                isSongLesson -> onOpenSongLesson(lesson)
                                else -> onStartLesson(lesson)
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun UnitHeaderCard(
    unitNumber: Int,
    title: String,
    progressText: String,
    bannerColor: Color,
    lipColor: Color,
    icon: ImageVector,
    scriptMode: ScriptMode
) {
    val shape = RoundedCornerShape(20.dp)
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .background(lipColor, shape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(bannerColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UNIT $unitNumber • $progressText",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                        ),
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            RisaPatternStrip(height = 8.dp)
        }
    }
}

@Composable
private fun LessonPathNode(
    lesson: LessonUnit,
    isCompleted: Boolean,
    isActive: Boolean,
    isUnlocked: Boolean,
    isSongLesson: Boolean,
    accentColor: Color,
    accentLip: Color,
    horizontalOffset: androidx.compose.ui.unit.Dp,
    scriptMode: ScriptMode,
    onClick: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val nodeColor = when {
        isCompleted -> ext.marigold
        isActive -> accentColor
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val nodeLip = when {
        isCompleted -> ext.marigoldDeep
        isActive -> accentLip
        else -> ext.cardBorder
    }
    val iconColor = when {
        isCompleted || isActive -> Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val previewPhrase = lesson.exercises.firstOrNull()?.kokborokFor(scriptMode).orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = horizontalOffset),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, accentColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isSongLesson) "SING & PLAY" else "START",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Box(contentAlignment = Alignment.Center) {
            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .border(4.dp, accentColor.copy(alpha = 0.28f), CircleShape)
                )
            }

            // 3D circular button
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .testTag("lesson_node_${lesson.lessonId}")
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 6.dp)
                        .clip(CircleShape)
                        .background(nodeLip)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(bottom = 6.dp)
                        .clip(CircleShape)
                        .background(nodeColor)
                        .border(3.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            !isUnlocked -> Icons.Rounded.Lock
                            isCompleted -> Icons.Rounded.Check
                            isSongLesson -> Icons.Rounded.MusicNote
                            else -> Icons.Rounded.PlayArrow
                        },
                        contentDescription = lesson.lessonSubtitle.ifBlank { lesson.lessonId },
                        tint = iconColor,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = lesson.lessonSubtitle.ifBlank { lesson.unitTitle },
            style = MaterialTheme.typography.titleSmall,
            color = if (isUnlocked) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (previewPhrase.isNotBlank()) {
            Text(
                text = previewPhrase,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.bodySmall.fontFamily
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
