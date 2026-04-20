package com.example.levelup.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements_table")
    fun getAllAchievements(): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements_table")
    suspend fun getAllAchievementsList(): List<Achievement>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<Achievement>)

    @Update
    suspend fun updateAchievement(achievement: Achievement)

    @Query("SELECT COUNT(*) FROM achievements_table")
    suspend fun getAchievementCount(): Int

    @Query("SELECT * FROM achievements_table WHERE type = :type AND isUnlocked = 0")
    suspend fun getLockedAchievementsByType(type: String): List<Achievement>

    @Query("DELETE FROM achievements_table")
    suspend fun deleteAllAchievements()
}