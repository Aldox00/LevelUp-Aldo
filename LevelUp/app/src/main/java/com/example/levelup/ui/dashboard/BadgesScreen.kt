package com.example.levelup.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.levelup.MainViewModel
import com.example.levelup.data.Achievement

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)
private val CyberLocked = Color(0xFF0F172A) // Más oscuro para que parezca apagado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesScreen(viewModel: MainViewModel, onNavigateBack: () -> Unit) {
    val achievements by viewModel.achievements.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LOGROS Y MEDALLAS", fontWeight = FontWeight.Black, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBackground,
                    titleContentColor = CyberAction
                )
            )
        },
        containerColor = CyberBackground
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(
                "Desbloquea hitos para ganar medallas exclusivas.",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(achievements) { achievement ->
                    AchievementItem(achievement)
                }
            }
        }
    }
}

@Composable
fun AchievementItem(achievement: Achievement) {
    // ASIGNACIÓN DE ICONOS SEGÚN EL NOMBRE EN LA BASE DE DATOS
    val icon = when (achievement.iconName) {
        "star" -> Icons.Default.Star
        "shield" -> Icons.Default.Shield
        "military_tech" -> Icons.Default.MilitaryTech
        "done" -> Icons.Default.DoneAll
        "bolt" -> Icons.Default.Bolt
        "workspace_premium" -> Icons.Default.WorkspacePremium
        "speed" -> Icons.Default.Speed
        "bedtime" -> Icons.Default.Bedtime
        "psychology" -> Icons.Default.Psychology
        "wb_sunny" -> Icons.Default.WbSunny
        "auto_awesome" -> Icons.Default.AutoAwesome
        else -> Icons.Default.EmojiEvents
    }

    // ESTADOS DINÁMICOS: Esto hace que cambien en automático
    val isUnlocked = achievement.isUnlocked
    val cardColor = if (isUnlocked) CyberCard else CyberLocked
    val iconColor = if (isUnlocked) CyberAction else Color.DarkGray
    val contentAlpha = if (isUnlocked) 1f else 0.4f
    val borderColor = if (isUnlocked) CyberAction.copy(alpha = 0.5f) else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(16.dp)), // Borde neón si está activo
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .alpha(contentAlpha), // Todo el cuadro se vuelve opaco si está bloqueado
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = achievement.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = achievement.description,
                color = Color.LightGray,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (!isUnlocked) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.Red.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "BLOQUEADO",
                        color = Color.Red.copy(alpha = 0.7f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}