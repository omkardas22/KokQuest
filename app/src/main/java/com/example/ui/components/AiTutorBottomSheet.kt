package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BaseLanguage
import com.example.data.Exercise
import com.example.data.ScriptMode
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.viewmodel.AiTutorUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiTutorBottomSheet(
    exercise: Exercise,
    userAnswer: String,
    baseLanguage: BaseLanguage,
    scriptMode: ScriptMode,
    tutorState: AiTutorUiState,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.crimsonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Grammar Tutor",
                        tint = ext.crimson
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Kokborok Grammar Tutor",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explaining in ${baseLanguage.displayName} • Dialect: ${exercise.dialect}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Grounded phrase breakdown summary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, ext.cardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = exercise.kokborokFor(scriptMode),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                        ),
                        color = ext.crimson
                    )
                    Text(
                        text = exercise.translations.forLanguage(baseLanguage),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (userAnswer.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your answer: $userAnswer",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (exercise.tokens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            exercise.tokens.forEach { tok ->
                                val chipBg = when (tok.role) {
                                    "suffix" -> ext.marigoldSoft
                                    "verb" -> ext.tealSoft
                                    "particle" -> ext.emeraldSoft
                                    else -> ext.crimsonSoft
                                }
                                val chipFg = when (tok.role) {
                                    "suffix" -> ext.marigoldDeep
                                    "verb" -> ext.teal
                                    "particle" -> ext.emeraldDeep
                                    else -> ext.crimson
                                }
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(chipBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = tok.textFor(scriptMode),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = chipFg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${tok.role}: ${tok.gloss}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chipFg.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (tutorState) {
                AiTutorUiState.Idle, AiTutorUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = ext.crimson,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Analyzing Kokborok roots, suffixes & tone...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is AiTutorUiState.Streaming -> {
                    Text(
                        text = tutorState.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                is AiTutorUiState.Success -> {
                    Text(
                        text = tutorState.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (baseLanguage == BaseLanguage.BN) NotoBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("ai_tutor_explanation_text")
                    )
                }
                is AiTutorUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.errorSoft)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = tutorState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.errorDeep
                            )
                            Chunky3DButton(
                                onClick = onRetry,
                                containerColor = ext.crimson,
                                shadowColor = ext.crimsonDeep,
                                modifier = Modifier.testTag("ai_tutor_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Retry", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Retry AI Tutor")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Chunky3DButton(
                onClick = onDismiss,
                containerColor = ext.marigold,
                shadowColor = ext.marigoldDeep,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("close_ai_tutor_button")
            ) {
                Text("Got it!", fontWeight = FontWeight.Bold)
            }
        }
    }
}
