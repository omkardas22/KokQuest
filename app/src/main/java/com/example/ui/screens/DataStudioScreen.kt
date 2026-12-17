package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BaseLanguage
import com.example.data.CommunityContribution
import com.example.data.KOKBOROK_DIALECTS
import com.example.data.ScriptMode
import com.example.data.StarterDataset
import com.example.ui.components.Chunky3DButton
import com.example.ui.components.Chunky3DCard
import com.example.ui.components.RisaPatternStrip
import com.example.ui.theme.LocalKokQuestColors
import com.example.ui.theme.NotoBengaliFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataStudioScreen(
    contributions: List<CommunityContribution>,
    isSaving: Boolean,
    scriptMode: ScriptMode,
    baseLanguage: BaseLanguage,
    onBulkImportJson: (String, (Result<Int>) -> Unit) -> Unit,
    onSubmitContribution: (
        roman: String,
        bengali: String,
        en: String,
        bn: String,
        hi: String,
        dialect: String,
        toneNote: String,
        culturalNote: String,
        needsReview: Boolean,
        onDone: (Result<Unit>) -> Unit
    ) -> Unit,
    onFlagContribution: (CommunityContribution, String, (Result<Unit>) -> Unit) -> Unit
) {
    val ext = LocalKokQuestColors.current
    var showBulkImportModal by remember { mutableStateOf(false) }
    var flaggingTarget by remember { mutableStateOf<CommunityContribution?>(null) }

    // Contribute Phrase Form State
    var romanInput by remember { mutableStateOf("") }
    var bengaliInput by remember { mutableStateOf("") }
    var enInput by remember { mutableStateOf("") }
    var bnInput by remember { mutableStateOf("") }
    var hiInput by remember { mutableStateOf("") }
    var selectedDialect by remember { mutableStateOf("Standard") }
    var toneNoteInput by remember { mutableStateOf("") }
    var culturalNoteInput by remember { mutableStateOf("") }
    var needsReviewFlag by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    if (showBulkImportModal) {
        BulkImportJsonModal(
            isSaving = isSaving,
            onDismiss = { showBulkImportModal = false },
            onImport = { rawJson, onResult ->
                onBulkImportJson(rawJson, onResult)
            }
        )
    }

    if (flaggingTarget != null) {
        FlagSpellingToneDialog(
            contribution = flaggingTarget!!,
            onDismiss = { flaggingTarget = null },
            onConfirm = { reason ->
                val target = flaggingTarget!!
                onFlagContribution(target, reason) { res ->
                    if (res.isSuccess) flaggingTarget = null
                }
            }
        )
    }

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
            // Section 1: Bulk Import JSON Card
            item {
                Chunky3DCard(
                    borderColor = ext.crimson,
                    lipColor = ext.crimsonDeep.copy(alpha = 0.25f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, tint = ext.crimson, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bulk Import Lesson JSON",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Paste or upload a KokQuest .json array to dynamically add new units, vocabulary, and songs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Chunky3DButton(
                            onClick = { showBulkImportModal = true },
                            containerColor = ext.crimson,
                            shadowColor = ext.crimsonDeep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_bulk_import_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BULK IMPORT JSON", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    RisaPatternStrip(height = 8.dp)
                }
            }

            // Section 2: Contribute Phrase Form
            item {
                Chunky3DCard(
                    borderColor = ext.marigold,
                    lipColor = ext.marigoldDeep.copy(alpha = 0.22f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = ext.marigoldDeep)
                        Text("Contribute a Kokborok Phrase", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Native speakers & learners can submit authentic phrases, dialect tags, and tone notes directly to Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = romanInput,
                        onValueChange = { romanInput = it; formError = null },
                        label = { Text("Kokborok (Roman) *") },
                        placeholder = { Text("e.g., Khulumkha / Ang kaham") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contrib_roman_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bengaliInput,
                        onValueChange = { bengaliInput = it },
                        label = { Text("Kokborok (বাংলা Script)") },
                        placeholder = { Text("e.g., খুলুমখা") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contrib_bengali_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = enInput,
                        onValueChange = { enInput = it; formError = null },
                        label = { Text("English Translation *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contrib_en_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bnInput,
                            onValueChange = { bnInput = it },
                            label = { Text("Bengali (BN)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hiInput,
                            onValueChange = { hiInput = it },
                            label = { Text("Hindi (HI)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Dialect Tag", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KOKBOROK_DIALECTS.forEach { dialect ->
                            val selected = dialect == selectedDialect
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) ext.marigold else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, if (selected) ext.marigoldDeep else ext.cardBorder, RoundedCornerShape(10.dp))
                                    .clickable { selectedDialect = dialect }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = dialect,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color(0xFF1F1A17) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = toneNoteInput,
                        onValueChange = { toneNoteInput = it },
                        label = { Text("Tone / Pronunciation Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = culturalNoteInput,
                        onValueChange = { culturalNoteInput = it },
                        label = { Text("Cultural Context Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Flag for native spelling/tone review",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = needsReviewFlag,
                            onCheckedChange = { needsReviewFlag = it }
                        )
                    }

                    if (formError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Chunky3DButton(
                        onClick = {
                            if (romanInput.isBlank() || enInput.isBlank()) {
                                formError = "Please enter at least the Roman Kokborok phrase and English translation."
                                return@Chunky3DButton
                            }
                            onSubmitContribution(
                                romanInput,
                                bengaliInput,
                                enInput,
                                bnInput,
                                hiInput,
                                selectedDialect,
                                toneNoteInput,
                                culturalNoteInput,
                                needsReviewFlag
                            ) { res ->
                                if (res.isSuccess) {
                                    romanInput = ""
                                    bengaliInput = ""
                                    enInput = ""
                                    bnInput = ""
                                    hiInput = ""
                                    toneNoteInput = ""
                                    culturalNoteInput = ""
                                    needsReviewFlag = false
                                    formError = null
                                } else {
                                    formError = res.exceptionOrNull()?.localizedMessage
                                }
                            }
                        },
                        enabled = !isSaving,
                        containerColor = ext.emerald,
                        shadowColor = ext.emeraldDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_contribution_button")
                    ) {
                        Text(if (isSaving) "SAVING..." else "PUBLISH PHRASE", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            // Section 3: Community Contributions Feed
            item {
                Text(
                    text = "Community Phrases & Tone Reviews (${contributions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (contributions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No community submissions yet. Be the first native speaker or learner to add a Kokborok phrase above!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(contributions, key = { _, c -> c.docId.ifBlank { c.kokborokRoman } }) { idx, item ->
                    val primaryText = if (scriptMode == ScriptMode.BENGALI && item.kokborokBengali.isNotBlank()) {
                        item.kokborokBengali
                    } else item.kokborokRoman
                    val meaning = when (baseLanguage) {
                        BaseLanguage.EN -> item.translationEn
                        BaseLanguage.BN -> item.translationBn.ifBlank { item.translationEn }
                        BaseLanguage.HI -> item.translationHi.ifBlank { item.translationEn }
                    }

                    Chunky3DCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = primaryText,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = if (scriptMode == ScriptMode.BENGALI) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                                ),
                                color = ext.crimson,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ext.marigoldSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = item.dialect,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.marigoldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (item.kokborokBengali.isNotBlank() && scriptMode == ScriptMode.ROMAN) {
                            Text(
                                text = item.kokborokBengali,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoBengaliFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = meaning, style = MaterialTheme.typography.bodyMedium)
                        if (item.toneNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tone: ${item.toneNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.flaggedReason.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Review Flag (${item.flagCount}): ${item.flaggedReason}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.errorDeep
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = if (item.needsNativeReview) ext.marigold else ext.emerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${item.authorName} • ${if (item.needsNativeReview) "Needs Review" else "Community"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = { flaggingTarget = item },
                                modifier = Modifier.testTag("flag_contribution_$idx")
                            ) {
                                Icon(Icons.Rounded.Flag, contentDescription = "Flag tone or spelling", modifier = Modifier.size(16.dp), tint = ext.crimson)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Flag Tone", color = ext.crimson, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun BulkImportJsonModal(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onImport: (String, (Result<Int>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var jsonText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Storage Access Framework picker for .json files
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    jsonText = content
                    errorMsg = null
                }
            } catch (e: Exception) {
                errorMsg = "Could not read file: ${e.localizedMessage}"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bulk Import KokQuest JSON") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste a JSON array matching the KokQuest schema or pick a .json file from your device.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { filePicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.testTag("pick_json_file_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pick .json")
                    }
                    TextButton(
                        onClick = {
                            jsonText = StarterDataset.sampleImportTemplateJson
                            errorMsg = null
                        },
                        modifier = Modifier.testTag("load_json_template_button")
                    ) {
                        Text("Load Template")
                    }
                }
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it; errorMsg = null },
                    label = { Text("KokQuest JSON Array") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 280.dp)
                        .testTag("bulk_import_json_input")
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
                enabled = !isSaving && jsonText.isNotBlank(),
                onClick = {
                    onImport(jsonText) { res ->
                        res.onSuccess { onDismiss() }
                            .onFailure { err -> errorMsg = err.message ?: "Import failed." }
                    }
                },
                modifier = Modifier.testTag("confirm_bulk_import_button")
            ) {
                Text(if (isSaving) "Importing..." else "Import Units", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun FlagSpellingToneDialog(
    contribution: CommunityContribution,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Flag Spelling / Tone Correction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Phrase: ${contribution.kokborokRoman} (${contribution.dialect})",
                    style = MaterialTheme.typography.titleSmall
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; err = null },
                    label = { Text("Suggested correction or tone note") },
                    placeholder = { Text("e.g., High tone needs -h in Debbarma dialect") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flag_reason_input")
                )
                if (err != null) {
                    Text(err!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (reason.trim().length < 3) {
                        err = "Please enter at least 3 characters."
                    } else {
                        onConfirm(reason.trim())
                    }
                },
                modifier = Modifier.testTag("confirm_flag_button")
            ) {
                Text("Submit Flag", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
