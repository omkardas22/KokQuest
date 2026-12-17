package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ScriptMode(val label: String) {
    ROMAN("Roman"),
    BENGALI("বাংলা");

    companion object {
        fun fromRaw(raw: String?): ScriptMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ROMAN
    }
}

enum class BaseLanguage(val code: String, val displayName: String) {
    EN("EN", "English"),
    BN("BN", "বাংলা"),
    HI("HI", "हिन्दी");

    companion object {
        fun fromRaw(raw: String?): BaseLanguage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class ExerciseType(val raw: String) {
    MULTIPLE_CHOICE("multiple_choice"),
    SNAP_SUFFIX("snap_suffix"),
    TONE_QUIZ("tone_quiz"),
    DIALOGUE_ROLEPLAY("dialogue_roleplay"),
    LYRIC_FILL("lyric_fill");

    companion object {
        fun fromRaw(raw: String?): ExerciseType =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: MULTIPLE_CHOICE
    }
}

data class KokTranslations(
    val en: String,
    val bn: String,
    val hi: String
) {
    fun forLanguage(lang: BaseLanguage): String = when (lang) {
        BaseLanguage.EN -> en
        BaseLanguage.BN -> bn.ifBlank { en }
        BaseLanguage.HI -> hi.ifBlank { en }
    }
}

data class KokToken(
    val textRoman: String,
    val textBengali: String,
    val role: String, // root | suffix | verb | particle
    val gloss: String
) {
    fun textFor(script: ScriptMode): String = when (script) {
        ScriptMode.ROMAN -> textRoman
        ScriptMode.BENGALI -> textBengali.ifBlank { textRoman }
    }
}

data class Exercise(
    val id: String,
    val type: ExerciseType,
    val kokborokRoman: String,
    val kokborokBengali: String,
    val translations: KokTranslations,
    val tokens: List<KokToken> = emptyList(),
    val distractors: List<String> = emptyList(),
    val distractorsBengali: List<String> = emptyList(),
    val audioUrl: String = "",
    val toneNote: String = "",
    val culturalNote: String = "",
    val dialect: String = "Standard",
    val youtubeId: String = "",
    val timestampSec: Int = 0,
    val needsNativeReview: Boolean = false,
    // Optional fields for rich roleplay & tone cues
    val dialoguePromptRoman: String = "",
    val dialoguePromptBengali: String = "",
    val dialoguePromptTranslations: KokTranslations? = null,
    val highToneCue: Boolean = false,
    val lyricTargetRoman: String = "",
    val lyricTargetBengali: String = ""
) {
    fun kokborokFor(script: ScriptMode): String = when (script) {
        ScriptMode.ROMAN -> kokborokRoman
        ScriptMode.BENGALI -> kokborokBengali.ifBlank { kokborokRoman }
    }

    fun lyricBlankTarget(script: ScriptMode): String {
        val roman = lyricTargetRoman.ifBlank {
            tokens.firstOrNull()?.textRoman ?: kokborokRoman.split(" ").lastOrNull().orEmpty()
        }
        val bengali = lyricTargetBengali.ifBlank {
            tokens.firstOrNull()?.textBengali ?: kokborokBengali.split(" ").lastOrNull().orEmpty()
        }
        return if (script == ScriptMode.BENGALI && bengali.isNotBlank()) bengali else roman
    }
}

data class LessonUnit(
    val unitId: String,
    val unitTitle: String,
    val lessonId: String,
    val lessonSubtitle: String = "",
    val exercises: List<Exercise>,
    val customImported: Boolean = false
)

// --- FIRESTORE DATA MODELS ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val xp: Long = 0L,
    val hearts: Long = 5L,
    val streakDays: Long = 1L,
    val lastActiveDate: String = "",
    val scriptMode: String = ScriptMode.ROMAN.name,
    val baseLanguage: String = BaseLanguage.EN.name,
    val completedLessonIds: List<String> = emptyList(),
    val unlockedLessonIds: List<String> = listOf("u1_l1"),
    val wrongExerciseIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomUnitDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val unitId: String = "",
    val unitTitle: String = "",
    val lessonId: String = "",
    val exercises: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityContribution(
    @DocumentId val docId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val visibility: String = "PUBLIC",
    val kokborokRoman: String = "",
    val kokborokBengali: String = "",
    val translationEn: String = "",
    val translationBn: String = "",
    val translationHi: String = "",
    val dialect: String = "Standard",
    val toneNote: String = "",
    val culturalNote: String = "",
    val needsNativeReview: Boolean = false,
    val flagCount: Long = 0L,
    val flaggedReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

val KOKBOROK_DIALECTS = listOf(
    "Standard",
    "Debbarma",
    "Jamatia",
    "Reang/Bru",
    "Tripuri",
    "Noatia"
)
