package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LumiDao {
    @Query("SELECT * FROM lumi_state WHERE id = 1")
    fun observeLumiState(): Flow<LumiStateEntity?>

    @Query("SELECT * FROM lumi_state WHERE id = 1")
    suspend fun getLumiStateOnce(): LumiStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLumiState(state: LumiStateEntity)

    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC")
    fun observeAllCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC")
    suspend fun getAllCheckInsOnce(): List<CheckInEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckInEntity)

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    fun observeAllFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    suspend fun getAllFocusSessionsOnce(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity)

    @Query("SELECT * FROM micro_breaks ORDER BY timestamp DESC")
    fun observeAllMicroBreaks(): Flow<List<MicroBreakEntity>>

    @Query("SELECT * FROM micro_breaks ORDER BY timestamp DESC")
    suspend fun getAllMicroBreaksOnce(): List<MicroBreakEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMicroBreak(microBreak: MicroBreakEntity)

    @Query("SELECT * FROM mini_tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeMiniTasks(): Flow<List<MiniTaskEntity>>

    @Query("SELECT COUNT(*) FROM mini_tasks")
    suspend fun getMiniTaskCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMiniTask(task: MiniTaskEntity)

    @Query("UPDATE mini_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setMiniTaskCompleted(id: Long, completed: Boolean)

    @Query("UPDATE mini_tasks SET title = :title WHERE id = :id")
    suspend fun updateMiniTaskTitle(id: Long, title: String)

    @Query("DELETE FROM mini_tasks WHERE id = :id")
    suspend fun deleteMiniTask(id: Long)

    @Query("DELETE FROM mini_tasks WHERE isCompleted = 1")
    suspend fun clearCompletedMiniTasks()

    @Query("SELECT * FROM unlocked_badges")
    fun observeUnlockedBadges(): Flow<List<UnlockedBadgeEntity>>

    @Query("SELECT * FROM unlocked_badges")
    suspend fun getUnlockedBadgesOnce(): List<UnlockedBadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedBadge(badge: UnlockedBadgeEntity)
}
