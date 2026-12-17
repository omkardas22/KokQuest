package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BaseLanguage
import com.example.data.ScriptMode
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily

@Composable
fun StickyTopStatusBar(
    streakDays: Long,
    xp: Long,
    hearts: Long,
    scriptMode: ScriptMode,
    baseLanguage: BaseLanguage,
    onToggleScript: (ScriptMode) -> Unit,
    onSelectLanguage: (BaseLanguage) -> Unit,
    onHeartsClicked: () -> Unit,
    onSignOutConfirmed: () -> Unit
) {
    val ext = LocalKokQuestColors.current
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out of KokQuest?") },
            text = { Text("Your XP, hearts, streaks, and imported lessons stay safely synced in the cloud.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutConfirmed()
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Sign Out", color = ext.crimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Row 1: Streak, XP, Hearts, Sign out
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "$streakDays",
                        tint = ext.marigold,
                        bg = ext.marigoldSoft,
                        contentDescription = "Daily streak $streakDays days"
                    )
                    StatPill(
                        icon = Icons.Rounded.Bolt,
                        value = "$xp XP",
                        tint = ext.marigoldDeep,
                        bg = ext.marigoldSoft,
                        contentDescription = "Total XP $xp"
                    )
                    StatPill(
                        icon = Icons.Rounded.Favorite,
                        value = "$hearts/5",
                        tint = ext.crimson,
                        bg = ext.crimsonSoft,
                        contentDescription = "Hearts remaining $hearts of 5",
                        modifier = Modifier
                            .testTag("hearts_pill")
                            .clickable { onHeartsClicked() }
                    )
                }

                IconButton(
                    onClick = { showSignOutDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Row 2: Instant Script Toggle (Roman | বাংলা) & Base Language Selector (EN | BN | HI)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Script Toggle Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScriptMode.entries.forEach { mode ->
                        val selected = mode == scriptMode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) ext.crimson else Color.Transparent)
                                .clickable { onToggleScript(mode) }
                                .heightIn(min = 34.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("script_toggle_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = if (mode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.labelMedium.fontFamily
                                ),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Base Language Selector (EN | BN | HI)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BaseLanguage.entries.forEach { lang ->
                        val selected = lang == baseLanguage
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) ext.marigold else Color.Transparent)
                                .clickable { onSelectLanguage(lang) }
                                .heightIn(min = 34.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("lang_toggle_${lang.code.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.code,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color(0xFF1F1A17) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            RisaPatternStrip(height = 5.dp)
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    bg: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
