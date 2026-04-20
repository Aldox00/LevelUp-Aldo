package com.example.levelup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.levelup.data.Achievement
import com.example.levelup.data.AppDatabase
import com.example.levelup.data.Challenge
import com.example.levelup.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val userDao = database.userDao()
    private val challengeDao = database.challengeDao()
    private val achievementDao = database.achievementDao()

    private val _achievementNotifications = MutableSharedFlow<String>()
    val achievementNotifications = _achievementNotifications.asSharedFlow()

    val user: Flow<User?> = userDao.getUser()
    val challenges: Flow<List<Challenge>> = challengeDao.getAllChallenges()
    val achievements: Flow<List<Achievement>> = achievementDao.getAllAchievements()

    val pendingChallenges: Flow<List<Challenge>> = challengeDao.getAllChallenges()
        .map { list -> list.filter { !it.isCompleted } }

    val completedChallenges: Flow<List<Challenge>> = challengeDao.getAllChallenges()
        .map { list -> list.filter { it.isCompleted } }

    val topXpChallenges: Flow<List<Pair<String, Int>>> = challengeDao.getAllChallenges()
        .map { list ->
            list.filter { it.isCompleted }
                .groupBy { it.title }
                .mapValues { entry -> entry.value.sumOf { it.xpReward } }
                .toList()
                .sortedByDescending { it.second }
                .take(3)
        }

    init {
        seedAchievements()
    }

    private fun seedAchievements() {
        viewModelScope.launch(Dispatchers.IO) {
            // USAMOS EL CONTEO DIRECTO: Si ya hay 12 o más, no hacemos nada.
            // Esto evita que el Flow vacío nos engañe.
            val count = achievementDao.getAchievementCount()
            if (count >= 12) return@launch

            val initialAchievements = listOf(
                Achievement(title = "Novato", description = "Alcanza el nivel 2", iconName = "star", unlockThreshold = 2, type = "LEVEL"),
                Achievement(title = "Guerrero", description = "Alcanza el nivel 5", iconName = "shield", unlockThreshold = 5, type = "LEVEL"),
                Achievement(title = "Leyenda", description = "Alcanza el nivel 10", iconName = "military_tech", unlockThreshold = 10, type = "LEVEL"),
                Achievement(title = "Primer Paso", description = "Completa tu primera misión", iconName = "done", unlockThreshold = 1, type = "MISSIONS"),
                Achievement(title = "Constante", description = "Completa 5 misiones", iconName = "bolt", unlockThreshold = 5, type = "MISSIONS"),
                Achievement(title = "Imparable", description = "Completa 10 misiones", iconName = "workspace_premium", unlockThreshold = 10, type = "MISSIONS"),
                Achievement(title = "Velocidad de la Luz", description = "Completa una misión de Ruta", iconName = "speed", unlockThreshold = 1, type = "MODE_RUTA"),
                Achievement(title = "Modo Reposo: ON", description = "Completa una misión de Sueño", iconName = "bedtime", unlockThreshold = 1, type = "MODE_SUENO"),
                Achievement(title = "Intelecto Superior", description = "Completa una misión Normal", iconName = "psychology", unlockThreshold = 1, type = "MODE_NORMAL"),
                Achievement(title = "Héroe de Élite", description = "Completa una misión Difícil", iconName = "workspace_premium", unlockThreshold = 1, type = "DIFFICULTY_HARD"),
                Achievement(title = "Hacker Madrugador", description = "Despierta antes de las 6:30 AM", iconName = "wb_sunny", unlockThreshold = 1, type = "EARLY_BIRD"),
                Achievement(title = "Perfeccionista", description = "Completa los 3 tipos de misiones", iconName = "auto_awesome", unlockThreshold = 3, type = "ALL_MODES")
            )

            // Insertamos la lista limpia
            achievementDao.insertAchievements(initialAchievements)
        }
    }

    fun completeChallenge(challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            challengeDao.markAsCompleted(challenge.id, true, now)
            gainExperience(challenge.xpReward)

            checkMissionAchievements()
            checkSpecialAchievements(challenge)
        }
    }

    private suspend fun checkSpecialAchievements(challenge: Challenge) {
        val typeToCheck = when (challenge.mode) {
            "Ruta" -> "MODE_RUTA"
            "Sueño" -> "MODE_SUENO"
            "Normal" -> "MODE_NORMAL"
            else -> null
        }
        typeToCheck?.let { type ->
            achievementDao.getLockedAchievementsByType(type).forEach { ach ->
                achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
            }
        }

        if (challenge.mode == "Sueño" && challenge.endTimeStr != null) {
            try {
                val parts = challenge.endTimeStr.split(":")
                val hour = parts[0].toInt()
                val min = parts[1].toInt()
                if (hour < 6 || (hour == 6 && min <= 30)) {
                    achievementDao.getLockedAchievementsByType("EARLY_BIRD").forEach { ach ->
                        achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                        _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
                    }
                }
            } catch (e: Exception) {}
        }

        val allCompleted = challengeDao.getAllChallenges().firstOrNull()?.filter { it.isCompleted } ?: emptyList()
        val uniqueModes = allCompleted.map { it.mode }.distinct().size
        if (uniqueModes >= 3) {
            achievementDao.getLockedAchievementsByType("ALL_MODES").forEach { ach ->
                achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
            }
        }

        if (challenge.difficulty == "Difícil") {
            achievementDao.getLockedAchievementsByType("DIFFICULTY_HARD").forEach { ach ->
                achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
            }
        }
    }

    fun startChallenge(challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            challengeDao.updateChallenge(challenge.copy(isStarted = true))
        }
    }

    private suspend fun checkMissionAchievements() {
        val completedCount = challengeDao.getAllChallenges().firstOrNull()?.count { it.isCompleted } ?: 0
        val lockedAchievements = achievementDao.getLockedAchievementsByType("MISSIONS")
        lockedAchievements.forEach { ach ->
            if (completedCount >= ach.unlockThreshold) {
                achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
            }
        }
    }

    private suspend fun checkLevelAchievements(level: Int) {
        val lockedAchievements = achievementDao.getLockedAchievementsByType("LEVEL")
        lockedAchievements.forEach { ach ->
            if (level >= ach.unlockThreshold) {
                achievementDao.updateAchievement(ach.copy(isUnlocked = true))
                _achievementNotifications.emit("¡Logro desbloqueado: ${ach.title}!")
            }
        }
    }

    fun deleteChallenge(challenge: Challenge) {
        viewModelScope.launch(Dispatchers.IO) {
            challengeDao.deleteChallenge(challenge)
        }
    }

    fun updateChallengeProgress(challengeId: Int, newProgress: Float) {
        viewModelScope.launch(Dispatchers.IO) {
            val challengesList = challengeDao.getAllChallenges().firstOrNull() ?: return@launch
            val challenge = challengesList.find { it.id == challengeId } ?: return@launch
            val updatedChallenge = challenge.copy(currentProgress = newProgress)
            challengeDao.updateChallenge(updatedChallenge)
            if (newProgress >= challenge.goalProgress && !challenge.isCompleted) {
                completeChallenge(updatedChallenge)
            }
        }
    }

    fun addStepsToActiveChallenges(steps: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val challengesList = challengeDao.getAllChallenges().firstOrNull() ?: return@launch
            challengesList.forEach { challenge ->
                if (challenge.isStarted && !challenge.isCompleted &&
                    (challenge.unitLabel.lowercase() == "pasos" || challenge.unitLabel.lowercase() == "km" || challenge.unitLabel.lowercase() == "m")) {
                    val stepIncrement = when(challenge.unitLabel.lowercase()) {
                        "km" -> steps * 0.00075f
                        "m" -> steps * 0.75f
                        else -> steps.toFloat()
                    }
                    val newProgress = challenge.currentProgress + stepIncrement
                    updateChallengeProgress(challenge.id, newProgress)
                }
            }
        }
    }

    fun gainExperience(points: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentUser = userDao.getUser().firstOrNull() ?: return@launch
            val newXp = currentUser.xp + points
            val newLevel = (sqrt(newXp.toDouble()) / 10.0).toInt().coerceAtLeast(1)
            var newCoins = currentUser.coins
            if (newLevel > currentUser.level) {
                newCoins += (newLevel - currentUser.level) * 10
                checkLevelAchievements(newLevel)
            }
            userDao.updateUser(currentUser.copy(xp = newXp, level = newLevel, coins = newCoins))
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch(Dispatchers.IO) {
            userDao.updateUser(user)
        }
    }
}