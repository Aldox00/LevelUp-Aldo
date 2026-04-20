package com.example.levelup.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges_table")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val xpReward: Int,
    val isCompleted: Boolean = false,
    val category: String,
    val durationValue: Int,
    val durationUnit: String,
    val difficulty: String,
    val mode: String = "Normal",
    val isNumeric: Boolean = false,
    var currentProgress: Float = 0f,
    val goalProgress: Float = 0f,
    val unitLabel: String = "",
    val startTimeStr: String? = null,
    val endTimeStr: String? = null,
    val creationTimestamp: Long = System.currentTimeMillis(),
    val isStarted: Boolean = false,
    val completionDate: Long? = null // Nueva: Para estadísticas de Unidad 4
)
