package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object KokQuestJsonParser {

    /**
     * Parses either a JSON array of unit/lesson objects or a single unit/lesson JSON object
     * conforming to the KokQuest schema.
     */
    fun parseUnitsFromJson(rawJson: String, markCustom: Boolean = true): Result<List<LessonUnit>> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("JSON input is empty."))
        }
        return try {
            val array = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                JSONArray().put(JSONObject(trimmed))
            }
            if (array.length() == 0) {
                return Result.failure(IllegalArgumentException("JSON array contains no lesson units."))
            }
            val parsed = mutableListOf<LessonUnit>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val unitId = obj.optString("unit_id").trim()
                val unitTitle = obj.optString("unit_title").trim()
                val lessonId = obj.optString("lesson_id").trim()
                val lessonSubtitle = obj.optString("lesson_subtitle").trim()
                if (unitId.isEmpty() || unitTitle.isEmpty() || lessonId.isEmpty()) {
                    return Result.failure(
                        IllegalArgumentException("Entry #${i + 1} must include unit_id, unit_title, and lesson_id.")
                    )
                }
                val exArray = obj.optJSONArray("exercises")
                    ?: return Result.failure(
                        IllegalArgumentException("Lesson '$lessonId' is missing an 'exercises' array.")
                    )
                if (exArray.length() == 0) {
                    return Result.failure(
                        IllegalArgumentException("Lesson '$lessonId' must contain at least one exercise.")
                    )
                }
                val exercises = mutableListOf<Exercise>()
                for (j in 0 until exArray.length()) {
                    exercises.add(parseExerciseJson(exArray.getJSONObject(j), fallbackId = "${lessonId}_ex_${j + 1}"))
                }
                parsed.add(
                    LessonUnit(
                        unitId = unitId,
                        unitTitle = unitTitle,
                        lessonId = lessonId,
                        lessonSubtitle = lessonSubtitle,
                        exercises = exercises,
                        customImported = markCustom
                    )
                )
            }
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid KokQuest JSON: ${e.message ?: "parse error"}"))
        }
    }

    private fun parseExerciseJson(obj: JSONObject, fallbackId: String): Exercise {
        val id = obj.optString("id").trim().ifEmpty { fallbackId }
        val type = ExerciseType.fromRaw(obj.optString("type"))
        val roman = obj.optString("kokborok_roman").trim()
        val bengali = obj.optString("kokborok_bengali").trim()
        require(roman.isNotEmpty()) { "Exercise '$id' is missing kokborok_roman." }

        val trObj = obj.optJSONObject("translations")
        val translations = KokTranslations(
            en = trObj?.optString("en")?.trim().orEmpty().ifEmpty { roman },
            bn = trObj?.optString("bn")?.trim().orEmpty(),
            hi = trObj?.optString("hi")?.trim().orEmpty()
        )

        val tokens = mutableListOf<KokToken>()
        val tokensArr = obj.optJSONArray("tokens")
        if (tokensArr != null) {
            for (k in 0 until tokensArr.length()) {
                val tok = tokensArr.getJSONObject(k)
                tokens.add(
                    KokToken(
                        textRoman = tok.optString("text_roman").trim(),
                        textBengali = tok.optString("text_bengali").trim(),
                        role = tok.optString("role").trim().ifEmpty { "root" },
                        gloss = tok.optString("gloss").trim()
                    )
                )
            }
        }

        val distractors = mutableListOf<String>()
        val distArr = obj.optJSONArray("distractors")
        if (distArr != null) {
            for (k in 0 until distArr.length()) {
                val item = distArr.optString(k).trim()
                if (item.isNotEmpty()) distractors.add(item)
            }
        }

        val distractorsBn = mutableListOf<String>()
        val distBnArr = obj.optJSONArray("distractors_bengali")
        if (distBnArr != null) {
            for (k in 0 until distBnArr.length()) {
                val item = distBnArr.optString(k).trim()
                if (item.isNotEmpty()) distractorsBn.add(item)
            }
        }

        val dialogueTrObj = obj.optJSONObject("dialogue_prompt_translations")
        val dialogueTr = if (dialogueTrObj != null) {
            KokTranslations(
                en = dialogueTrObj.optString("en").trim(),
                bn = dialogueTrObj.optString("bn").trim(),
                hi = dialogueTrObj.optString("hi").trim()
            )
        } else null

        return Exercise(
            id = id,
            type = type,
            kokborokRoman = roman,
            kokborokBengali = bengali,
            translations = translations,
            tokens = tokens,
            distractors = distractors,
            distractorsBengali = distractorsBn,
            audioUrl = obj.optString("audio_url").trim(),
            toneNote = obj.optString("tone_note").trim(),
            culturalNote = obj.optString("cultural_note").trim(),
            dialect = obj.optString("dialect").trim().ifEmpty { "Standard" },
            youtubeId = obj.optString("youtube_id").trim(),
            timestampSec = obj.optInt("timestamp_sec", 0),
            needsNativeReview = obj.optBoolean("needs_native_review", false),
            dialoguePromptRoman = obj.optString("dialogue_prompt_roman").trim(),
            dialoguePromptBengali = obj.optString("dialogue_prompt_bengali").trim(),
            dialoguePromptTranslations = dialogueTr,
            highToneCue = obj.optBoolean("high_tone_cue", false),
            lyricTargetRoman = obj.optString("lyric_target_roman").trim(),
            lyricTargetBengali = obj.optString("lyric_target_bengali").trim()
        )
    }

    /**
     * Converts an Exercise to a Firestore-native Map (avoiding JSON strings in Firestore).
     */
    fun exerciseToFirestoreMap(ex: Exercise): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "id" to ex.id,
            "type" to ex.type.raw,
            "kokborok_roman" to ex.kokborokRoman,
            "kokborok_bengali" to ex.kokborokBengali,
            "translations" to mapOf(
                "en" to ex.translations.en,
                "bn" to ex.translations.bn,
                "hi" to ex.translations.hi
            ),
            "tokens" to ex.tokens.map { tok ->
                mapOf(
                    "text_roman" to tok.textRoman,
                    "text_bengali" to tok.textBengali,
                    "role" to tok.role,
                    "gloss" to tok.gloss
                )
            },
            "distractors" to ex.distractors,
            "distractors_bengali" to ex.distractorsBengali,
            "audio_url" to ex.audioUrl,
            "tone_note" to ex.toneNote,
            "cultural_note" to ex.culturalNote,
            "dialect" to ex.dialect,
            "youtube_id" to ex.youtubeId,
            "timestamp_sec" to ex.timestampSec,
            "needs_native_review" to ex.needsNativeReview,
            "high_tone_cue" to ex.highToneCue,
            "lyric_target_roman" to ex.lyricTargetRoman,
            "lyric_target_bengali" to ex.lyricTargetBengali
        )
        if (ex.dialoguePromptRoman.isNotBlank()) {
            map["dialogue_prompt_roman"] = ex.dialoguePromptRoman
            map["dialogue_prompt_bengali"] = ex.dialoguePromptBengali
            ex.dialoguePromptTranslations?.let { tr ->
                map["dialogue_prompt_translations"] = mapOf(
                    "en" to tr.en,
                    "bn" to tr.bn,
                    "hi" to tr.hi
                )
            }
        }
        return map
    }

    @Suppress("UNCHECKED_CAST")
    fun customUnitDocToLessonUnit(doc: CustomUnitDoc): LessonUnit? {
        if (doc.unitId.isBlank() || doc.lessonId.isBlank() || doc.exercises.isEmpty()) return null
        val exercises = doc.exercises.mapIndexedNotNull { idx, rawMap ->
            try {
                val roman = (rawMap["kokborok_roman"] as? String)?.trim().orEmpty()
                if (roman.isEmpty()) return@mapIndexedNotNull null
                val trMap = rawMap["translations"] as? Map<String, Any?> ?: emptyMap()
                val rawTokens = rawMap["tokens"] as? List<Map<String, Any?>> ?: emptyList()
                val tokens = rawTokens.map { t ->
                    KokToken(
                        textRoman = (t["text_roman"] as? String).orEmpty(),
                        textBengali = (t["text_bengali"] as? String).orEmpty(),
                        role = (t["role"] as? String).orEmpty().ifBlank { "root" },
                        gloss = (t["gloss"] as? String).orEmpty()
                    )
                }
                val distractors = (rawMap["distractors"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val distractorsBn = (rawMap["distractors_bengali"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                val dialogueMap = rawMap["dialogue_prompt_translations"] as? Map<String, Any?>
                Exercise(
                    id = (rawMap["id"] as? String).orEmpty().ifBlank { "${doc.lessonId}_ex_${idx + 1}" },
                    type = ExerciseType.fromRaw(rawMap["type"] as? String),
                    kokborokRoman = roman,
                    kokborokBengali = (rawMap["kokborok_bengali"] as? String).orEmpty(),
                    translations = KokTranslations(
                        en = (trMap["en"] as? String).orEmpty().ifBlank { roman },
                        bn = (trMap["bn"] as? String).orEmpty(),
                        hi = (trMap["hi"] as? String).orEmpty()
                    ),
                    tokens = tokens,
                    distractors = distractors,
                    distractorsBengali = distractorsBn,
                    audioUrl = (rawMap["audio_url"] as? String).orEmpty(),
                    toneNote = (rawMap["tone_note"] as? String).orEmpty(),
                    culturalNote = (rawMap["cultural_note"] as? String).orEmpty(),
                    dialect = (rawMap["dialect"] as? String).orEmpty().ifBlank { "Standard" },
                    youtubeId = (rawMap["youtube_id"] as? String).orEmpty(),
                    timestampSec = (rawMap["timestamp_sec"] as? Number)?.toInt() ?: 0,
                    needsNativeReview = (rawMap["needs_native_review"] as? Boolean) ?: false,
                    dialoguePromptRoman = (rawMap["dialogue_prompt_roman"] as? String).orEmpty(),
                    dialoguePromptBengali = (rawMap["dialogue_prompt_bengali"] as? String).orEmpty(),
                    dialoguePromptTranslations = dialogueMap?.let {
                        KokTranslations(
                            en = (it["en"] as? String).orEmpty(),
                            bn = (it["bn"] as? String).orEmpty(),
                            hi = (it["hi"] as? String).orEmpty()
                        )
                    },
                    highToneCue = (rawMap["high_tone_cue"] as? Boolean) ?: false,
                    lyricTargetRoman = (rawMap["lyric_target_roman"] as? String).orEmpty(),
                    lyricTargetBengali = (rawMap["lyric_target_bengali"] as? String).orEmpty()
                )
            } catch (_: Exception) {
                null
            }
        }
        if (exercises.isEmpty()) return null
        return LessonUnit(
            unitId = doc.unitId,
            unitTitle = doc.unitTitle,
            lessonId = doc.lessonId,
            lessonSubtitle = "Imported Custom Lesson",
            exercises = exercises,
            customImported = true
        )
    }

    /**
     * Pretty-prints a single LessonUnit into the exact KokQuest JSON schema for template preview or editing.
     */
    fun toPrettyJson(unit: LessonUnit): String {
        val root = JSONObject().apply {
            put("unit_id", unit.unitId)
            put("unit_title", unit.unitTitle)
            put("lesson_id", unit.lessonId)
            val arr = JSONArray()
            unit.exercises.forEach { ex ->
                arr.put(
                    JSONObject().apply {
                        put("id", ex.id)
                        put("type", ex.type.raw)
                        put("kokborok_roman", ex.kokborokRoman)
                        put("kokborok_bengali", ex.kokborokBengali)
                        put("translations", JSONObject().apply {
                            put("en", ex.translations.en)
                            put("bn", ex.translations.bn)
                            put("hi", ex.translations.hi)
                        })
                        val tokArr = JSONArray()
                        ex.tokens.forEach { t ->
                            tokArr.put(JSONObject().apply {
                                put("text_roman", t.textRoman)
                                put("text_bengali", t.textBengali)
                                put("role", t.role)
                                put("gloss", t.gloss)
                            })
                        }
                        put("tokens", tokArr)
                        put("distractors", JSONArray(ex.distractors))
                        put("audio_url", ex.audioUrl)
                        put("tone_note", ex.toneNote)
                        put("cultural_note", ex.culturalNote)
                        put("dialect", ex.dialect)
                        put("youtube_id", ex.youtubeId)
                        put("timestamp_sec", ex.timestampSec)
                        put("needs_native_review", ex.needsNativeReview)
                        if (ex.lyricTargetRoman.isNotBlank()) {
                            put("lyric_target_roman", ex.lyricTargetRoman)
                            put("lyric_target_bengali", ex.lyricTargetBengali)
                        }
                    }
                )
            }
            put("exercises", arr)
        }
        return JSONArray().put(root).toString(2)
    }
}
