package com.example.levelup.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents // Importante para la copa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.levelup.MainViewModel
import com.example.levelup.data.Challenge
import java.util.*

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: MainViewModel, onNavigateBack: () -> Unit) {
    val challenges by viewModel.challenges.collectAsState(initial = emptyList())
    // 1. OBTENEMOS EL TOP DEL VIEWMODEL
    val topMissions by viewModel.topXpChallenges.collectAsState(initial = emptyList())

    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    val startOfWeek = calendar.timeInMillis - (6 * 86400000)

    val completedThisWeek = challenges.filter {
        it.isCompleted && (it.completionDate ?: 0L) >= startOfWeek
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ESTADÍSTICAS", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBackground,
                    titleContentColor = CyberAction,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = CyberBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                StatCard(
                    title = "Misiones esta semana",
                    value = completedThisWeek.size.toString(),
                    subtitle = "¡Buen trabajo, héroe!"
                )
            }

            item {
                Text(
                    "Actividad de XP (Semanal)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
                XPBarChart(completedThisWeek)
            }

            // 2. INSERTAMOS EL TOP JUSTO AQUÍ
            if (topMissions.isNotEmpty()) {
                item {
                    Text(
                        "Top Misiones (Más XP Total)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                    TopMissionsRanking(topMissions)
                }
            }

            item {
                val totalXp = completedThisWeek.sumOf { it.xpReward }
                StatCard(
                    title = "XP Ganado (Semanal)",
                    value = "+$totalXp",
                    subtitle = "Puntos de experiencia acumulados"
                )
            }

            item {
                val categoryGroups = completedThisWeek.groupBy { it.category }
                if (categoryGroups.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CyberCard),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Rendimiento por Categoría",
                                color = CyberAction,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            categoryGroups.forEach { (cat, list) ->
                                CategoryRow(cat, list.size)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// 3. FUNCIÓN PARA DIBUJAR EL RANKING
@Composable
fun TopMissionsRanking(topMissions: List<Pair<String, Int>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            topMissions.forEachIndexed { index, mission ->
                val medalColor = when(index) {
                    0 -> Color(0xFFFFD700) // Oro
                    1 -> Color(0xFFC0C0C0) // Plata
                    2 -> Color(0xFFCD7F32) // Bronce
                    else -> Color.White
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = medalColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        mission.first,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${mission.second} XP",
                        color = CyberAction,
                        fontWeight = FontWeight.Black
                    )
                }
                if (index < topMissions.size - 1) {
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                }
            }
        }
    }
}

@Composable
fun XPBarChart(completedChallenges: List<Challenge>) {
    val days = listOf("D", "L", "M", "M", "J", "V", "S")
    val calendar = Calendar.getInstance()
    val xpByDay = FloatArray(7) { 0f }

    completedChallenges.forEach { challenge ->
        calendar.timeInMillis = challenge.completionDate ?: 0L
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
        if (dayOfWeek in 0..6) xpByDay[dayOfWeek] += challenge.xpReward.toFloat()
    }

    val maxXP = xpByDay.maxOrNull()?.takeIf { it > 0 } ?: 100f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(180.dp).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            xpByDay.forEachIndexed { index, xp ->
                val progress = xp / maxXP
                val animatedHeight by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 1000)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight().weight(1f)
                ) {
                    if (xp > 0) {
                        Text(xp.toInt().toString(), color = CyberAction, fontSize = 9.sp)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(animatedHeight.coerceAtLeast(0.05f))
                            .width(10.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(if (xp > 0) CyberAction else Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(days[index], color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = Color.Gray, fontSize = 14.sp)
            Text(value, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
            Text(subtitle, color = CyberAction, fontSize = 12.sp)
        }
    }
}

@Composable
fun CategoryRow(category: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(category, color = Color.LightGray)
        Text("$count completadas", color = Color.White, fontWeight = FontWeight.Bold)
    }
}