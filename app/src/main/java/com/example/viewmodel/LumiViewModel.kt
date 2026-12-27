package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CheckInEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.LumiDatabase
import com.example.data.local.LumiStateEntity
import com.example.data.local.MicroBreakEntity
import com.example.data.local.MiniTaskEntity
import com.example.data.repository.LumiRepository
import com.example.model.BadgeProgress
import com.example.model.DailySummary
import com.example.model.DateUtils
import com.example.model.FoodType
import com.example.model.HomeDecorItem
import com.example.model.LumiMood
import com.example.model.MascotAnimal
import com.example.model.MascotHomeTheme
import com.example.model.MicroBreakType
import com.example.model.ReturnEase
import com.example.model.RewardResult
import com.example.model.RhythmMode
import com.example.model.TaskFilter
import com.example.model.TimeSlot
import com.example.model.WeeklyDayRow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    FOCUS,
    BREAKS,
    TASKS,
    TRENDS
}

data class ActiveMicroBreakState(
    val type: MicroBreakType,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isPaused: Boolean = false,
    val awaitingReturnFeedback: Boolean = false
)

data class ReturnFeedbackBanner(
    val message: String,
    val suggestGentleMode: Boolean
)

private data class TransientUiState(
    val activeTab: AppTab = AppTab.HOME,
    val selectedTimeSlot: TimeSlot = TimeSlot.current(),
    val selectedEnergy: Int = 3,
    val selectedFocus: Int = 3,
    val lastRecommendedMode: RhythmMode? = null,
    val checkedGentleTasks: Set<Int> = emptySet(),
    val activeRhythmMode: RhythmMode = RhythmMode.BALANCED,
    val customFocusMinutes: Int? = null,
    val focusGoalText: String = "",
    val timerTotalSeconds: Int = RhythmMode.BALANCED.focusMinutes * 60,
    val timerRemainingSeconds: Int = RhythmMode.BALANCED.focusMinutes * 60,
    val isTimerRunning: Boolean = false,
    val isFocusFullScreen: Boolean = false,
    val sessionEyeRestCount: Int = 0,
    val show2020Nudge: Boolean = false,
    val quickEyeRestRemainingSeconds: Int? = null,
    val activeMicroBreak: ActiveMicroBreakState? = null,
    val returnFeedbackBanner: ReturnFeedbackBanner? = null,
    val lastRewardResult: RewardResult? = null,
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val spinTrigger: Int = 0,
    val danceTrigger: Int = 0,
    val jumpTrigger: Int = 0,
    val isMiniPlayActive: Boolean = false,
    val playStarsCaught: Int = 0,
    val lumiSpeech: String? = null,
    val snackbarMessage: String? = null
)

data class LumiUiState(
    val activeTab: AppTab = AppTab.HOME,
    val lumiState: LumiStateEntity = LumiStateEntity(),
    val mascotAnimal: MascotAnimal = MascotAnimal.FOX,
    val petName: String = "Lumi",
    val homeTheme: MascotHomeTheme = MascotHomeTheme.LAVENDER_ROOM,
    val homeDecorItems: Set<HomeDecorItem> = setOf(
        HomeDecorItem.LAMP,
        HomeDecorItem.PLANT,
        HomeDecorItem.CUSHION,
        HomeDecorItem.FAIRY_LIGHTS
    ),
    val lumiMood: LumiMood = LumiMood.CALM,
    val lumiSpeech: String = "Merhaba! Günün bu saatinde zihnine en uygun tempoyu birlikte seçelim.",
    val selectedTimeSlot: TimeSlot = TimeSlot.current(),
    val selectedEnergy: Int = 3,
    val selectedFocus: Int = 3,
    val lastRecommendedMode: RhythmMode? = null,
    val checkedGentleTasks: Set<Int> = emptySet(),
    val activeRhythmMode: RhythmMode = RhythmMode.BALANCED,
    val customFocusMinutes: Int? = null,
    val focusGoalText: String = "",
    val timerTotalSeconds: Int = RhythmMode.BALANCED.focusMinutes * 60,
    val timerRemainingSeconds: Int = RhythmMode.BALANCED.focusMinutes * 60,
    val isTimerRunning: Boolean = false,
    val isFocusFullScreen: Boolean = false,
    val sessionEyeRestCount: Int = 0,
    val show2020Nudge: Boolean = false,
    val quickEyeRestRemainingSeconds: Int? = null,
    val activeMicroBreak: ActiveMicroBreakState? = null,
    val returnFeedbackBanner: ReturnFeedbackBanner? = null,
    val lastRewardResult: RewardResult? = null,
    val todaySummary: DailySummary = DailySummary(),
    val dailyGoalMinutes: Int = 240,
    val weeklyRows: List<WeeklyDayRow> = emptyList(),
    val weeklyInsight: String = "",
    val weeklyCsv: String = "",
    val badges: List<BadgeProgress> = emptyList(),
    val miniTasks: List<MiniTaskEntity> = emptyList(),
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val spinTrigger: Int = 0,
    val danceTrigger: Int = 0,
    val jumpTrigger: Int = 0,
    val isMiniPlayActive: Boolean = false,
    val playStarsCaught: Int = 0,
    val snackbarMessage: String? = null
) {
    val activeFocusMinutes: Int
        get() = customFocusMinutes ?: activeRhythmMode.focusMinutes

    val timerElapsedSeconds: Int
        get() = (timerTotalSeconds - timerRemainingSeconds).coerceAtLeast(0)

    val timerProgress: Float
        get() = if (timerTotalSeconds <= 0) 0f
        else (timerTotalSeconds - timerRemainingSeconds).toFloat() / timerTotalSeconds.toFloat()

    val dailyGoalProgress: Float
        get() = if (dailyGoalMinutes <= 0) 0f
        else (todaySummary.focusMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

    val dailyGoalPercent: Int
        get() = (dailyGoalProgress * 100f).toInt().coerceIn(0, 100)
}

private data class DbSnapshot(
    val lumiState: LumiStateEntity,
    val checkIns: List<CheckInEntity>,
    val sessions: List<FocusSessionEntity>,
    val breaks: List<MicroBreakEntity>,
    val tasks: List<MiniTaskEntity>,
    val unlockedMap: Map<String, Long>
)

class LumiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LumiRepository = LumiRepository(
        LumiDatabase.getInstance(application).lumiDao()
    )

    private val transientState = MutableStateFlow(TransientUiState())

    private var focusTimerJob: Job? = null
    private var quickEyeJob: Job? = null
    private var microBreakJob: Job? = null
    private var moodRevertJob: Job? = null

    private val dbSnapshotFlow = combine(
        repository.lumiState,
        repository.checkIns,
        repository.focusSessions,
        repository.microBreaks,
        repository.miniTasks
    ) { state, checkIns, sessions, breaks, tasks ->
        DbSnapshot(state, checkIns, sessions, breaks, tasks, emptyMap())
    }.combine(repository.unlockedBadges) { snapshot, unlocked ->
        snapshot.copy(unlockedMap = unlocked.associate { it.badgeKey to it.unlockedAt })
    }

    val uiState: StateFlow<LumiUiState> = combine(
        dbSnapshotFlow,
        transientState
    ) { db, ui ->
        val todayKey = DateUtils.todayKey()
        val todaySummary = LumiRepository.computeDailySummary(
            todayKey = todayKey,
            checkIns = db.checkIns,
            sessions = db.sessions,
            breaks = db.breaks
        )
        val weeklyRows = LumiRepository.computeWeeklyRows(
            checkIns = db.checkIns,
            sessions = db.sessions,
            breaks = db.breaks
        )
        val weeklyInsight = LumiRepository.generateWeeklyInsight(
            checkIns = db.checkIns,
            sessions = db.sessions,
            breaks = db.breaks
        )
        val weeklyCsv = LumiRepository.buildWeeklyCsv(weeklyRows, weeklyInsight)
        val badges = LumiRepository.computeBadgeProgress(
            lumiState = db.lumiState,
            checkIns = db.checkIns,
            sessions = db.sessions,
            breaks = db.breaks,
            unlockedMap = db.unlockedMap
        )
        val mood = LumiMood.fromName(db.lumiState.mood)
        val animal = MascotAnimal.fromName(db.lumiState.animalType)
        val petName = db.lumiState.petName.ifBlank { "Lumi" }
        val homeTheme = MascotHomeTheme.fromName(db.lumiState.homeTheme)
        val homeDecor = HomeDecorItem.parseSet(db.lumiState.homeDecorCsv)
        val defaultSpeech = defaultGreetingFor(ui.selectedTimeSlot, mood, db.lumiState.hunger, petName, animal)

        LumiUiState(
            activeTab = ui.activeTab,
            lumiState = db.lumiState,
            mascotAnimal = animal,
            petName = petName,
            homeTheme = homeTheme,
            homeDecorItems = homeDecor,
            lumiMood = mood,
            lumiSpeech = ui.lumiSpeech ?: defaultSpeech,
            selectedTimeSlot = ui.selectedTimeSlot,
            selectedEnergy = ui.selectedEnergy,
            selectedFocus = ui.selectedFocus,
            lastRecommendedMode = ui.lastRecommendedMode,
            checkedGentleTasks = ui.checkedGentleTasks,
            activeRhythmMode = ui.activeRhythmMode,
            customFocusMinutes = ui.customFocusMinutes,
            focusGoalText = ui.focusGoalText,
            timerTotalSeconds = ui.timerTotalSeconds,
            timerRemainingSeconds = ui.timerRemainingSeconds,
            isTimerRunning = ui.isTimerRunning,
            isFocusFullScreen = ui.isFocusFullScreen,
            sessionEyeRestCount = ui.sessionEyeRestCount,
            show2020Nudge = ui.show2020Nudge,
            quickEyeRestRemainingSeconds = ui.quickEyeRestRemainingSeconds,
            activeMicroBreak = ui.activeMicroBreak,
            returnFeedbackBanner = ui.returnFeedbackBanner,
            lastRewardResult = ui.lastRewardResult,
            todaySummary = todaySummary,
            dailyGoalMinutes = db.lumiState.dailyGoalMinutes,
            weeklyRows = weeklyRows,
            weeklyInsight = weeklyInsight,
            weeklyCsv = weeklyCsv,
            badges = badges,
            miniTasks = db.tasks,
            taskFilter = ui.taskFilter,
            spinTrigger = ui.spinTrigger,
            danceTrigger = ui.danceTrigger,
            jumpTrigger = ui.jumpTrigger,
            isMiniPlayActive = ui.isMiniPlayActive,
            playStarsCaught = ui.playStarsCaught,
            snackbarMessage = ui.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LumiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectTab(tab: AppTab) {
        transientState.update { it.copy(activeTab = tab) }
    }

    fun selectTimeSlot(slot: TimeSlot) {
        transientState.update { it.copy(selectedTimeSlot = slot, lumiSpeech = null) }
    }

    fun updateDailyGoalHours(hours: Float) {
        val minutes = (hours.coerceIn(0.5f, 16f) * 60f).toInt()
        viewModelScope.launch {
            repository.updateDailyGoalMinutes(minutes)
            transientState.update {
                it.copy(snackbarMessage = "Günlük çalışma hedefi ${DateUtils.formatGoalHours(minutes)} olarak güncellendi.")
            }
        }
    }

    fun selectAnimal(animal: MascotAnimal) {
        viewModelScope.launch {
            repository.selectAnimal(animal)
            val petName = uiState.value.petName
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = "Merhaba! Ben ${animal.emoji} $petName (${animal.trName}), artık yeni odak arkadaşın benim!"
                )
            }
        }
    }

    fun updatePetName(rawName: String) {
        viewModelScope.launch {
            val saved = repository.updatePetName(rawName)
            val animal = uiState.value.mascotAnimal
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = "Yeni ismime bayıldım! Ben artık ${animal.emoji} $saved!",
                    snackbarMessage = "Maskot ismi \"$saved\" olarak kaydedildi."
                )
            }
        }
    }

    fun selectEnergy(value: Int) {
        transientState.update { it.copy(selectedEnergy = value.coerceIn(1, 5)) }
    }

    fun selectFocus(value: Int) {
        transientState.update { it.copy(selectedFocus = value.coerceIn(1, 5)) }
    }

    fun toggleGentlePresetTask(index: Int) {
        transientState.update { state ->
            val updated = if (index in state.checkedGentleTasks) {
                state.checkedGentleTasks - index
            } else {
                state.checkedGentleTasks + index
            }
            state.copy(checkedGentleTasks = updated)
        }
    }

    fun submitCheckIn() {
        val snapshot = transientState.value
        viewModelScope.launch {
            val (mode, newBadges) = repository.recordCheckIn(
                timeSlot = snapshot.selectedTimeSlot,
                energy = snapshot.selectedEnergy,
                focus = snapshot.selectedFocus
            )
            val badgeNote = if (newBadges.isNotEmpty()) {
                " Yeni rozet açıldı: ${newBadges.joinToString { "${it.emoji} ${it.trTitle}" }}!"
            } else ""
            transientState.update { state ->
                val shouldResetTimer = !state.isTimerRunning
                state.copy(
                    lastRecommendedMode = mode,
                    activeRhythmMode = mode,
                    customFocusMinutes = null,
                    timerTotalSeconds = if (shouldResetTimer) mode.focusMinutes * 60 else state.timerTotalSeconds,
                    timerRemainingSeconds = if (shouldResetTimer) mode.focusMinutes * 60 else state.timerRemainingSeconds,
                    lumiSpeech = mode.lumiMessage,
                    snackbarMessage = "Check-in kaydedildi: ${mode.trTitle}.$badgeNote"
                )
            }
        }
    }

    fun selectRhythmMode(mode: RhythmMode) {
        focusTimerJob?.cancel()
        transientState.update {
            it.copy(
                activeRhythmMode = mode,
                customFocusMinutes = null,
                timerTotalSeconds = mode.focusMinutes * 60,
                timerRemainingSeconds = mode.focusMinutes * 60,
                isTimerRunning = false,
                sessionEyeRestCount = 0,
                show2020Nudge = false,
                returnFeedbackBanner = null
            )
        }
    }

    fun setCustomFocusMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 90)
        focusTimerJob?.cancel()
        transientState.update {
            it.copy(
                customFocusMinutes = clamped,
                timerTotalSeconds = clamped * 60,
                timerRemainingSeconds = clamped * 60,
                isTimerRunning = false,
                sessionEyeRestCount = 0,
                show2020Nudge = false
            )
        }
    }

    fun setFocusFullScreen(enabled: Boolean) {
        transientState.update { it.copy(isFocusFullScreen = enabled) }
    }

    fun updateFocusGoal(text: String) {
        transientState.update { it.copy(focusGoalText = text) }
    }

    fun setTaskAsFocusGoal(title: String) {
        transientState.update {
            it.copy(
                activeTab = AppTab.FOCUS,
                focusGoalText = title,
                snackbarMessage = "Odak hedefine aktarıldı: $title"
            )
        }
    }

    fun petLumi() {
        viewModelScope.launch {
            val updated = repository.petLumi()
            val animal = MascotAnimal.fromName(updated.animalType)
            val name = updated.petName.ifBlank { "Lumi" }
            val speech = if (updated.hunger < 25) {
                "$name biraz acıktı! Bir parça taze bambu beni hemen canlandırır."
            } else {
                "${animal.emoji} $name çok mutlu oldu! Nazik dokunuşunla enerjim yükseldi."
            }
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = speech
                )
            }
        }
    }

    fun selectHomeTheme(theme: MascotHomeTheme) {
        viewModelScope.launch {
            repository.selectHomeTheme(theme)
            val name = uiState.value.petName
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = "${theme.emoji} $name yeni evine bayıldı: ${theme.trName}!"
                )
            }
        }
    }

    fun toggleHomeDecorItem(item: HomeDecorItem) {
        viewModelScope.launch {
            repository.toggleHomeDecorItem(item)
            val name = uiState.value.petName
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = "${item.emoji} $name'nin odası daha da sıcacık oldu!"
                )
            }
        }
    }

    fun toggleMiniPlayMode() {
        val next = !transientState.value.isMiniPlayActive
        val name = uiState.value.petName
        if (next) {
            playWithLumi()
        }
        transientState.update {
            it.copy(
                isMiniPlayActive = next,
                lumiSpeech = if (next) {
                    "🎮 Oyun zamanı! Ekranda zıplayan yıldızlara dokun, $name ile birlikte yakala (+5 XP)!"
                } else {
                    "Harika oynadık! $name şimdi çok mutlu ve sakin."
                }
            )
        }
    }

    fun catchPlayStar() {
        viewModelScope.launch {
            val leveledUp = repository.catchPlayStar()
            val name = uiState.value.petName
            transientState.update {
                val caught = it.playStarsCaught + 1
                it.copy(
                    playStarsCaught = caught,
                    jumpTrigger = it.jumpTrigger + 1,
                    danceTrigger = it.danceTrigger + 1,
                    lumiSpeech = if (leveledUp) {
                        "🎉 $name oyun oynarken seviye atladı! Yıldız yakalama ustası!"
                    } else {
                        "⭐ Süper! $name yıldızı yakaladı! (+5 XP · Toplam: $caught)"
                    }
                )
            }
        }
    }

    fun playWithLumi() {
        viewModelScope.launch {
            val updated = repository.playWithLumi()
            val name = updated.petName.ifBlank { "Lumi" }
            val animal = MascotAnimal.fromName(updated.animalType)
            transientState.update {
                it.copy(
                    danceTrigger = it.danceTrigger + 1,
                    lumiSpeech = "${animal.emoji} $name dans ediyor! Küçük bir neşe molası odağı parlatır!"
                )
            }
            moodRevertJob?.cancel()
            moodRevertJob = viewModelScope.launch {
                delay(2600L)
                if (!transientState.value.isTimerRunning) {
                    repository.setLumiMood(LumiMood.HAPPY)
                }
            }
        }
    }

    fun spinLumi() {
        val name = uiState.value.petName
        val animal = uiState.value.mascotAnimal
        transientState.update {
            it.copy(
                spinTrigger = it.spinTrigger + 1,
                lumiSpeech = "Viiuu! ${animal.emoji} $name 360° döndü — parmağınla da istediğin açıya çevirebilirsin!"
            )
        }
    }

    fun previewLumiMood(mood: LumiMood) {
        viewModelScope.launch {
            repository.setLumiMood(mood)
            val name = uiState.value.petName
            val speech = when (mood) {
                LumiMood.CALM -> "$name sakin ve dengede, senin tempona hazır."
                LumiMood.FOCUSED -> "$name odak modunda! Tek bir işe nazikçe odaklanalım."
                LumiMood.GENTLE -> "$name yumuşak modda, acelemiz yok."
                LumiMood.HAPPY -> "$name çok mutlu! Bugün harika küçük adımlar atıyoruz."
                LumiMood.SAD -> "$name biraz yorgun görünüyor... Biraz dinlenip atıştırmalık alalım mı?"
                LumiMood.ANGRY -> "Hımpf! $name gözlerini dinlendirmeyi unutmamanı hatırlatıyor!"
                LumiMood.EATING -> "Ham hum! Bu atıştırmalık nefis!"
                LumiMood.CELEBRATE -> "Yaşasın! $name ritmini kutluyor!"
            }
            transientState.update { it.copy(lumiSpeech = speech) }
        }
    }

    fun feedLumi(foodType: FoodType) {
        viewModelScope.launch {
            val (fed, leveledUp) = repository.feedLumi(foodType)
            val name = uiState.value.petName
            if (!fed) {
                transientState.update {
                    it.copy(snackbarMessage = "${foodType.trName} kalmadı. Odak oturumu tamamlayarak kazanabilirsin!")
                }
                return@launch
            }
            val msg = if (leveledUp) {
                "$name seviye atladı! ${foodType.emoji} ${foodType.trName} süper enerji verdi!"
            } else {
                "$name ${foodType.trName} yedi! +${foodType.hungerGain} Tokluk, +${foodType.happinessGain} Mutluluk, +${foodType.xpGain} XP"
            }
            transientState.update {
                it.copy(
                    jumpTrigger = it.jumpTrigger + 1,
                    lumiSpeech = msg,
                    snackbarMessage = msg
                )
            }
            moodRevertJob?.cancel()
            moodRevertJob = viewModelScope.launch {
                delay(2800L)
                if (!transientState.value.isTimerRunning) {
                    repository.setLumiMood(LumiMood.HAPPY)
                }
            }
        }
    }

    fun toggleFocusTimer() {
        if (transientState.value.isTimerRunning) pauseFocusTimer() else startFocusTimer()
    }

    private fun startFocusTimer() {
        focusTimerJob?.cancel()
        val name = uiState.value.petName
        transientState.update { state ->
            val rem = if (state.timerRemainingSeconds <= 0) state.timerTotalSeconds else state.timerRemainingSeconds
            state.copy(
                timerRemainingSeconds = rem,
                isTimerRunning = true,
                lumiSpeech = "Odak bloğu başladı! $name yanında bekliyor, 20 dakikada bir gözlerini hatırlatacak."
            )
        }
        viewModelScope.launch {
            repository.setLumiMood(LumiMood.FOCUSED)
        }
        focusTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var finished = false
                transientState.update { state ->
                    if (!state.isTimerRunning) return@update state
                    val nextRemaining = (state.timerRemainingSeconds - 1).coerceAtLeast(0)
                    val elapsed = state.timerTotalSeconds - nextRemaining
                    val hit20MinMark = elapsed > 0 && elapsed % (20 * 60) == 0 && nextRemaining > 0
                    if (nextRemaining == 0) finished = true
                    state.copy(
                        timerRemainingSeconds = nextRemaining,
                        isTimerRunning = nextRemaining > 0,
                        show2020Nudge = state.show2020Nudge || hit20MinMark
                    )
                }
                if (finished) {
                    val mins = (transientState.value.timerTotalSeconds / 60).coerceAtLeast(1)
                    finishFocusSessionWithMinutes(mins)
                    break
                }
            }
        }
    }

    fun pauseFocusTimer() {
        focusTimerJob?.cancel()
        transientState.update {
            it.copy(
                isTimerRunning = false,
                lumiSpeech = "Duraklattık. Hazır olduğunda kaldığın yerden yumuşakça devam edebilirsin."
            )
        }
        viewModelScope.launch {
            repository.setLumiMood(LumiMood.CALM)
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        transientState.update {
            it.copy(
                timerRemainingSeconds = it.timerTotalSeconds,
                isTimerRunning = false,
                sessionEyeRestCount = 0,
                show2020Nudge = false
            )
        }
    }

    fun finishFocusSessionWithMinutes(minutes: Int) {
        focusTimerJob?.cancel()
        val snapshot = transientState.value
        val name = uiState.value.petName
        viewModelScope.launch {
            val result = repository.completeFocusSession(
                timeSlot = snapshot.selectedTimeSlot,
                rhythmMode = snapshot.activeRhythmMode,
                goalText = snapshot.focusGoalText,
                focusMinutes = minutes,
                sessionEyeRests = snapshot.sessionEyeRestCount
            )
            transientState.update { state ->
                state.copy(
                    isTimerRunning = false,
                    isFocusFullScreen = false,
                    timerRemainingSeconds = state.timerTotalSeconds,
                    sessionEyeRestCount = 0,
                    show2020Nudge = false,
                    lastRewardResult = result,
                    jumpTrigger = state.jumpTrigger + 1,
                    lumiSpeech = "Harikasın! $minutes dk odak tamamladın; $name +${result.xpGained} XP kazandı!"
                )
            }
        }
    }

    fun dismissRewardResult() {
        transientState.update { it.copy(lastRewardResult = null) }
    }

    fun startQuickEyeRest2020() {
        quickEyeJob?.cancel()
        transientState.update {
            it.copy(
                quickEyeRestRemainingSeconds = 20,
                show2020Nudge = false
            )
        }
        quickEyeJob = viewModelScope.launch {
            var remaining = 20
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                transientState.update { it.copy(quickEyeRestRemainingSeconds = remaining) }
            }
            completeQuickEyeRest()
        }
    }

    fun cancelQuickEyeRest2020() {
        quickEyeJob?.cancel()
        transientState.update { it.copy(quickEyeRestRemainingSeconds = null) }
    }

    fun completeQuickEyeRestEarly() {
        quickEyeJob?.cancel()
        viewModelScope.launch {
            completeQuickEyeRest()
        }
    }

    private suspend fun completeQuickEyeRest() {
        val stateBefore = transientState.value
        val inSession = stateBefore.isTimerRunning || stateBefore.timerRemainingSeconds < stateBefore.timerTotalSeconds
        val newBadges = repository.recordQuickEyeRest(grantStandaloneXp = !inSession)
        val badgeText = if (newBadges.isNotEmpty()) {
            " Yeni rozet: ${newBadges.joinToString { "${it.emoji} ${it.trTitle}" }}!"
        } else ""
        transientState.update { state ->
            state.copy(
                quickEyeRestRemainingSeconds = null,
                sessionEyeRestCount = if (inSession) state.sessionEyeRestCount + 1 else state.sessionEyeRestCount,
                lumiSpeech = "Gözlerin harika dinlendi! 20-20-20 molası kaydedildi (+5 XP).",
                snackbarMessage = "20-20-20 göz molası tamamlandı! +5 bonus XP.$badgeText"
            )
        }
    }

    fun startMicroBreak(type: MicroBreakType) {
        microBreakJob?.cancel()
        if (transientState.value.isTimerRunning) {
            pauseFocusTimer()
        }
        transientState.update {
            it.copy(
                activeMicroBreak = ActiveMicroBreakState(
                    type = type,
                    totalSeconds = type.durationSeconds,
                    remainingSeconds = type.durationSeconds,
                    isPaused = false,
                    awaitingReturnFeedback = false
                ),
                returnFeedbackBanner = null
            )
        }
        runMicroBreakTicker()
    }

    private fun runMicroBreakTicker() {
        microBreakJob?.cancel()
        microBreakJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var finished = false
                transientState.update { state ->
                    val current = state.activeMicroBreak ?: return@update state
                    if (current.isPaused || current.awaitingReturnFeedback) return@update state
                    val next = (current.remainingSeconds - 1).coerceAtLeast(0)
                    if (next == 0) {
                        finished = true
                        state.copy(
                            activeMicroBreak = current.copy(
                                remainingSeconds = 0,
                                awaitingReturnFeedback = true
                            )
                        )
                    } else {
                        state.copy(activeMicroBreak = current.copy(remainingSeconds = next))
                    }
                }
                if (finished) break
            }
        }
    }

    fun toggleMicroBreakPause() {
        val active = transientState.value.activeMicroBreak ?: return
        transientState.update {
            it.copy(activeMicroBreak = active.copy(isPaused = !active.isPaused))
        }
    }

    fun finishMicroBreakNow() {
        microBreakJob?.cancel()
        val active = transientState.value.activeMicroBreak ?: return
        transientState.update {
            it.copy(activeMicroBreak = active.copy(awaitingReturnFeedback = true))
        }
    }

    fun cancelMicroBreak() {
        microBreakJob?.cancel()
        transientState.update { it.copy(activeMicroBreak = null) }
    }

    fun submitMicroBreakReturnEase(ease: ReturnEase) {
        val active = transientState.value.activeMicroBreak ?: return
        val breakType = active.type
        val slot = transientState.value.selectedTimeSlot
        val name = uiState.value.petName
        viewModelScope.launch {
            val newBadges = repository.recordMicroBreak(
                timeSlot = slot,
                breakType = breakType,
                durationSeconds = breakType.durationSeconds,
                returnEase = ease
            )
            val feedback = when (ease) {
                ReturnEase.EASY -> ReturnFeedbackBanner(
                    message = "$name sevindi! ${breakType.shortLabel} molası sana çok iyi geldi. Bu tatlı ivmeyle devam edebilirsin!",
                    suggestGentleMode = false
                )
                ReturnEase.MEDIUM -> ReturnFeedbackBanner(
                    message = "$name diyor ki: Gayet doğal! Birkaç derin nefes daha alıp sıradaki küçük adımla başlayabilirsin.",
                    suggestGentleMode = false
                )
                ReturnEase.HARD -> ReturnFeedbackBanner(
                    message = "$name seni anlıyor: Geri dönmek zor geldiyse kendini hiç zorlama. Bir sonraki blok için 15 dakikalık Yumuşak Moda geçelim mi?",
                    suggestGentleMode = true
                )
            }
            val badgeNote = if (newBadges.isNotEmpty()) {
                " Yeni rozet: ${newBadges.joinToString { "${it.emoji} ${it.trTitle}" }}!"
            } else ""
            transientState.update {
                it.copy(
                    activeMicroBreak = null,
                    returnFeedbackBanner = feedback,
                    lumiSpeech = feedback.message,
                    snackbarMessage = "Mikro mola kaydedildi (${ease.emoji} ${ease.trLabel}).$badgeNote"
                )
            }
        }
    }

    fun setTaskFilter(filter: TaskFilter) {
        transientState.update { it.copy(taskFilter = filter) }
    }

    fun addMiniTask(title: String) {
        viewModelScope.launch {
            repository.addMiniTask(title)
        }
    }

    fun toggleMiniTask(id: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleMiniTask(id, completed)
        }
    }

    fun editMiniTask(id: Long, newTitle: String) {
        viewModelScope.launch {
            repository.editMiniTask(id, newTitle)
        }
    }

    fun deleteMiniTask(id: Long) {
        viewModelScope.launch {
            repository.deleteMiniTask(id)
        }
    }

    fun clearCompletedMiniTasks() {
        viewModelScope.launch {
            repository.clearCompletedMiniTasks()
        }
    }

    fun showSnackbar(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
    }

    private fun defaultGreetingFor(
        slot: TimeSlot,
        mood: LumiMood,
        hunger: Int,
        name: String,
        animal: MascotAnimal
    ): String {
        if (hunger <= 25) {
            return "${animal.emoji} $name biraz acıktı... Bir odak bloğu ya da taze bambu beni hemen canlandırır!"
        }
        return when (mood) {
            LumiMood.CELEBRATE -> "Muhteşem bir akış yakaladın! $name seninle gurur duyuyor."
            LumiMood.GENTLE -> "Yumuşak moddayız; bugün küçük ve şefkatli adımlar fazlasıyla yeterli."
            LumiMood.FOCUSED -> "Sakin ve net bir odak zamanı! $name yanında bekliyor."
            else -> when (slot) {
                TimeSlot.MORNING -> "Günaydın! $name ile güne yargılamadan, senin ritmine uygun nazik bir adımla başlayalım."
                TimeSlot.AFTERNOON -> "İyi öğleden sonralar! Ekran yorgunluğunu 20-20-20 molalarıyla hafifletelim."
                TimeSlot.EVENING -> "İyi akşamlar! Günün bu saatinde zihnine en uygun tempoyu birlikte seçelim."
                TimeSlot.NIGHT -> "İyi geceler! Zihnini yormadan sakin ve yumuşak bir kapanış yapalım."
            }
        }
    }
}
