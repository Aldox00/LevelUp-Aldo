package com.example.levelup.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges_table")
    fun getAllChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges_table WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: Int): Challenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge)

    @Update
    suspend fun updateChallenge(challenge: Challenge)

    @Delete
    suspend fun deleteChallenge(challenge: Challenge)

    @Query("UPDATE challenges_table SET isCompleted = :completed, completionDate = :date WHERE id = :challengeId")
    suspend fun markAsCompleted(challengeId: Int, completed: Boolean, date: Long?)
}
