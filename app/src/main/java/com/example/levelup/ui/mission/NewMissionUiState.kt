package com.example.levelup.ui.mission

data class NewMissionUiState(
    val name: String = "",
    val nameError: String? = null,
    val modality: Modality = Modality.NORMAL,
    val goal: String = "",
    val goalError: String? = null,
    val startTime: String = "22:00",
    val endTime: String = "06:00",
    val sleepDisplay: String = "", // Para mostrar "8h 30min"
    val selectedUnit: String = "tareas",
    val difficulty: String = "Fácil",
    val isFormValid: Boolean = false,
    val dismissScreen: Boolean = false,
    val units: List<String> = listOf("tareas", "vasos", "minutos", "páginas")
)

enum class Modality(val title: String, val description: String) {
    NORMAL("Normal", "Completa una meta individual."),
    RUTA("Ruta", "Avanza en un recorrido por etapas."),
    SUENO("Sueño", "Mejora tus ciclos de sueño durmiendo las horas necesarias.")
}
