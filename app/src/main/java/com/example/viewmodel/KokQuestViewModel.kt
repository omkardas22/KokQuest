package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BaseLanguage
import com.example.data.CommunityContribution
import com.example.data.Exercise
import com.example.data.ExerciseType
import com.example.data.KokQuestJsonParser
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.data.StarterDataset
import com.example.data.UserProfile
import com.example.firebase.KokQuestRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KokQuestUiState(
    val loading: Boolean = true,
    val errorMessage: String? = null,
    val statusBanner: String? = null,
    val profile: UserProfile = UserProfile(),
    val scriptMode: ScriptMode = ScriptMode.ROMAN,
    val baseLanguage: BaseLanguage = BaseLanguage.EN,
    val allLessons: List<LessonUnit> = StarterDataset.starterUnits,
    val contributions: List<CommunityContribution> = emptyList()
) {
    val groupedUnits: List<Pair<String, List<LessonUnit>>>
        get() = allLessons.groupBy { it.unitId }.map { (_, lessons) ->
            lessons.first().unitTitle to lessons
        }

    val allExercisesById: Map<String, Exercise>
        get() = allLessons.flatMap { it.exercises }.associateBy { it.id }

    val reviewExercises: List<Exercise>
        get() = profile.wrongExerciseIds.mapNotNull { allExercisesById[it] }

    val songLessons: List<LessonUnit>
        get() = allLessons.filter { lesson ->
            lesson.exercises.any { it.type == ExerciseType.LYRIC_FILL }
        }
}

class KokQuestViewModel(
    private val repository: KokQuestRepository,
    displayName: String?
) : ViewModel() {

    private val _optimisticScript = MutableStateFlow<ScriptMode?>(null)
    private val _optimisticLang = MutableStateFlow<BaseLanguage?>(null)
    private val _statusBanner = MutableStateFlow<String?>(null)
    private val _syncError = MutableStateFlow<String?>(null)

    private val profileFlow: StateFlow<UserProfile?> = repository.observeUserProfile()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            _syncError.value = root.message ?: "Failed to sync learner profile."
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val customUnitsFlow: StateFlow<List<LessonUnit>> = repository.observeCustomUnits()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            _syncError.value = root.message ?: "Failed to sync custom lessons."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val contributionsFlow: StateFlow<List<CommunityContribution>> = repository.observeContributions()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            _syncError.value = root.message ?: "Failed to load community phrases."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val uiState: StateFlow<KokQuestUiState> = combine(
        profileFlow,
        customUnitsFlow,
        contributionsFlow,
        combine(_optimisticScript, _optimisticLang, _statusBanner, _syncError) { s, l, b, e ->
            Quad(s, l, b, e)
        }
    ) { profile, customUnits, contributions, overrides ->
        val effectiveProfile = profile ?: UserProfile()
        val mergedLessons = mergeLessons(StarterDataset.starterUnits, customUnits)
        KokQuestUiState(
            loading = profile == null && overrides.error == null,
            errorMessage = overrides.error,
            statusBanner = overrides.banner,
            profile = effectiveProfile,
            scriptMode = overrides.script ?: ScriptMode.fromRaw(effectiveProfile.scriptMode),
            baseLanguage = overrides.lang ?: BaseLanguage.fromRaw(effectiveProfile.baseLanguage),
            allLessons = mergedLessons,
            contributions = contributions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = KokQuestUiState()
    )

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfileExists(displayName)
            result.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to initialize learner profile."
            }
        }
    }

    private fun mergeLessons(starter: List<LessonUnit>, custom: List<LessonUnit>): List<LessonUnit> {
        val byKey = LinkedHashMap<String, LessonUnit>()
        starter.forEach { byKey["${it.unitId}:${it.lessonId}"] = it }
        custom.forEach { byKey["${it.unitId}:${it.lessonId}"] = it }
        return byKey.values.toList()
    }

    fun clearBanner() {
        _statusBanner.value = null
        _syncError.value = null
    }

    fun setScriptMode(mode: ScriptMode) {
        _optimisticScript.value = mode
        viewModelScope.launch {
            repository.updateUserProgress(mapOf("scriptMode" to mode.name))
                .onFailure { _syncError.value = it.localizedMessage }
        }
    }

    fun setBaseLanguage(lang: BaseLanguage) {
        _optimisticLang.value = lang
        viewModelScope.launch {
            repository.updateUserProgress(mapOf("baseLanguage" to lang.name))
                .onFailure { _syncError.value = it.localizedMessage }
        }
    }

    fun recordMistake(exerciseId: String) {
        val current = uiState.value.profile
        val newHearts = (current.hearts - 1L).coerceAtLeast(0L)
        val newWrong = (current.wrongExerciseIds + exerciseId).distinct().take(200)
        viewModelScope.launch {
            repository.updateUserProgress(
                mapOf(
                    "hearts" to newHearts,
                    "wrongExerciseIds" to newWrong
                )
            )
        }
    }

    fun refillHeartsForPractice() {
        viewModelScope.launch {
            repository.updateUserProgress(mapOf("hearts" to 5L))
                .onSuccess { _statusBanner.value = "Hearts refilled to 5! Keep learning." }
                .onFailure { _syncError.value = it.localizedMessage }
        }
    }

    fun completeLesson(lessonId: String, earnedXp: Int, isReviewSession: Boolean = false, masteredIds: List<String> = emptyList()) {
        val state = uiState.value
        val current = state.profile
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val nextStreak = if (current.lastActiveDate != today) current.streakDays + 1L else current.streakDays.coerceAtLeast(1L)

        val updates = mutableMapOf<String, Any>(
            "xp" to (current.xp + earnedXp.toLong()).coerceAtMost(10_000_000L),
            "streakDays" to nextStreak,
            "lastActiveDate" to today
        )

        if (isReviewSession) {
            val remainingWrong = current.wrongExerciseIds.filterNot { it in masteredIds }
            updates["wrongExerciseIds"] = remainingWrong
            if (current.hearts < 5L) {
                updates["hearts"] = (current.hearts + 1L).coerceAtMost(5L)
            }
        } else {
            val completed = (current.completedLessonIds + lessonId).distinct().take(200)
            val allLessonIds = state.allLessons.map { it.lessonId }
            val currentIdx = allLessonIds.indexOf(lessonId)
            val unlocked = current.unlockedLessonIds.toMutableList()
            if (lessonId !in unlocked) unlocked.add(lessonId)
            if (currentIdx >= 0 && currentIdx + 1 < allLessonIds.size) {
                val nextId = allLessonIds[currentIdx + 1]
                if (nextId !in unlocked) unlocked.add(nextId)
            }
            updates["completedLessonIds"] = completed
            updates["unlockedLessonIds"] = unlocked.distinct().take(200)
        }

        viewModelScope.launch {
            repository.updateUserProgress(updates)
                .onFailure { _syncError.value = it.localizedMessage }
        }
    }

    fun awardSongBonusXp(xpDelta: Int, missedExerciseId: String? = null) {
        val current = uiState.value.profile
        val updates = mutableMapOf<String, Any>()
        if (xpDelta > 0) {
            updates["xp"] = (current.xp + xpDelta.toLong()).coerceAtMost(10_000_000L)
        }
        if (missedExerciseId != null) {
            updates["wrongExerciseIds"] = (current.wrongExerciseIds + missedExerciseId).distinct().take(200)
        }
        if (updates.isEmpty()) return
        viewModelScope.launch {
            repository.updateUserProgress(updates)
        }
    }

    fun saveCustomizedSongTrack(updatedSongLesson: LessonUnit, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.saveCustomUnits(listOf(updatedSongLesson))
            _isSaving.value = false
            res.onSuccess {
                _statusBanner.value = "Song track saved to your cloud library!"
                onDone(Result.success(Unit))
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Could not save song track."
                onDone(Result.failure(err))
            }
        }
    }

    fun bulkImportJson(rawJson: String, onDone: (Result<Int>) -> Unit) {
        val parsed = KokQuestJsonParser.parseUnitsFromJson(rawJson, markCustom = true)
        parsed.onFailure { err ->
            onDone(Result.failure(err))
            return
        }
        val units = parsed.getOrThrow()
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveCustomUnits(units)
            _isSaving.value = false
            result.onSuccess { count ->
                val currentUnlocked = uiState.value.profile.unlockedLessonIds.toMutableList()
                units.forEach { u -> if (u.lessonId !in currentUnlocked) currentUnlocked.add(u.lessonId) }
                repository.updateUserProgress(mapOf("unlockedLessonIds" to currentUnlocked.take(200)))
                _statusBanner.value = "Imported $count lesson unit(s) into KokQuest!"
                onDone(Result.success(count))
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to save imported JSON."
                onDone(Result.failure(err))
            }
        }
    }

    fun submitContribution(
        kokborokRoman: String,
        kokborokBengali: String,
        translationEn: String,
        translationBn: String,
        translationHi: String,
        dialect: String,
        toneNote: String,
        culturalNote: String,
        needsNativeReview: Boolean,
        onDone: (Result<Unit>) -> Unit
    ) {
        val authorName = uiState.value.profile.displayName
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.addContribution(
                authorName = authorName,
                kokborokRoman = kokborokRoman,
                kokborokBengali = kokborokBengali,
                translationEn = translationEn,
                translationBn = translationBn,
                translationHi = translationHi,
                dialect = dialect,
                toneNote = toneNote,
                culturalNote = culturalNote,
                needsNativeReview = needsNativeReview
            )
            _isSaving.value = false
            res.onSuccess {
                _statusBanner.value = "Hambai! Your Kokborok phrase was shared with the community."
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to submit phrase."
            }
            onDone(res)
        }
    }

    fun flagContribution(contribution: CommunityContribution, reason: String, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.flagContributionForReview(
                contributionId = contribution.docId,
                currentFlagCount = contribution.flagCount,
                reason = reason
            )
            _isSaving.value = false
            res.onSuccess {
                _statusBanner.value = "Spelling/tone note flagged for native review."
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Could not flag phrase."
            }
            onDone(res)
        }
    }

    private data class Quad(
        val script: ScriptMode?,
        val lang: BaseLanguage?,
        val banner: String?,
        val error: String?
    )
}
