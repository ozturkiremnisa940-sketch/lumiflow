package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.LumiMood
import com.example.model.MascotAnimal

@Entity(tableName = "lumi_state")
data class LumiStateEntity(
    @PrimaryKey val id: Int = 1,
    val animalType: String = MascotAnimal.FOX.name,
    val petName: String = "Lumi",
    val homeTheme: String = com.example.model.MascotHomeTheme.LAVENDER_ROOM.name,
    val homeDecorCsv: String = "LAMP,PLANT,CUSHION,FAIRY_LIGHTS",
    val dailyGoalMinutes: Int = 240, // Default 4 hours
    val level: Int = 1,
    val xp: Int = 0,
    val hunger: Int = 65,
    val happiness: Int = 75,
    val mood: String = LumiMood.CALM.name,
    val bambooCount: Int = 2,
    val appleCount: Int = 1,
    val strawberryCount: Int = 0,
    val eyeRest2020Count: Int = 0,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    val xpToNextLevel: Int
        get() = level * 100
}

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val timeSlot: String,
    val energy: Int,
    val focus: Int,
    val recommendedMode: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val timeSlot: String,
    val rhythmMode: String,
    val goalText: String,
    val focusMinutes: Int,
    val eyeRestCount: Int,
    val xpEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "micro_breaks")
data class MicroBreakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val timeSlot: String,
    val breakType: String,
    val durationSeconds: Int,
    val returnEase: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mini_tasks")
data class MiniTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val isGentlePreset: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "unlocked_badges")
data class UnlockedBadgeEntity(
    @PrimaryKey val badgeKey: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
