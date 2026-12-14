package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupManager
import com.example.data.local.BodyProgressEntity
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.KinetiqDatabase
import com.example.data.local.MealLogEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.MealType
import com.example.data.model.MuscleGroup
import com.example.data.model.MuscleRecoveryStatus
import com.example.data.model.ProGymAnalytics
import com.example.data.model.ProgressiveOverloadHint
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.data.repository.MacroEstimate
import com.example.data.repository.RoutineExerciseInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class RestTimerState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val label: String = ""
)

data class WorkoutCompletionSummary(
    val routineName: String,
    val durationSeconds: Long,
    val setsCompleted: Int,
    val totalVolumeKg: Double,
    val newPrCount: Int,
    val streakDays: Int = 1,
    val brokenPrExercises: List<String> = emptyList()
)

data class ExerciseRecord(
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val estimated1RmKg: Double,
    val bestDateIso: String,
    val totalCompletedSets: Int,
    val historyPoints: List<Pair<String, Double>>
)

class FitnessViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KinetiqDatabase.getInstance(application)
    private val repository = FitnessRepository(db)
    private val backupManager = BackupManager(application, db)

    private val startupPrefs = application.getSharedPreferences("kinetiq_startup_prefs", Context.MODE_PRIVATE)
    val cachedStartupThemeMode: ThemeMode = startupPrefs.getString("startup_theme_mode", null)
        ?.let { ThemeMode.fromStored(it) }
        ?: ThemeMode.SYSTEM
    val hasCachedStartupTheme: Boolean = startupPrefs.contains("startup_theme_mode")

    val profile: StateFlow<UserProfileEntity> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val isProfileLoaded: StateFlow<Boolean> = repository.rawProfileFlow
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val showOnboarding: StateFlow<Boolean> = repository.rawProfileFlow
        .map { it != null && !it.hasCompletedOnboarding }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val exercises: StateFlow<List<ExerciseEntity>> = repository.exercisesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plans: StateFlow<List<TrainingPlanEntity>> = repository.plansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<WorkoutRoutineEntity>> = repository.routinesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routineExercises: StateFlow<List<RoutineExerciseEntity>> = repository.routineExercisesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<WeeklyScheduleEntity>> = repository.schedulesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSession: StateFlow<WorkoutSessionEntity?> = repository.activeSessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val completedSessions: StateFlow<List<WorkoutSessionEntity>> = repository.completedSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessionExercises: StateFlow<List<SessionExerciseEntity>> = repository.allSessionExercisesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkoutSets: StateFlow<List<WorkoutSetEntity>> = repository.allWorkoutSetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val foods: StateFlow<List<FoodItemEntity>> = repository.foodsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mealLogs: StateFlow<List<MealLogEntity>> = repository.mealLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedMeals: StateFlow<List<SavedMealEntity>> = repository.savedMealsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dietPlanDays: StateFlow<List<DietPlanDayEntity>> = repository.dietPlanDaysFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogs: StateFlow<List<WaterLogEntity>> = repository.waterLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bodyProgress: StateFlow<List<BodyProgressEntity>> = repository.bodyProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _todayIso = MutableStateFlow(FitnessRepository.todayIso())
    val todayIso: StateFlow<String> = _todayIso.asStateFlow()

    private val _selectedNutritionDate = MutableStateFlow(_todayIso.value)
    val selectedNutritionDate: StateFlow<String> = _selectedNutritionDate.asStateFlow()

    private val _showLiveWorkout = MutableStateFlow(false)
    val showLiveWorkout: StateFlow<Boolean> = _showLiveWorkout.asStateFlow()

    private val _activeElapsedSeconds = MutableStateFlow(0L)
    val activeElapsedSeconds: StateFlow<Long> = _activeElapsedSeconds.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _completionSummary = MutableStateFlow<WorkoutCompletionSummary?>(null)
    val completionSummary: StateFlow<WorkoutCompletionSummary?> = _completionSummary.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _recoveryClockMillis = MutableStateFlow(System.currentTimeMillis())

    val personalRecords: StateFlow<List<ExerciseRecord>> = combine(
        completedSessions,
        allSessionExercises,
        allWorkoutSets
    ) { sessions, sessionExercises, sets ->
        val sessionMap = sessions.associateBy { it.id }
        val setsBySe = sets
            .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP && it.actualReps > 0 }
            .groupBy { it.sessionExerciseId }

        val grouped = sessionExercises
            .filter { sessionMap.containsKey(it.sessionId) && !it.isSkipped }
            .groupBy { it.exerciseId }

        grouped.mapNotNull { (exerciseId, seList) ->
            var bestWeight = 0.0
            var bestReps = 0
            var best1Rm = 0.0
            var bestDate = ""
            var totalSets = 0
            val pointsByDate = linkedMapOf<String, Double>()

            val sortedSeList = seList.sortedBy { sessionMap[it.sessionId]?.startTimeMillis ?: 0L }
            sortedSeList.forEach { se ->
                val dateIso = sessionMap[se.sessionId]?.dateIso ?: return@forEach
                val completed = setsBySe[se.id].orEmpty()
                totalSets += completed.size
                completed.forEach { s ->
                    val wt = s.weightKg?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    val epley = estimateOneRepMax(wt, s.actualReps)
                    if (epley > best1Rm || (epley == best1Rm && s.actualReps > bestReps)) {
                        best1Rm = epley
                        bestWeight = wt
                        bestReps = s.actualReps
                        bestDate = dateIso
                    }
                    val currentDayBest = pointsByDate[dateIso] ?: 0.0
                    if (epley > currentDayBest) {
                        pointsByDate[dateIso] = epley
                    }
                }
            }
            if (totalSets == 0) return@mapNotNull null
            val sample = sortedSeList.last()
            ExerciseRecord(
                exerciseId = exerciseId,
                exerciseName = sample.exerciseName,
                muscleGroup = sample.muscleGroup,
                bestWeightKg = bestWeight,
                bestReps = bestReps,
                estimated1RmKg = best1Rm,
                bestDateIso = bestDate,
                totalCompletedSets = totalSets,
                historyPoints = pointsByDate.entries.map { it.key to it.value }
            )
        }.sortedByDescending { it.estimated1RmKg }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentStreakDays: StateFlow<Int> = combine(completedSessions, _todayIso) { sessions, today ->
        calculateStreakDays(
            completedDatesIso = sessions.map { it.dateIso }.toSet(),
            todayIso = today
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val muscleVolumeThisWeek: StateFlow<Map<MuscleGroup, Int>> = combine(
        completedSessions,
        allSessionExercises,
        allWorkoutSets,
        _todayIso
    ) { sessions, sessionExercises, sets, _ ->
        val weekStartIso = FitnessRepository.dateIsoOffset(-6)
        val recentSessionIds = sessions
            .asSequence()
            .filter { it.dateIso >= weekStartIso }
            .map { it.id }
            .toHashSet()
        if (recentSessionIds.isEmpty()) return@combine emptyMap()

        val workingSetsCountBySe = HashMap<Long, Int>()
        sets.forEach { s ->
            if (s.isCompleted && s.setTypeEnum() != SetType.WARMUP) {
                workingSetsCountBySe[s.sessionExerciseId] =
                    (workingSetsCountBySe[s.sessionExerciseId] ?: 0) + 1
            }
        }

        val counts = HashMap<MuscleGroup, Int>()
        sessionExercises.forEach { se ->
            if (!se.isSkipped && recentSessionIds.contains(se.sessionId)) {
                val count = workingSetsCountBySe[se.id] ?: 0
                if (count > 0) {
                    val mg = se.muscleEnum()
                    counts[mg] = (counts[mg] ?: 0) + count
                }
            }
        }
        counts
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val previousPerformanceMap: StateFlow<Map<Long, String>> = combine(
        completedSessions,
        allSessionExercises,
        allWorkoutSets,
        profile
    ) { sessions, sessionExercises, sets, userProfile ->
        if (sessions.isEmpty() || sessionExercises.isEmpty()) return@combine emptyMap()
        val sessionTimes = sessions.associate { it.id to it.startTimeMillis }
        val completedSetsBySe = sets
            .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP && it.actualReps > 0 }
            .groupBy { it.sessionExerciseId }
        val unit = userProfile.unitEnum()

        val result = HashMap<Long, String>()
        sessionExercises
            .asSequence()
            .filter { !it.isSkipped && sessionTimes.containsKey(it.sessionId) }
            .sortedBy { sessionTimes[it.sessionId] ?: 0L }
            .forEach { se ->
                val bestSet = completedSetsBySe[se.id]
                    ?.maxByOrNull { (it.weightKg ?: 0.0) * 1000 + it.actualReps }
                    ?: return@forEach
                val rpeSuffix = bestSet.rpe?.let { " @${ProGymAnalytics.formatRpe(it)}" } ?: ""
                val formatted = if (bestSet.weightKg != null && bestSet.weightKg > 0.0) {
                    val w = com.example.data.model.UnitConverter.formatWeight(bestSet.weightKg, unit)
                    "$w × ${bestSet.actualReps}$rpeSuffix"
                } else {
                    "${bestSet.actualReps} reps$rpeSuffix"
                }
                result[se.exerciseId] = formatted
            }
        result
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val overloadSuggestions: StateFlow<Map<Long, ProgressiveOverloadHint>> = combine(
        completedSessions,
        allSessionExercises,
        allWorkoutSets,
        profile
    ) { sessions, sessionExercises, sets, userProfile ->
        if (sessions.isEmpty() || sessionExercises.isEmpty()) return@combine emptyMap()
        val sessionTimes = sessions.associate { it.id to it.startTimeMillis }
        val setsBySe = sets.groupBy { it.sessionExerciseId }
        val unit = userProfile.unitEnum()

        val result = HashMap<Long, ProgressiveOverloadHint>()
        sessionExercises
            .asSequence()
            .filter { !it.isSkipped && sessionTimes.containsKey(it.sessionId) }
            .sortedBy { sessionTimes[it.sessionId] ?: 0L }
            .forEach { se ->
                val hint = ProGymAnalytics.computeOverloadHint(
                    recentWorkingSets = setsBySe[se.id].orEmpty(),
                    isBodyweight = se.isBodyweight,
                    unitSystem = unit
                )
                if (hint != null) {
                    result[se.exerciseId] = hint
                }
            }
        result
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val muscleRecoveryMap: StateFlow<Map<MuscleGroup, MuscleRecoveryStatus>> = combine(
        completedSessions,
        allSessionExercises,
        allWorkoutSets,
        _todayIso,
        _recoveryClockMillis
    ) { sessions, sessionExercises, sets, _, nowMillis ->
        ProGymAnalytics.computeMuscleRecoveryMap(
            completedSessions = sessions,
            sessionExercises = sessionExercises,
            allSets = sets,
            nowMillis = nowMillis,
            weekStartIso = FitnessRepository.dateIsoOffset(-6)
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val sessionAverageRpeMap: StateFlow<Map<Long, Double>> = combine(
        allSessionExercises,
        allWorkoutSets
    ) { sessionExercises, sets ->
        val seToSession = sessionExercises
            .filter { !it.isSkipped }
            .associate { it.id to it.sessionId }
        val rpesBySession = HashMap<Long, MutableList<Double>>()
        sets.forEach { s ->
            val rpe = s.rpe
            if (s.isCompleted && s.setTypeEnum() != SetType.WARMUP && rpe != null) {
                val sid = seToSession[s.sessionExerciseId] ?: return@forEach
                rpesBySession.getOrPut(sid) { mutableListOf() }.add(rpe)
            }
        }
        rpesBySession.mapValues { (_, list) -> list.average() }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private var lastSyncedSessionId: Long? = null
    private var lastSyncedStatus: SessionStatus? = null
    private var sessionAnchorBaseSeconds: Long = 0L
    private var sessionAnchorRealtimeMs: Long = 0L
    private var restEndRealtimeMs: Long = 0L
    private var activeToneGenerator: ToneGenerator? = null
    private var toneReleaseJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }

        // Keep startup theme preference synced so cold-start pre-load frame matches saved theme
        viewModelScope.launch {
            repository.rawProfileFlow.collect { loadedProfile ->
                if (loadedProfile != null) {
                    startupPrefs.edit {
                        putString("startup_theme_mode", loadedProfile.themeEnum().name)
                    }
                }
            }
        }

        // Sync elapsed seconds whenever an active session is restored or pause state changes
        viewModelScope.launch {
            activeSession.collect { session ->
                if (session == null) {
                    lastSyncedSessionId = null
                    lastSyncedStatus = null
                    sessionAnchorBaseSeconds = 0L
                    sessionAnchorRealtimeMs = 0L
                    _activeElapsedSeconds.value = 0L
                } else {
                    val status = session.statusEnum()
                    if (session.id != lastSyncedSessionId) {
                        lastSyncedSessionId = session.id
                        lastSyncedStatus = status
                        val baseSeconds = if (session.durationSeconds > 0L || status == SessionStatus.PAUSED) {
                            session.durationSeconds
                        } else {
                            ((System.currentTimeMillis() - session.startTimeMillis) / 1000L).coerceAtLeast(0L)
                        }
                        sessionAnchorBaseSeconds = baseSeconds
                        sessionAnchorRealtimeMs = SystemClock.elapsedRealtime()
                        _activeElapsedSeconds.value = baseSeconds
                    } else if (status != lastSyncedStatus) {
                        if (status == SessionStatus.ACTIVE) {
                            sessionAnchorBaseSeconds = _activeElapsedSeconds.value
                            sessionAnchorRealtimeMs = SystemClock.elapsedRealtime()
                        }
                        lastSyncedStatus = status
                    }
                }
            }
        }

        // Elapsed-realtime anchored workout & rest timer ticker (accurate across Doze/screen-off)
        viewModelScope.launch {
            var lastPersistedAtSec = -1L
            var recoveryTicks = 0
            while (true) {
                delay(1000L)
                syncTimersFromClock(persistIfDue = { session, elapsed ->
                    if (lastPersistedAtSec < 0L || elapsed - lastPersistedAtSec >= 10L) {
                        lastPersistedAtSec = elapsed
                        viewModelScope.launch {
                            repository.persistActiveSessionDuration(session, elapsed)
                        }
                    }
                })
                recoveryTicks++
                if (recoveryTicks >= 900) {
                    recoveryTicks = 0
                    _recoveryClockMillis.value = System.currentTimeMillis()
                }
            }
        }
    }

    private fun syncTimersFromClock(
        persistIfDue: ((WorkoutSessionEntity, Long) -> Unit)? = null
    ) {
        val nowRealtime = SystemClock.elapsedRealtime()
        val session = activeSession.value
        if (session != null && session.statusEnum() == SessionStatus.ACTIVE && sessionAnchorRealtimeMs > 0L) {
            val elapsed = (sessionAnchorBaseSeconds + ((nowRealtime - sessionAnchorRealtimeMs) / 1000L))
                .coerceAtLeast(sessionAnchorBaseSeconds)
            _activeElapsedSeconds.value = elapsed
            persistIfDue?.invoke(session, elapsed)
        }

        val timer = _restTimer.value
        if (timer.isActive && !timer.isPaused && restEndRealtimeMs > 0L) {
            val remainingMs = restEndRealtimeMs - nowRealtime
            if (remainingMs > 0L) {
                val remSec = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(1)
                if (remSec != timer.remainingSeconds) {
                    _restTimer.update { it.copy(remainingSeconds = remSec) }
                }
            } else {
                restEndRealtimeMs = 0L
                _restTimer.update { it.copy(isActive = false, remainingSeconds = 0) }
                triggerRestCompleteFeedback()
            }
        }
    }

    fun refreshCurrentDateIfNeeded() {
        val currentToday = FitnessRepository.todayIso()
        val previousToday = _todayIso.value
        if (currentToday != previousToday) {
            _todayIso.value = currentToday
            if (_selectedNutritionDate.value == previousToday) {
                _selectedNutritionDate.value = currentToday
            }
        }
        _recoveryClockMillis.value = System.currentTimeMillis()
        syncTimersFromClock()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun dismissCompletionSummary() {
        _completionSummary.value = null
    }

    // --- Profile & Settings ---
    fun updateProfile(profile: UserProfileEntity) = viewModelScope.launch {
        repository.updateProfile(profile)
        showMessage("Profile saved")
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        repository.setThemeMode(mode)
    }

    fun setUnitSystem(unitSystem: UnitSystem) = viewModelScope.launch {
        repository.setUnitSystem(unitSystem)
    }

    fun completeOnboarding(updatedProfile: UserProfileEntity, selectedTemplateId: String?) = viewModelScope.launch {
        repository.completeOnboarding(updatedProfile, selectedTemplateId)
        showMessage("Your Kinetiq plan is ready")
    }

    fun reopenOnboarding() = viewModelScope.launch {
        repository.setHasCompletedOnboarding(false)
    }

    fun applyProgramTemplate(templateId: String) = viewModelScope.launch {
        val planId = repository.applyProgramTemplate(templateId, activate = true)
        if (planId != null) {
            showMessage("Program template activated")
        }
    }

    fun estimateNutritionTargets(
        age: Int,
        isMale: Boolean,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): MacroEstimate = repository.calculateRecommendedTargets(age, isMale, heightCm, weightKg, activityLevel, goal)

    // --- Training Plans, Routines & Weekly Schedule ---
    fun createTrainingPlan(name: String, description: String, activate: Boolean = true) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        repository.createTrainingPlan(name, description, activate)
        showMessage("Training plan \"$name\" created")
    }

    fun setActivePlan(planId: Long) = viewModelScope.launch {
        repository.setActivePlan(planId)
        showMessage("Active training plan switched")
    }

    fun deleteTrainingPlan(planId: Long) = viewModelScope.launch {
        if (repository.deleteTrainingPlan(planId)) {
            showMessage("Training plan removed")
        } else {
            showMessage("At least one training plan must remain")
        }
    }

    fun saveRoutine(
        routineId: Long?,
        planId: Long,
        name: String,
        focusTag: String,
        notes: String,
        exercises: List<RoutineExerciseInput>
    ) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        repository.saveRoutine(routineId, planId, name, focusTag, notes, exercises)
        showMessage(if (routineId == null) "Routine created" else "Routine updated")
    }

    fun renameRoutine(routineId: Long, newName: String) = viewModelScope.launch {
        if (newName.isBlank()) return@launch
        repository.renameRoutine(routineId, newName)
        showMessage("Routine renamed")
    }

    fun duplicateRoutine(routineId: Long) = viewModelScope.launch {
        repository.duplicateRoutine(routineId)
        showMessage("Routine duplicated")
    }

    fun deleteRoutine(routineId: Long) = viewModelScope.launch {
        repository.deleteRoutine(routineId)
        showMessage("Routine deleted")
    }

    fun assignRoutineToDay(planId: Long, dayOfWeek: Int, routineId: Long?) = viewModelScope.launch {
        repository.assignRoutineToDay(planId, dayOfWeek, routineId)
        val dayName = FitnessRepository.dayNameShort(dayOfWeek)
        showMessage(if (routineId == null) "$dayName set as Rest Day" else "$dayName schedule updated")
    }

    // --- Exercise Library ---
    fun toggleExerciseFavorite(id: Long, currentFav: Boolean) = viewModelScope.launch {
        repository.toggleExerciseFavorite(id, !currentFav)
    }

    fun saveCustomExercise(exercise: ExerciseEntity) = viewModelScope.launch {
        repository.saveCustomExercise(exercise)
        showMessage("Exercise \"${exercise.name}\" saved")
    }

    fun addCustomExerciseAndReturn(exercise: ExerciseEntity, onCreated: (ExerciseEntity) -> Unit) = viewModelScope.launch {
        val id = repository.saveCustomExerciseAndReturn(exercise)
        val created = exercise.copy(id = id)
        showMessage("Exercise \"${exercise.name}\" saved")
        onCreated(created)
    }

    fun updateExerciseNotes(exercise: ExerciseEntity, notes: String) = viewModelScope.launch {
        repository.updateExercise(exercise.copy(notes = notes))
        showMessage("Exercise notes saved")
    }

    fun deleteCustomExercise(id: Long) = viewModelScope.launch {
        repository.deleteCustomExercise(id)
        showMessage("Exercise deleted")
    }

    // --- Live Workout Tracker ---
    fun openLiveWorkout() {
        _showLiveWorkout.value = true
    }

    fun minimizeLiveWorkout() {
        _showLiveWorkout.value = false
    }

    fun startWorkoutFromRoutine(routineId: Long) = viewModelScope.launch {
        val currentActive = activeSession.value
        if (currentActive != null) {
            _showLiveWorkout.value = true
            return@launch
        }
        val id = repository.startWorkoutFromRoutine(routineId)
        if (id != null) {
            if (activeSession.value?.id != id) {
                sessionAnchorBaseSeconds = 0L
                sessionAnchorRealtimeMs = SystemClock.elapsedRealtime()
                _activeElapsedSeconds.value = 0L
            }
            _showLiveWorkout.value = true
        }
    }

    fun startQuickWorkout() = viewModelScope.launch {
        val currentActive = activeSession.value
        if (currentActive != null) {
            _showLiveWorkout.value = true
            return@launch
        }
        val id = repository.startQuickEmptyWorkout()
        if (activeSession.value?.id != id) {
            sessionAnchorBaseSeconds = 0L
            sessionAnchorRealtimeMs = SystemClock.elapsedRealtime()
            _activeElapsedSeconds.value = 0L
        }
        _showLiveWorkout.value = true
    }

    fun repeatWorkoutSession(sessionId: Long) = viewModelScope.launch {
        val currentActive = activeSession.value
        if (currentActive != null) {
            _showLiveWorkout.value = true
            return@launch
        }
        val newId = repository.repeatSession(sessionId)
        if (newId != null) {
            if (activeSession.value?.id != newId) {
                sessionAnchorBaseSeconds = 0L
                sessionAnchorRealtimeMs = SystemClock.elapsedRealtime()
                _activeElapsedSeconds.value = 0L
            }
            _showLiveWorkout.value = true
            showMessage("Repeated workout started")
        }
    }

    fun toggleSetCompleted(set: WorkoutSetEntity, exerciseName: String, restSeconds: Int) = viewModelScope.launch {
        val nowCompleted = !set.isCompleted
        val session = activeSession.value
        val nextPartner = if (nowCompleted && session != null && set.setTypeEnum() != SetType.WARMUP) {
            val sessionEx = allSessionExercises.value.filter { it.sessionId == session.id }
            val setsBySe = allWorkoutSets.value.groupBy { it.sessionExerciseId }
            ProGymAnalytics.nextSupersetExerciseInRound(
                orderedSessionExercises = sessionEx,
                completedSessionExerciseId = set.sessionExerciseId,
                setsBySe = setsBySe
            )
        } else null

        repository.updateSetCompletion(
            setId = set.id,
            isCompleted = nowCompleted,
            completedAtMillis = if (nowCompleted) System.currentTimeMillis() else null
        )
        if (nowCompleted) {
            if (nextPartner != null) {
                val groupTag = nextPartner.supersetGroupId ?: "A"
                showMessage("Superset $groupTag → Next: ${nextPartner.exerciseName}")
            } else if (restSeconds > 0) {
                startRestTimer(restSeconds, exerciseName)
            }
        }
    }

    fun updateSetValues(set: WorkoutSetEntity, weightKg: Double?, reps: Int) = viewModelScope.launch {
        repository.updateSetValues(set.id, weightKg, reps)
    }

    fun updateSetType(set: WorkoutSetEntity, nextType: SetType) = viewModelScope.launch {
        repository.updateSetType(set.id, nextType)
    }

    fun updateSetRpe(set: WorkoutSetEntity, rpe: Double?) = viewModelScope.launch {
        repository.updateSetRpe(set.id, rpe)
    }

    fun generateWarmupSets(sessionExerciseId: Long) = viewModelScope.launch {
        val added = repository.generateWarmupSetsForExercise(sessionExerciseId, profile.value.unitEnum())
        if (added > 0) {
            showMessage("Added $added ramped warm-up set${if (added == 1) "" else "s"}")
        } else {
            showMessage("Enter a working weight first to generate warm-ups")
        }
    }

    fun toggleSupersetWithNext(sessionExerciseId: Long) = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        val linked = repository.toggleSessionSupersetWithNext(session.id, sessionExerciseId)
        showMessage(if (linked) "Exercises linked as Superset" else "Superset unlinked")
    }

    fun unlinkSuperset(sessionExerciseId: Long) = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        repository.unlinkSessionExerciseFromSuperset(session.id, sessionExerciseId)
        showMessage("Removed from Superset")
    }

    fun addSetToExercise(sessionExerciseId: Long, isBodyweight: Boolean) = viewModelScope.launch {
        repository.addSetToSessionExercise(sessionExerciseId, isBodyweight)
    }

    fun deleteSet(setId: Long, sessionExerciseId: Long) = viewModelScope.launch {
        repository.deleteWorkoutSet(setId, sessionExerciseId)
    }

    fun addExerciseToSession(exercise: ExerciseEntity) = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        repository.addExerciseToActiveSession(session.id, exercise)
        showMessage("Added ${exercise.name}")
    }

    fun addExercisesToSession(exercises: List<ExerciseEntity>) = viewModelScope.launch {
        if (exercises.isEmpty()) return@launch
        val session = activeSession.value ?: return@launch
        repository.addExercisesToActiveSession(session.id, exercises)
        val msg = if (exercises.size == 1) {
            "Added ${exercises.first().name}"
        } else {
            "Added ${exercises.size} exercises"
        }
        showMessage(msg)
    }

    fun replaceSessionExercise(sessionExercise: SessionExerciseEntity, replacement: ExerciseEntity) = viewModelScope.launch {
        repository.replaceSessionExercise(sessionExercise, replacement)
        showMessage("Swapped to ${replacement.name}")
    }

    fun toggleSkipExercise(sessionExercise: SessionExerciseEntity) = viewModelScope.launch {
        repository.toggleSkipSessionExercise(sessionExercise)
    }

    fun updateSessionExerciseNotes(sessionExercise: SessionExerciseEntity, notes: String) = viewModelScope.launch {
        repository.updateSessionExerciseNotes(sessionExercise, notes)
    }

    fun removeSessionExercise(sessionExerciseId: Long) = viewModelScope.launch {
        repository.removeSessionExercise(sessionExerciseId)
    }

    fun togglePauseWorkout() = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        syncTimersFromClock()
        val isPaused = session.statusEnum() == SessionStatus.PAUSED
        repository.setSessionPaused(session, !isPaused, _activeElapsedSeconds.value)
    }

    fun finishActiveWorkout(notes: String = "") = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        syncTimersFromClock()
        val priorRecords = personalRecords.value.associate { it.exerciseId to it.estimated1RmKg }

        val completed = repository.finishSession(session, _activeElapsedSeconds.value, notes)
        restEndRealtimeMs = 0L
        _restTimer.value = RestTimerState()
        _showLiveWorkout.value = false

        // Count newly broken PRs in this session (excluding warm-up & 0-rep sets)
        val currentSessionExercises = allSessionExercises.value.filter { it.sessionId == session.id && !it.isSkipped }
        val setsBySe = allWorkoutSets.value
            .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP && it.actualReps > 0 }
            .groupBy { it.sessionExerciseId }
        val brokenPrNames = mutableListOf<String>()
        currentSessionExercises.forEach { se ->
            val oldBest = priorRecords[se.exerciseId] ?: 0.0
            val sessionBest = setsBySe[se.id].orEmpty().maxOfOrNull { s ->
                val wt = s.weightKg?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                estimateOneRepMax(wt, s.actualReps)
            } ?: 0.0
            if (sessionBest > oldBest && sessionBest > 0.0) {
                brokenPrNames += se.exerciseName
            }
        }
        val distinctBroken = brokenPrNames.distinct()

        val updatedCompletedDates = (completedSessions.value.map { it.dateIso } + completed.dateIso).toSet()
        val streakDays = calculateStreakDays(updatedCompletedDates, FitnessRepository.todayIso()).coerceAtLeast(1)

        _completionSummary.value = WorkoutCompletionSummary(
            routineName = completed.routineName,
            durationSeconds = completed.durationSeconds,
            setsCompleted = completed.totalSetsCompleted,
            totalVolumeKg = completed.totalVolumeKg,
            newPrCount = distinctBroken.size,
            streakDays = streakDays,
            brokenPrExercises = distinctBroken
        )
    }

    fun cancelActiveWorkout() = viewModelScope.launch {
        val session = activeSession.value ?: return@launch
        repository.cancelSession(session.id)
        restEndRealtimeMs = 0L
        _restTimer.value = RestTimerState()
        _showLiveWorkout.value = false
        showMessage("Workout cancelled")
    }

    fun deleteCompletedSession(sessionId: Long) = viewModelScope.launch {
        repository.deleteCompletedSession(sessionId)
        showMessage("Workout removed from history")
    }

    // --- Rest Timer Controls ---
    fun startRestTimer(seconds: Int, label: String = "Rest") {
        val safe = seconds.coerceIn(10, 600)
        restEndRealtimeMs = SystemClock.elapsedRealtime() + safe * 1000L
        _restTimer.value = RestTimerState(
            isActive = true,
            isPaused = false,
            totalSeconds = safe,
            remainingSeconds = safe,
            label = label
        )
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _restTimer.update { state ->
            if (!state.isActive) return@update state
            val nextRem = (state.remainingSeconds + deltaSeconds).coerceIn(5, 600)
            val nextTotal = maxOf(state.totalSeconds, nextRem)
            if (!state.isPaused) {
                restEndRealtimeMs = SystemClock.elapsedRealtime() + nextRem * 1000L
            }
            state.copy(remainingSeconds = nextRem, totalSeconds = nextTotal)
        }
    }

    fun toggleRestTimerPause() {
        _restTimer.update { state ->
            if (!state.isActive) return@update state
            val nowPaused = !state.isPaused
            if (!nowPaused) {
                restEndRealtimeMs = SystemClock.elapsedRealtime() + state.remainingSeconds * 1000L
            } else {
                restEndRealtimeMs = 0L
            }
            state.copy(isPaused = nowPaused)
        }
    }

    fun skipRestTimer() {
        restEndRealtimeMs = 0L
        _restTimer.value = RestTimerState()
    }

    private fun triggerRestCompleteFeedback() {
        val p = profile.value
        val ctx = getApplication<Application>()
        if (p.restTimerVibrate) {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vm?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (vibrator?.hasVibrator() == true) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(220L)
                    }
                }
            }
        }
        if (p.restTimerSound) {
            runCatching {
                toneReleaseJob?.cancel()
                activeToneGenerator?.release()
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                activeToneGenerator = tg
                tg.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                toneReleaseJob = viewModelScope.launch {
                    delay(300L)
                    runCatching { tg.release() }
                    if (activeToneGenerator === tg) {
                        activeToneGenerator = null
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        toneReleaseJob?.cancel()
        runCatching { activeToneGenerator?.release() }
        activeToneGenerator = null
    }

    // --- Nutrition, Diet Planner & Water ---
    fun setNutritionDate(dateIso: String) {
        _selectedNutritionDate.value = dateIso
    }

    fun logFood(mealType: MealType, food: FoodItemEntity, quantity: Double) = viewModelScope.launch {
        repository.logFood(_selectedNutritionDate.value, mealType, food, quantity)
        showMessage("Logged ${food.name}")
    }

    fun logSavedMeal(mealType: MealType, meal: SavedMealEntity) = viewModelScope.launch {
        repository.logSavedMeal(_selectedNutritionDate.value, mealType, meal)
        showMessage("Logged ${meal.name}")
    }

    fun quickAddCalories(
        dateIso: String,
        mealType: MealType,
        label: String,
        calories: Int,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatG: Double = 0.0
    ) = viewModelScope.launch {
        if (repository.quickAddCalories(dateIso, mealType, label, calories, proteinG, carbsG, fatG)) {
            showMessage("Logged ${label.trim().ifEmpty { "Quick Add" }}")
        }
    }

    fun quickAddCalories(
        mealType: MealType,
        label: String,
        calories: Int,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatG: Double = 0.0
    ) = quickAddCalories(
        dateIso = _selectedNutritionDate.value,
        mealType = mealType,
        label = label,
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG
    )

    fun copyDietDayToSelectedDate(dayOfWeek: Int) = viewModelScope.launch {
        repository.copyDietDayToLog(dayOfWeek, _selectedNutritionDate.value)
        showMessage("Copied ${FitnessRepository.dayNameFull(dayOfWeek)}'s meals to log")
    }

    fun deleteMealLog(id: Long) = viewModelScope.launch {
        repository.deleteMealLog(id)
    }

    fun addCustomFood(food: FoodItemEntity) = viewModelScope.launch {
        repository.addCustomFood(food)
        showMessage("Added custom food \"${food.name}\"")
    }

    fun toggleFoodFavorite(id: Long, currentFav: Boolean) = viewModelScope.launch {
        repository.toggleFoodFavorite(id, !currentFav)
    }

    fun deleteCustomFood(id: Long) = viewModelScope.launch {
        repository.deleteCustomFood(id)
        showMessage("Custom food removed")
    }

    fun saveMealRecipe(meal: SavedMealEntity) = viewModelScope.launch {
        repository.saveMealRecipe(meal)
        showMessage("Saved meal \"${meal.name}\"")
    }

    fun deleteSavedMeal(meal: SavedMealEntity) = viewModelScope.launch {
        repository.deleteSavedMeal(meal)
        showMessage("Saved meal removed")
    }

    fun saveDietPlanEntry(entry: DietPlanDayEntity) = viewModelScope.launch {
        repository.saveDietPlanEntry(entry)
        showMessage("Meal plan updated")
    }

    fun logWater(amountMl: Int, dateIso: String = _todayIso.value) = viewModelScope.launch {
        if (repository.logWater(dateIso, amountMl)) {
            val formatted = com.example.data.model.UnitConverter.formatWater(amountMl, profile.value.unitEnum())
            showMessage("+$formatted water logged")
        }
    }

    fun deleteWaterLog(id: Long) = viewModelScope.launch {
        repository.deleteWaterLog(id)
    }

    // --- Body Progress & Local Photos ---
    fun addBodyProgress(entry: BodyProgressEntity, pickedPhotoUri: Uri?) = viewModelScope.launch {
        val storedPath = pickedPhotoUri?.let { backupManager.copyPickedPhotoToInternalStorage(it) }
        repository.addBodyProgress(entry.copy(photoPath = storedPath))
        if (pickedPhotoUri != null && storedPath == null) {
            showMessage("Entry saved, but photo could not be copied")
        } else {
            showMessage("Progress entry saved locally")
        }
    }

    fun deleteBodyProgress(id: Long) = viewModelScope.launch {
        val deletedPhotoPath = repository.deleteBodyProgress(id)
        backupManager.deleteLocalPhotoIfUnused(deletedPhotoPath)
        showMessage("Progress entry deleted")
    }

    // --- Offline Backup, Restore & Reset ---
    fun exportBackup(uri: Uri) = viewModelScope.launch {
        val result = backupManager.writeBackupToUri(uri)
        if (result.isSuccess) {
            showMessage("Backup exported successfully")
        } else {
            showMessage("Export failed: ${result.exceptionOrNull()?.message ?: "Unknown error"}")
        }
    }

    fun importBackup(uri: Uri) = viewModelScope.launch {
        val result = backupManager.importFromUri(uri)
        if (result.isSuccess) {
            repository.ensureSeeded()
            restEndRealtimeMs = 0L
            lastSyncedSessionId = null
            lastSyncedStatus = null
            sessionAnchorBaseSeconds = 0L
            sessionAnchorRealtimeMs = 0L
            _activeElapsedSeconds.value = 0L
            _restTimer.value = RestTimerState()
            _showLiveWorkout.value = false
            _completionSummary.value = null
            showMessage("Personal data restored successfully")
        } else {
            showMessage("Import failed: ${result.exceptionOrNull()?.message ?: "Invalid file"}")
        }
    }

    fun resetAllData() = viewModelScope.launch {
        backupManager.deleteAllLocalPhotos()
        repository.resetAllData()
        restEndRealtimeMs = 0L
        lastSyncedSessionId = null
        lastSyncedStatus = null
        sessionAnchorBaseSeconds = 0L
        sessionAnchorRealtimeMs = 0L
        _activeElapsedSeconds.value = 0L
        _restTimer.value = RestTimerState()
        _showLiveWorkout.value = false
        _completionSummary.value = null
        showMessage("Application data reset to defaults")
    }

    // --- Helper Queries ---
    fun previousPerformanceForExercise(exerciseId: Long): String? =
        previousPerformanceMap.value[exerciseId]

    companion object {
        fun estimateOneRepMax(weightKg: Double, actualReps: Int): Double {
            if (actualReps <= 0 || !weightKg.isFinite()) return 0.0
            return when {
                weightKg <= 0.0 -> actualReps.toDouble()
                actualReps == 1 -> weightKg
                else -> weightKg * (1.0 + actualReps / 30.0)
            }
        }
        fun calculateStreakDays(completedDatesIso: Set<String>, todayIso: String): Int {
            if (completedDatesIso.isEmpty()) return 0
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val todayDate = runCatching { fmt.parse(todayIso) }.getOrNull() ?: return 0
            val cal = Calendar.getInstance().apply { time = todayDate }

            if (!completedDatesIso.contains(todayIso)) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yesterdayIso = fmt.format(cal.time)
                if (!completedDatesIso.contains(yesterdayIso)) return 0
            }

            var streak = 0
            while (completedDatesIso.contains(fmt.format(cal.time))) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }
    }
}
