package com.example.levelup.ui.mission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewMissionScreen(
    missionId: Int? = null,
    onNavigateBack: () -> Unit,
    viewModel: NewMissionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(missionId) {
        missionId?.let { viewModel.loadMission(it) }
    }

    LaunchedEffect(uiState.dismissScreen) {
        if (uiState.dismissScreen) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (missionId == null) "Nueva Misión" else "Editar Misión", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBackground,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                color = CyberBackground,
                tonalElevation = 8.dp
            ) {
                Button(
                    onClick = { viewModel.onEvent(NewMissionEvent.OnStartClick) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    enabled = uiState.isFormValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberAction,
                        disabledContainerColor = Color.DarkGray
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        if (uiState.isFormValid) "GUARDAR CAMBIOS" else "FALTAN DATOS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        },
        containerColor = CyberBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                Text("Selecciona Modalidad", color = CyberAction, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ModalityRadioButton(
                        modality = Modality.NORMAL,
                        selected = uiState.modality == Modality.NORMAL,
                        onSelect = { viewModel.onEvent(NewMissionEvent.OnModalityChange(Modality.NORMAL)) }
                    )
                    ModalityRadioButton(
                        modality = Modality.RUTA,
                        selected = uiState.modality == Modality.RUTA,
                        onSelect = { viewModel.onEvent(NewMissionEvent.OnModalityChange(Modality.RUTA)) }
                    )
                    ModalityRadioButton(
                        modality = Modality.SUENO,
                        selected = uiState.modality == Modality.SUENO,
                        onSelect = { viewModel.onEvent(NewMissionEvent.OnModalityChange(Modality.SUENO)) }
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.onEvent(NewMissionEvent.OnNameChange(it)) },
                    label = { Text("Nombre de la misión") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.nameError != null,
                    supportingText = { uiState.nameError?.let { Text(it) } },
                    colors = outlinedColors()
                )
            }

            when (uiState.modality) {
                Modality.NORMAL -> item { NormalForm(uiState, viewModel) }
                Modality.RUTA -> item { RutaForm(uiState, viewModel) }
                Modality.SUENO -> item { SuenoForm(uiState, viewModel) }
            }

            item {
                val displayValue = if (uiState.modality == Modality.SUENO) uiState.sleepDisplay else "${uiState.goal} ${uiState.selectedUnit}"
                DifficultyCard(difficulty = uiState.difficulty, displayValue = displayValue)
            }

            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun NormalForm(uiState: NewMissionUiState, viewModel: NewMissionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = uiState.goal,
            onValueChange = { viewModel.onEvent(NewMissionEvent.OnGoalChange(it)) },
            label = { Text("Meta diaria") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = outlinedColors()
        )
        UnitDropdown(
            selectedUnit = uiState.selectedUnit,
            units = uiState.units,
            onUnitSelected = { viewModel.onEvent(NewMissionEvent.OnUnitChange(it)) },
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
fun RutaForm(uiState: NewMissionUiState, viewModel: NewMissionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = uiState.goal,
            onValueChange = { viewModel.onEvent(NewMissionEvent.OnGoalChange(it)) },
            label = { Text("Distancia") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = outlinedColors()
        )
        UnitDropdown(
            selectedUnit = uiState.selectedUnit,
            units = uiState.units,
            onUnitSelected = { viewModel.onEvent(NewMissionEvent.OnUnitChange(it)) },
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
fun SuenoForm(uiState: NewMissionUiState, viewModel: NewMissionViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Horario de Ciclo (24h)", color = Color.White, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.startTime,
                onValueChange = { input ->
                    // Solo permite números, ":", y máximo 5 caracteres (HH:MM)
                    if (input.length <= 5 && input.all { it.isDigit() || it == ':' }) {
                        viewModel.onEvent(NewMissionEvent.OnStartTimeChange(input))
                    }
                },
                label = { Text("Dormir") },
                placeholder = { Text("00:00") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = outlinedColors()
            )
            OutlinedTextField(
                value = uiState.endTime,
                onValueChange = { input ->
                    if (input.length <= 5 && input.all { it.isDigit() || it == ':' }) {
                        viewModel.onEvent(NewMissionEvent.OnEndTimeChange(input))
                    }
                },
                label = { Text("Despertar") },
                placeholder = { Text("00:00") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = outlinedColors()
            )
        }
    }
}

@Composable
fun ModalityRadioButton(modality: Modality, selected: Boolean, onSelect: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = CyberAction, unselectedColor = Color.Gray)
        )
        Text(modality.title, color = Color.White, fontSize = 13.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitDropdown(selectedUnit: String, units: List<String>, onUnitSelected: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit,
            onValueChange = {},
            readOnly = true,
            label = { Text("Unidad") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            colors = outlinedColors()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CyberCard)
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit, color = Color.White) },
                    onClick = { onUnitSelected(unit); expanded = false }
                )
            }
        }
    }
}

@Composable
fun DifficultyCard(difficulty: String, displayValue: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Dificultad de la misión", color = Color.Gray, fontSize = 12.sp)
            Text(text = difficulty, color = CyberAction, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            if (displayValue.isNotEmpty()) {
                Text(text = "Cálculo: $displayValue", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = CyberAction,
    unfocusedBorderColor = Color.Gray,
    focusedLabelColor = CyberAction
)