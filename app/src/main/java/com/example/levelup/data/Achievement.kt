package com.example.levelup.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements_table")
data class Achievement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val iconName: String, // Referencia a un icono o recurso
    val isUnlocked: Boolean = false,
    val unlockThreshold: Int, // Por ejemplo: nivel 5, 10 misiones, etc.
    val type: String // "LEVEL", "MISSIONS", "XP"
)
