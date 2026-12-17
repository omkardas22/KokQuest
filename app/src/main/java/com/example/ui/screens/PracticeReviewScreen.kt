package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BaseLanguage
import com.example.data.Exercise
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.data.StarterDataset
import com.example.ui.components.Chunky3DButton
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.RisaPatternStrip
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily

@Composable
fun PracticeReviewScreen(
    reviewExercises: List<Exercise>,
    hearts: Long,
    scriptMode: ScriptMode,
    baseLanguage: BaseLanguage,
    onStartReviewSession: (LessonUnit) -> Unit,
    onRefillHearts: () -> Unit
) {
    val ext = LocalKokQuestColors.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Spaced Repetition Hero Card
            item {
                Chunky3DCard(
                    borderColor = ext.teal,
                    lipColor = ext.tealDeep.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(ext.tealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = "Spaced repetition review",
                                    tint = ext.teal,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Spaced-Repetition Deck",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (reviewExercises.isEmpty())
                                        "Zero missed phrases waiting—great mastery!"
                                    else
                                        "${reviewExercises.size} missed item(s) ready for quick review",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Chunky3DButton(
                            onClick = {
                                val deckExercises = if (reviewExercises.isNotEmpty()) {
                                    reviewExercises.take(8)
                                } else {
                                    StarterDataset.starterUnits
                                        .flatMap { it.exercises }
                                        .filter { it.type != com.example.data.ExerciseType.LYRIC_FILL }
                                        .shuffled()
                                        .take(5)
                                }
                                onStartReviewSession(
                                    LessonUnit(
                                        unitId = "review_deck",
                                        unitTitle = "Spaced Repetition Review",
                                        lessonId = "review_session",
                                        lessonSubtitle = if (reviewExercises.isNotEmpty()) "Mistake Recovery Deck" else "Quick Mixed Practice",
                                        exercises = deckExercises
                                    )
                                )
                            },
                            containerColor = ext.teal,
                            shadowColor = ext.tealDeep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_review_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (reviewExercises.isNotEmpty())
                                    "REVIEW ${reviewExercises.size} MISTAKES (+1 ❤️)"
                                else
                                    "START QUICK MIXED PRACTICE",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    RisaPatternStrip(height = 8.dp)
                }
            }

            // Heart Refill Card when hearts < 5
            if (hearts < 5L) {
                item {
                    Chunky3DCard(
                        containerColor = ext.crimsonSoft,
                        borderColor = ext.crimson.copy(alpha = 0.45f),
                        lipColor = ext.crimsonDeep.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Hearts",
                                    tint = ext.crimson,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Running low on hearts ($hearts/5)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ext.crimsonDeep
                                    )
                                    Text(
                                        text = "Refill your hearts to keep exploring lessons.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Chunky3DButton(
                                onClick = onRefillHearts,
                                containerColor = ext.crimson,
                                shadowColor = ext.crimsonDeep,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .width(104.dp)
                                    .testTag("refill_hearts_button")
                            ) {
                                Text("Refill", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (reviewExercises.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ext.emeraldSoft)
                            .border(1.dp, ext.emerald.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "All caught up",
                            tint = ext.emerald,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Kaham! Your Mistake Queue is Clear",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.emeraldDeep,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Any question you miss in Learn or Songs will appear here automatically for spaced repetition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                item {
                    Text(
                        text = "Queued Review Cards (${reviewExercises.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(reviewExercises, key = { it.id }) { ex ->
                    Chunky3DCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ex.kokborokFor(scriptMode),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                                ),
                                color = ext.crimson
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ext.marigoldSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = ex.dialect,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.marigoldDeep
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ex.translations.forLanguage(baseLanguage),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (ex.toneNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tone: ${ex.toneNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
