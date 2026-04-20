package com.example.levelup.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val name: String,
    val age: Int,
    val gender: String,
    val email: String,
    val phone: String,
    var xp: Int = 0,
    var level: Int = 1,
    var coins: Int = 0
)