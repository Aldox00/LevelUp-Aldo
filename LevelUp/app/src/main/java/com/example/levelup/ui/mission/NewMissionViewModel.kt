package com.example.levelup.ui.mission

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.levelup.data.AppDatabase
import com.example.levelup.data.Challenge
import com.example.levelup.receiver.GeneralReminderReceiver
import com.example.levelup.receiver.SleepAlarmReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

sealed class NewMissionEvent {
    data class OnNameChange(val name: String) : NewMissionEvent()
    data class OnModalityChange(val modality: Modality) : NewMissionEvent()
    data class OnGoalChange(val goal: String) : NewMissionEvent()
    data class OnUnitChange(val unit: String) : NewMissionEvent()
    data class OnStartTimeChange(val time: String) : NewMissionEvent()
    data class OnEndTimeChange(val time: String) : NewMissionEvent()
    object OnStartClick : NewMissionEvent()
}

class NewMissionViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val challengeDao = database.challengeDao()

    private val _uiState = MutableStateFlow(NewMissionUiState())
    val uiState: StateFlow<NewMissionUiState> = _uiState.asStateFlow()

    private var editingMissionId: Int? = null

    fun loadMission(id: Int) {
        editingMissionId = id
        viewModelScope.launch(Dispatchers.IO) {
            val mission = challengeDao.getChallengeById(id)
            mission?.let { m ->
                withContext(Dispatchers.Main) {
                    // 1. Detectamos la modalidad
                    val loadedModality = Modality.entries.find { mode -> mode.title == m.mode } ?: Modality.NORMAL

                    // 2. Obtenemos las unidades correctas para esa modalidad
                    val correctUnits = when (loadedModality) {
                        Modality.NORMAL -> listOf("tareas", "vasos", "páginas", "minutos")
                        Modality.RUTA -> listOf("pasos", "m", "km")
                        Modality.SUENO -> listOf("horas")
                    }

                    // 3. Actualizamos el estado con todo sincronizado
                    _uiState.update { it.copy(
                        name = m.title,
                        modality = loadedModality,
                        units = correctUnits, // <--- ESTO ES LO QUE FALTABA
                        goal = m.goalProgress.toInt().toString(), // Aprovechamos para quitar el .0 si quieres
                        selectedUnit = m.unitLabel,
                        startTime = m.startTimeStr ?: "22:00",
                        endTime = m.endTimeStr ?: "06:00"
                    ) }

                    if (m.mode == "Sueño") calculateSleepDuration()
                    updateDifficulty()
                    validateForm()
                }
            }
        }
    }

    fun onEvent(event: NewMissionEvent) {
        when (event) {
            is NewMissionEvent.OnNameChange -> {
                _uiState.update { it.copy(name = event.name, nameError = if (event.name.isBlank()) "Obligatorio" else null) }
                validateForm()
            }
            is NewMissionEvent.OnModalityChange -> handleModalityChange(event.modality)
            is NewMissionEvent.OnGoalChange -> {
                val goalValue = event.goal.replace(",",".").filter { it.isDigit() || it == '.' }
                _uiState.update { it.copy(goal = goalValue) }
                updateDifficulty()
                validateForm()
            }
            is NewMissionEvent.OnUnitChange -> {
                _uiState.update { it.copy(selectedUnit = event.unit) }
                updateDifficulty()
                validateForm()
            }
            is NewMissionEvent.OnStartTimeChange -> {
                // FORMATO AUTOMÁTICO DE DOS PUNTOS
                val formatted = formatTimeInput(event.time)
                _uiState.update { it.copy(startTime = formatted) }
                calculateSleepDuration()
            }
            is NewMissionEvent.OnEndTimeChange -> {
                // FORMATO AUTOMÁTICO DE DOS PUNTOS
                val formatted = formatTimeInput(event.time)
                _uiState.update { it.copy(endTime = formatted) }
                calculateSleepDuration()
            }
            NewMissionEvent.OnStartClick -> saveMission()
        }
    }

    // FUNCIÓN PARA PONER LOS DOS PUNTOS AUTOMÁTICAMENTE
    private fun formatTimeInput(input: String): String {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.length >= 3 -> "${digits.take(2)}:${digits.drop(2).take(2)}"
            else -> digits
        }
    }

    private fun calculateSleepDuration() {
        try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val start = LocalTime.parse(_uiState.value.startTime, formatter)
            val end = LocalTime.parse(_uiState.value.endTime, formatter)
            var duration = Duration.between(start, end).toMinutes()
            if (duration < 0) duration += 24 * 60
            val h = duration / 60
            val m = duration % 60
            _uiState.update { it.copy(goal = "%.2f".format(duration / 60.0f), sleepDisplay = "${h}h ${m}min", selectedUnit = "horas") }
            updateDifficulty()
            validateForm()
        } catch (e: Exception) { }
    }

    private fun handleModalityChange(modality: Modality) {
        val (units, defaultUnit) = when (modality) {
            Modality.NORMAL -> listOf("tareas", "vasos", "páginas", "minutos") to "tareas"
            Modality.RUTA -> listOf("pasos", "m", "km") to "km"
            Modality.SUENO -> listOf("horas") to "horas"
        }
        _uiState.update { it.copy(modality = modality, units = units, selectedUnit = defaultUnit, goal = "", difficulty = "Fácil") }
        validateForm()
    }

    private fun updateDifficulty() {
        val value = _uiState.value.goal.toFloatOrNull() ?: 0f
        val unit = _uiState.value.selectedUnit.lowercase()
        val diff = when (_uiState.value.modality) {
            Modality.RUTA -> when (unit) {
                "pasos" -> if (value < 5000) "Fácil" else if (value < 10000) "Medio" else "Difícil"
                "m" -> if (value < 1000) "Fácil" else if (value < 5000) "Medio" else "Difícil"
                else -> if (value < 5) "Fácil" else if (value < 15) "Medio" else "Difícil"
            }
            Modality.SUENO -> if (value < 6) "Fácil" else if (value <= 8) "Medio" else "Difícil"
            else -> if (value <= 5) "Fácil" else if (value <= 10) "Medio" else "Difícil"
        }
        _uiState.update { it.copy(difficulty = diff) }
    }

    private fun validateForm() {
        _uiState.update { it.copy(isFormValid = it.name.isNotBlank() && it.goal.isNotBlank()) }
    }

    private fun saveMission() {
        val state = _uiState.value
        val xpReward = when(state.difficulty) { "Medio" -> 100; "Difícil" -> 200; else -> 50 }
        viewModelScope.launch(Dispatchers.IO) {
            val mission = Challenge(
                id = editingMissionId ?: 0,
                title = state.name,
                xpReward = xpReward,
                category = "Misión",
                durationValue = 1,
                durationUnit = state.selectedUnit,
                difficulty = state.difficulty,
                mode = state.modality.title,
                isNumeric = true,
                goalProgress = state.goal.toFloatOrNull() ?: 0f,
                unitLabel = state.selectedUnit,
                isCompleted = false,
                startTimeStr = if (state.modality == Modality.SUENO) state.startTime else null,
                endTimeStr = if (state.modality == Modality.SUENO) state.endTime else null
            )
            challengeDao.insertChallenge(mission)

            if (state.modality == Modality.SUENO) scheduleSleepAlarm(state.name, state.endTime)
            scheduleGeneralReminders()

            withContext(Dispatchers.Main) { _uiState.update { it.copy(dismissScreen = true) } }
        }
    }

    private fun scheduleGeneralReminders() {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), GeneralReminderReceiver::class.java)

        val pendingIntent5Min = PendingIntent.getBroadcast(
            getApplication(),
            2005,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + (5 * 60 * 1000),
            pendingIntent5Min
        )

        val pendingIntent6Hours = PendingIntent.getBroadcast(
            getApplication(),
            2006,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + (6 * 60 * 60 * 1000),
            6 * 60 * 60 * 1000,
            pendingIntent6Hours
        )
    }

    private fun scheduleSleepAlarm(missionName: String, endTime: String) {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), SleepAlarmReceiver::class.java).apply { putExtra("mission_name", missionName) }
        val pendingIntent = PendingIntent.getBroadcast(getApplication(), missionName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val timeParts = endTime.split(":")
        if (timeParts.size != 2) return
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timeParts[0].toInt()); set(Calendar.MINUTE, timeParts[1].toInt()); set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    }
}