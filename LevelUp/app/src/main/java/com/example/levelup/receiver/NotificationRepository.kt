package com.example.levelup.receiver

import androidx.compose.runtime.mutableStateListOf

object NotificationRepository {
    private val _notifications = mutableStateListOf<String>()
    val notifications: List<String> = _notifications

    fun addNotification(notification: String) {
        _notifications.add(0, notification)
    }
}
