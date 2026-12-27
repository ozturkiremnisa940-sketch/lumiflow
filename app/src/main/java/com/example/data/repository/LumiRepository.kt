package com.example.data.repository

import com.example.data.local.CheckInEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.LumiDao
import com.example.data.local.LumiStateEntity
import com.example.data.local.MicroBreakEntity
import com.example.data.local.MiniTaskEntity
import com.example.data.local.UnlockedBadgeEntity
import com.example.model.BadgeProgress
import com.example.model.BadgeType
import com.example.model.DailySummary
import com.example.model.DateUtils
import com.example.model.FoodType
import com.example.model.LumiMood
import com.example.model.MicroBreakType
import com.example.model.ReturnEase
import com.example.model.RewardResult
import com.example.model.RhythmMode
import com.example.model.TimeSlot
import com.example.model.WeeklyDayRow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class LumiRepository(private val dao: LumiDao) {

    val lumiState: Flow<LumiStateEntity> = dao.observeLumiState().map { it ?: LumiStateEntity() }
    val checkIns: Flow<List<CheckInEntity>> = dao.observeAllCheckIns()
    val focusSessions: Flow<List<FocusSessionEntity>> = dao.observeAllFocusSessions()
    val microBreaks: Flow<List<MicroBreakEntity>> = dao.observeAllMicroBreaks()
    val miniTasks: Flow<List<MiniTaskEntity>> = dao.observeMiniTasks()
    val unlockedBadges: Flow<List<UnlockedBadgeEntity>> = dao.observeUnlockedBadges()

    suspend fun ensureInitialized() {
        val existing = dao.getLumiStateOnce()
        val now = System.currentTimeMillis()
        if (existing == null) {
            dao.upsertLumiState(LumiStateEntity(lastUpdatedMillis = now))
        } else {
            // Gentle hunger drift over long idle gaps (never harsh)
            val hoursPassed = ((now - existing.lastUpdatedMillis) / (1000L * 60L * 60L)).toInt()
            if (hoursPassed >= 3) {
                val hungerDrop = (hoursPassed * 3).coerceAtMost(28)
                val happinessDrop = (hoursPassed * 2).coerceAtMost(18)
                val newHunger = (existing.hunger - hungerDrop).coerceAtLeast(15)
                val newHappiness = (existing.happiness - happinessDrop).coerceAtLeast(25)
                val newMood = when {
                    newHunger <= 20 -> LumiMood.ANGRY
                    newHunger <= 35 -> LumiMood.SAD
                    else -> LumiMood.fromName(existing.mood)
                }
                dao.upsertLumiState(
                    existing.copy(
                        hunger = newHunger,
                        happiness = newHappiness,
                        mood = newMood.name,
                        lastUpdatedMillis = now
                    )
                )
            }
        }
        if (dao.getMiniTaskCount() == 0) {
            dao.insertMiniTask(MiniTaskEntity(title = "Günün en önemli odak bloğunu planla"))
            dao.insertMiniTask(MiniTaskEntity(title = "20-20-20 göz molalarını uygula"))
        }
    }

    suspend fun setLumiMood(mood: LumiMood) {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        dao.upsertLumiState(current.copy(mood = mood.name, lastUpdatedMillis = System.currentTimeMillis()))
    }

    suspend fun selectAnimal(animal: com.example.model.MascotAnimal) {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        dao.upsertLumiState(
            current.copy(
                animalType = animal.name,
                mood = LumiMood.HAPPY.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updatePetName(rawName: String): String {
        val cleaned = rawName.trim().take(20).ifEmpty { "Lumi" }
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        dao.upsertLumiState(
            current.copy(
                petName = cleaned,
                mood = LumiMood.HAPPY.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return cleaned
    }

    suspend fun updateDailyGoalMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(30, 960) // 0.5h - 16h
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        dao.upsertLumiState(
            current.copy(
                dailyGoalMinutes = clamped,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun selectHomeTheme(theme: com.example.model.MascotHomeTheme) {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        dao.upsertLumiState(
            current.copy(
                homeTheme = theme.name,
                mood = LumiMood.HAPPY.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleHomeDecorItem(item: com.example.model.HomeDecorItem) {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val set = com.example.model.HomeDecorItem.parseSet(current.homeDecorCsv).toMutableSet()
        if (item in set) set.remove(item) else set.add(item)
        dao.upsertLumiState(
            current.copy(
                homeDecorCsv = com.example.model.HomeDecorItem.toCsv(set),
                happiness = (current.happiness + 2).coerceAtMost(100),
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun catchPlayStar(): Boolean {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val (newLevel, newXp, leveledUp) = applyXp(current.level, current.xp, 5)
        dao.upsertLumiState(
            current.copy(
                level = newLevel,
                xp = newXp,
                happiness = (current.happiness + 4).coerceAtMost(100),
                mood = if (leveledUp) LumiMood.CELEBRATE.name else LumiMood.HAPPY.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return leveledUp
    }

    suspend fun petLumi(): LumiStateEntity {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val updated = current.copy(
            happiness = (current.happiness + 5).coerceAtMost(100),
            mood = if (current.hunger < 25) LumiMood.SAD.name else LumiMood.HAPPY.name,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        dao.upsertLumiState(updated)
        return updated
    }

    suspend fun playWithLumi(): LumiStateEntity {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val updated = current.copy(
            happiness = (current.happiness + 8).coerceAtMost(100),
            mood = LumiMood.CELEBRATE.name,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        dao.upsertLumiState(updated)
        return updated
    }

    suspend fun feedLumi(foodType: FoodType): Pair<Boolean, Boolean> {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val hasItem = when (foodType) {
            FoodType.BAMBOO -> current.bambooCount > 0
            FoodType.APPLE -> current.appleCount > 0
            FoodType.GOLDEN_STRAWBERRY -> current.strawberryCount > 0
        }
        if (!hasItem) return false to false

        val (newLevel, newXp, leveledUp) = applyXp(current.level, current.xp, foodType.xpGain)
        val updated = current.copy(
            level = newLevel,
            xp = newXp,
            hunger = (current.hunger + foodType.hungerGain).coerceAtMost(100),
            happiness = (current.happiness + foodType.happinessGain).coerceAtMost(100),
            mood = if (leveledUp) LumiMood.CELEBRATE.name else LumiMood.EATING.name,
            bambooCount = if (foodType == FoodType.BAMBOO) current.bambooCount - 1 else current.bambooCount,
            appleCount = if (foodType == FoodType.APPLE) current.appleCount - 1 else current.appleCount,
            strawberryCount = if (foodType == FoodType.GOLDEN_STRAWBERRY) current.strawberryCount - 1 else current.strawberryCount,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        dao.upsertLumiState(updated)
        return true to leveledUp
    }

    suspend fun recordCheckIn(
        timeSlot: TimeSlot,
        energy: Int,
        focus: Int
    ): Pair<RhythmMode, List<BadgeType>> {
        val mode = RhythmMode.recommend(energy, focus)
        val entity = CheckInEntity(
            dateKey = DateUtils.todayKey(),
            timeSlot = timeSlot.name,
            energy = energy.coerceIn(1, 5),
            focus = focus.coerceIn(1, 5),
            recommendedMode = mode.name
        )
        dao.insertCheckIn(entity)

        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val mood = when (mode) {
            RhythmMode.GENTLE -> LumiMood.GENTLE
            RhythmMode.DEEP_FLOW -> LumiMood.FOCUSED
            RhythmMode.BALANCED -> LumiMood.CALM
        }
        dao.upsertLumiState(
            current.copy(
                mood = mood.name,
                happiness = (current.happiness + 3).coerceAtMost(100),
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )

        val newBadges = evaluateAndUnlockBadges()
        return mode to newBadges
    }

    suspend fun completeFocusSession(
        timeSlot: TimeSlot,
        rhythmMode: RhythmMode,
        goalText: String,
        focusMinutes: Int,
        sessionEyeRests: Int
    ): RewardResult {
        val safeMinutes = focusMinutes.coerceAtLeast(1)
        val bambooGained = (if (safeMinutes >= 5) 1 else 0) + (if (safeMinutes >= 45) 1 else 0)
        val appleGained = if (safeMinutes >= 25) 1 else 0
        val strawberryGained = if (safeMinutes >= 45) 1 else 0
        val xpGained = maxOf(5, safeMinutes) + (sessionEyeRests * 5)

        dao.insertFocusSession(
            FocusSessionEntity(
                dateKey = DateUtils.todayKey(),
                timeSlot = timeSlot.name,
                rhythmMode = rhythmMode.name,
                goalText = goalText.trim(),
                focusMinutes = safeMinutes,
                eyeRestCount = sessionEyeRests,
                xpEarned = xpGained
            )
        )

        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val (newLevel, newXp, leveledUp) = applyXp(current.level, current.xp, xpGained)
        val hungerSpend = (safeMinutes / 10).coerceAtMost(8)
        dao.upsertLumiState(
            current.copy(
                level = newLevel,
                xp = newXp,
                hunger = (current.hunger - hungerSpend).coerceAtLeast(10),
                happiness = (current.happiness + 10).coerceAtMost(100),
                mood = if (leveledUp || safeMinutes >= 25) LumiMood.CELEBRATE.name else LumiMood.HAPPY.name,
                bambooCount = current.bambooCount + bambooGained,
                appleCount = current.appleCount + appleGained,
                strawberryCount = current.strawberryCount + strawberryGained,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )

        val newlyUnlocked = evaluateAndUnlockBadges()
        return RewardResult(
            xpGained = xpGained,
            bambooGained = bambooGained,
            appleGained = appleGained,
            strawberryGained = strawberryGained,
            leveledUp = leveledUp,
            newLevel = newLevel,
            newlyUnlockedBadges = newlyUnlocked
        )
    }

    suspend fun recordQuickEyeRest(
        grantStandaloneXp: Boolean
    ): List<BadgeType> {
        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val (newLevel, newXp, leveledUp) = if (grantStandaloneXp) {
            applyXp(current.level, current.xp, 5)
        } else {
            Triple(current.level, current.xp, false)
        }
        dao.upsertLumiState(
            current.copy(
                level = newLevel,
                xp = newXp,
                eyeRest2020Count = current.eyeRest2020Count + 1,
                happiness = (current.happiness + 4).coerceAtMost(100),
                mood = if (leveledUp) LumiMood.CELEBRATE.name else LumiMood.GENTLE.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return evaluateAndUnlockBadges()
    }

    suspend fun recordMicroBreak(
        timeSlot: TimeSlot,
        breakType: MicroBreakType,
        durationSeconds: Int,
        returnEase: ReturnEase
    ): List<BadgeType> {
        dao.insertMicroBreak(
            MicroBreakEntity(
                dateKey = DateUtils.todayKey(),
                timeSlot = timeSlot.name,
                breakType = breakType.name,
                durationSeconds = durationSeconds,
                returnEase = returnEase.name
            )
        )

        val current = dao.getLumiStateOnce() ?: LumiStateEntity()
        val eyeIncrement = if (breakType == MicroBreakType.EYE_REST) 1 else 0
        val xpBonus = if (breakType == MicroBreakType.EYE_REST) 10 else 5
        val (newLevel, newXp, leveledUp) = applyXp(current.level, current.xp, xpBonus)
        val mood = when {
            leveledUp -> LumiMood.CELEBRATE
            returnEase == ReturnEase.HARD -> LumiMood.GENTLE
            returnEase == ReturnEase.EASY -> LumiMood.HAPPY
            else -> LumiMood.CALM
        }
        dao.upsertLumiState(
            current.copy(
                level = newLevel,
                xp = newXp,
                happiness = (current.happiness + 6).coerceAtMost(100),
                eyeRest2020Count = current.eyeRest2020Count + eyeIncrement,
                mood = mood.name,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
        return evaluateAndUnlockBadges()
    }

    suspend fun addMiniTask(title: String, isGentlePreset: Boolean = false) {
        val trimmed = title.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertMiniTask(MiniTaskEntity(title = trimmed, isGentlePreset = isGentlePreset))
        }
    }

    suspend fun toggleMiniTask(id: Long, completed: Boolean) {
        dao.setMiniTaskCompleted(id, completed)
    }

    suspend fun editMiniTask(id: Long, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isNotEmpty()) {
            dao.updateMiniTaskTitle(id, trimmed)
        }
    }

    suspend fun deleteMiniTask(id: Long) {
        dao.deleteMiniTask(id)
    }

    suspend fun clearCompletedMiniTasks() {
        dao.clearCompletedMiniTasks()
    }

    suspend fun evaluateAndUnlockBadges(): List<BadgeType> {
        val state = dao.getLumiStateOnce() ?: LumiStateEntity()
        val checkInsList = dao.getAllCheckInsOnce()
        val sessionsList = dao.getAllFocusSessionsOnce()
        val breaksList = dao.getAllMicroBreaksOnce()
        val alreadyUnlocked = dao.getUnlockedBadgesOnce().map { it.badgeKey }.toSet()

        val progressList = computeBadgeProgress(
            lumiState = state,
            checkIns = checkInsList,
            sessions = sessionsList,
            breaks = breaksList,
            unlockedMap = alreadyUnlocked.associateWith { System.currentTimeMillis() }
        )

        val newlyUnlocked = mutableListOf<BadgeType>()
        for (progress in progressList) {
            if (progress.current >= progress.target && progress.type.name !in alreadyUnlocked) {
                dao.insertUnlockedBadge(UnlockedBadgeEntity(badgeKey = progress.type.name))
                newlyUnlocked.add(progress.type)
            }
        }
        return newlyUnlocked
    }

    private fun applyXp(level: Int, xp: Int, gain: Int): Triple<Int, Int, Boolean> {
        var curLevel = level.coerceAtLeast(1)
        var curXp = xp + gain
        var leveledUp = false
        while (curXp >= curLevel * 100) {
            curXp -= curLevel * 100
            curLevel += 1
            leveledUp = true
        }
        return Triple(curLevel, curXp, leveledUp)
    }

    companion object {
        fun computeDailySummary(
            todayKey: String,
            checkIns: List<CheckInEntity>,
            sessions: List<FocusSessionEntity>,
            breaks: List<MicroBreakEntity>
        ): DailySummary {
            val todayCheckIns = checkIns.filter { it.dateKey == todayKey }
            val todaySessions = sessions.filter { it.dateKey == todayKey }
            val todayBreaks = breaks.filter { it.dateKey == todayKey }

            val sessionEyeRests = todaySessions.sumOf { it.eyeRestCount }
            val breakEyeRests = todayBreaks.count { it.breakType == MicroBreakType.EYE_REST.name }

            val avgEnergy = if (todayCheckIns.isNotEmpty()) {
                todayCheckIns.map { it.energy }.average().toFloat()
            } else null
            val avgFocus = if (todayCheckIns.isNotEmpty()) {
                todayCheckIns.map { it.focus }.average().toFloat()
            } else null

            return DailySummary(
                focusMinutes = todaySessions.sumOf { it.focusMinutes },
                completedSessions = todaySessions.size,
                eyeRestCount = sessionEyeRests + breakEyeRests,
                avgEnergy = avgEnergy,
                avgFocus = avgFocus,
                microBreakCount = todayBreaks.size
            )
        }

        fun computeWeeklyRows(
            checkIns: List<CheckInEntity>,
            sessions: List<FocusSessionEntity>,
            breaks: List<MicroBreakEntity>
        ): List<WeeklyDayRow> {
            return DateUtils.lastSevenDays().map { (dateKey, displayDate, names) ->
                val dayCheckIns = checkIns.filter { it.dateKey == dateKey }
                val daySessions = sessions.filter { it.dateKey == dateKey }
                val dayBreaks = breaks.filter { it.dateKey == dateKey }

                val allSlots = daySessions.map { it.timeSlot } +
                    dayCheckIns.map { it.timeSlot } +
                    dayBreaks.map { it.timeSlot }
                val dominantSlotName = allSlots
                    .groupingBy { it }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key
                    ?.let { TimeSlot.fromName(it).trLabel }
                    ?: "—"

                val avgEnergy = if (dayCheckIns.isNotEmpty()) {
                    dayCheckIns.map { it.energy }.average().toFloat()
                } else null
                val avgFocus = if (dayCheckIns.isNotEmpty()) {
                    dayCheckIns.map { it.focus }.average().toFloat()
                } else null

                val eyeRests = daySessions.sumOf { it.eyeRestCount } +
                    dayBreaks.count { it.breakType == MicroBreakType.EYE_REST.name }

                WeeklyDayRow(
                    dateKey = dateKey,
                    displayDate = displayDate,
                    dayName = names.first,
                    shortDayName = names.second,
                    dominantTimeSlot = dominantSlotName,
                    sessionCount = daySessions.size,
                    focusMinutes = daySessions.sumOf { it.focusMinutes },
                    avgEnergy = avgEnergy,
                    avgFocus = avgFocus,
                    eyeRestCount = eyeRests,
                    microBreakCount = dayBreaks.size
                )
            }
        }

        fun generateWeeklyInsight(
            checkIns: List<CheckInEntity>,
            sessions: List<FocusSessionEntity>,
            breaks: List<MicroBreakEntity>
        ): String {
            val last7Keys = DateUtils.lastSevenDays().map { it.first }.toSet()
            val recentCheckIns = checkIns.filter { it.dateKey in last7Keys }
            val recentSessions = sessions.filter { it.dateKey in last7Keys }
            val recentBreaks = breaks.filter { it.dateKey in last7Keys }

            if (recentCheckIns.isEmpty() && recentSessions.isEmpty() && recentBreaks.isEmpty()) {
                return "Henüz bu hafta için yeterli ritim verisi yok. İlk check-in ve odak bloğundan sonra sana en iyi gelen saat dilimini ve molayı burada paylaşacağım!"
            }

            // Determine peak focus time slot from sessions (total minutes) or check-ins (avg focus)
            val bestSlotFromSessions = recentSessions
                .groupBy { it.timeSlot }
                .mapValues { entry -> entry.value.sumOf { it.focusMinutes } }
                .maxByOrNull { it.value }
                ?.key

            val bestSlotFromCheckIns = recentCheckIns
                .groupBy { it.timeSlot }
                .mapValues { entry -> entry.value.map { it.focus }.average() }
                .maxByOrNull { it.value }
                ?.key

            val bestSlotLabel = (bestSlotFromSessions ?: bestSlotFromCheckIns)
                ?.let { TimeSlot.fromName(it).trLabel }

            // Determine best micro break (highest "Kolay" return rate, tie-break by count)
            val bestBreakLabel = recentBreaks
                .groupBy { it.breakType }
                .maxByOrNull { (_, list) ->
                    val easyScore = list.count { it.returnEase == ReturnEase.EASY.name } * 3 +
                        list.count { it.returnEase == ReturnEase.MEDIUM.name }
                    easyScore
                }
                ?.key
                ?.let { MicroBreakType.fromName(it).trTitle }

            return when {
                bestSlotLabel != null && bestBreakLabel != null ->
                    "En yüksek odağını $bestSlotLabel saat diliminde yakalıyorsun, sana en iyi gelen mola $bestBreakLabel."
                bestSlotLabel != null ->
                    "En yüksek odağını $bestSlotLabel saat diliminde yakalıyorsun! Birkaç mikro mola denedikçe sana en iyi gelen molayı da keşfedeceğim."
                bestBreakLabel != null ->
                    "Sana en iyi gelen mola $bestBreakLabel görünüyor. Bir odak oturumu tamamladığında en verimli saat dilimini de hesaplayacağım."
                else ->
                    "Harika bir başlangıç yaptın! Birkaç check-in ve mola kaydıyla kişisel ritim haritan netleşecek."
            }
        }

        fun computeBadgeProgress(
            lumiState: LumiStateEntity,
            checkIns: List<CheckInEntity>,
            sessions: List<FocusSessionEntity>,
            breaks: List<MicroBreakEntity>,
            unlockedMap: Map<String, Long>
        ): List<BadgeProgress> {
            val last7Keys = DateUtils.lastSevenDays().map { it.first }.toSet()

            val firstFocusCount = sessions.size.coerceAtMost(1)
            val totalEyeRests = maxOf(
                lumiState.eyeRest2020Count,
                sessions.sumOf { it.eyeRestCount } + breaks.count { it.breakType == MicroBreakType.EYE_REST.name }
            )
            val eveningGentleCount = if (
                checkIns.any {
                    it.timeSlot == TimeSlot.EVENING.name &&
                        it.recommendedMode == RhythmMode.GENTLE.name
                } || sessions.any {
                    it.timeSlot == TimeSlot.EVENING.name &&
                        it.rhythmMode == RhythmMode.GENTLE.name
                }
            ) 1 else 0

            val activeDaysLast7 = (
                sessions.map { it.dateKey } + breaks.map { it.dateKey }
                ).filter { it in last7Keys }.toSet().size

            val easyReturnCount = breaks.count { it.returnEase == ReturnEase.EASY.name }

            fun build(type: BadgeType, current: Int): BadgeProgress {
                val unlockedAt = unlockedMap[type.name]
                val isUnlocked = unlockedAt != null || current >= type.targetCount
                return BadgeProgress(
                    type = type,
                    current = current.coerceAtMost(type.targetCount),
                    target = type.targetCount,
                    isUnlocked = isUnlocked,
                    unlockedAt = unlockedAt
                )
            }

            return listOf(
                build(BadgeType.FIRST_FOCUS, firstFocusCount),
                build(BadgeType.EYE_HERO, totalEyeRests),
                build(BadgeType.EVENING_BALANCER, eveningGentleCount),
                build(BadgeType.WEEKLY_STREAK, activeDaysLast7),
                build(BadgeType.BREAK_MASTER, easyReturnCount)
            )
        }

        fun buildWeeklyCsv(rows: List<WeeklyDayRow>, insight: String): String {
            val sb = StringBuilder()
            sb.appendLine("Tarih,Gün,Saat Dilimi,Oturum Sayısı,Odak Dakikası,Ort. Enerji,Ort. Odak,20-20-20 Göz Molası,Mikro Mola")
            for (row in rows) {
                val energyStr = row.avgEnergy?.let { String.format(Locale.US, "%.1f", it) } ?: "-"
                val focusStr = row.avgFocus?.let { String.format(Locale.US, "%.1f", it) } ?: "-"
                sb.appendLine(
                    "${row.dateKey},${row.dayName},${row.dominantTimeSlot},${row.sessionCount},${row.focusMinutes},$energyStr,$focusStr,${row.eyeRestCount},${row.microBreakCount}"
                )
            }
            sb.appendLine()
            sb.appendLine("Lumi Haftalık İçgörüsü,\"${insight.replace("\"", "\"\"")}\"")
            return sb.toString()
        }
    }
}
