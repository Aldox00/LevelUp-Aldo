package com.example.levelup.ui.dashboard

import com.google.android.material.tabs.TabLayout
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.levelup.MainViewModel
import com.example.levelup.data.Challenge
import com.example.levelup.data.User
import kotlinx.coroutines.delay
import java.util.Calendar

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)
private val CyberSuccess = Color(0xFF10B981)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToNewMission: (Int?) -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToBadges: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToFakeGps: () -> Unit
) {
    val user by viewModel.user.collectAsState(initial = null)

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.achievementNotifications.collect { mensaje ->
            snackbarHostState.showSnackbar(
                message = mensaje,
                duration = SnackbarDuration.Short
            )
        }
    }

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Pendientes", "Completadas")

    val challenges by when (selectedTabIndex) {
        0 -> viewModel.pendingChallenges.collectAsState(initial = emptyList())
        else -> viewModel.completedChallenges.collectAsState(initial = emptyList())
    }

    var showMenu by remember { mutableStateOf(false) }
    var currentTimeStr by remember { mutableStateOf(getCurrentTimeStr()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            currentTimeStr = getCurrentTimeStr()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LEVEL UP!", fontWeight = FontWeight.Black, letterSpacing = 2.sp) },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menú", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(CyberCard)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Mi Perfil", color = Color.White) },
                            onClick = { showMenu = false; onNavigateToProfile() },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CyberAction) }
                        )
                        DropdownMenuItem(
                            text = { Text("Estadísticas", color = Color.White) },
                            onClick = { showMenu = false; onNavigateToStats() },
                            leadingIcon = { Icon(Icons.Default.BarChart, contentDescription = null, tint = CyberAction) }
                        )
                        DropdownMenuItem(
                            text = { Text("Logros", color = Color.White) },
                            onClick = { showMenu = false; onNavigateToBadges() },
                            leadingIcon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.Yellow) }
                        )
                        DropdownMenuItem(
                            text = { Text("Detector Fake GPS", color = Color.White) },
                            onClick = { showMenu = false; onNavigateToFakeGps() },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Red) }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberBackground,
                    titleContentColor = CyberAction
                )
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = CyberAction,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    snackbarData = data
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNavigateToNewMission(null) },
                containerColor = CyberAction,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("NUEVA MISIÓN") }
            )
        },
        containerColor = CyberBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                StatsHeader(user)
            }

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = CyberBackground,
                contentColor = CyberAction,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = CyberAction
                    )
                },
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) Color.White else Color.Gray
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
            ) {
                if (challenges.isEmpty()) {
                    item {
                        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "No hay misiones ${tabs[selectedTabIndex].lowercase()}",
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    items(challenges, key = { it.id }) { challenge ->
                        ChallengeItem(
                            challenge = challenge,
                            currentTimeStr = currentTimeStr,
                            onStart = { viewModel.startChallenge(challenge) },
                            onComplete = { viewModel.completeChallenge(challenge) },
                            onDelete = { viewModel.deleteChallenge(challenge) },
                            onEdit = { onNavigateToNewMission(challenge.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengeItem(
    challenge: Challenge,
    currentTimeStr: String,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val currentProgress = if (challenge.mode == "Sueño" && !challenge.isCompleted) {
        calculateSleepProgress(challenge.startTimeStr, currentTimeStr)
    } else {
        challenge.currentProgress
    }

    val progressPercent = if (challenge.goalProgress > 0) (currentProgress / challenge.goalProgress).coerceIn(0f, 1f) else 0f
    val isExpired = if (challenge.mode == "Sueño" && challenge.endTimeStr != null && challenge.startTimeStr != null) {
        isTimeAfter(currentTimeStr, challenge.endTimeStr) && !isTimeBefore(currentTimeStr, challenge.startTimeStr)
    } else false

    val canEdit = !challenge.isCompleted && !isExpired
    val status = when {
        challenge.isCompleted -> "Completa"
        challenge.mode == "Ruta" && !challenge.isStarted -> "Pendiente de Inicio"
        currentProgress > 0 -> "En transcurso"
        else -> "Incompleta"
    }

    val statusColor = if (challenge.isCompleted) CyberSuccess else CyberAction

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = challenge.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(status, statusColor)
                    }
                    Text("${challenge.xpReward} XP • ${challenge.difficulty}", color = CyberAction, fontSize = 12.sp)
                }

                Row {
                    IconButton(onClick = onEdit, enabled = canEdit) {
                        Icon(Icons.Default.Edit, null, tint = if (canEdit) Color.Cyan else Color.DarkGray)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.6f))
                    }
                }
            }

            if (challenge.isNumeric && challenge.goalProgress > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                val unit = if (challenge.mode == "Sueño") "horas" else challenge.unitLabel
                Text("%.1f / %.1f %s".format(currentProgress, challenge.goalProgress, unit), color = Color.Gray, fontSize = 11.sp)
                LinearProgressIndicator(
                    progress = { progressPercent },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = statusColor,
                    trackColor = Color(0xFF334155)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (challenge.mode == "Ruta" && !challenge.isStarted && !challenge.isCompleted) {
                    Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = CyberAction)) {
                        Icon(Icons.Default.FlashOn, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("INICIAR")
                    }
                } else if (challenge.mode != "Sueño" && !challenge.isCompleted) {
                    Button(onClick = onComplete, colors = ButtonDefaults.buttonColors(containerColor = CyberAction)) {
                        Text("LISTO")
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text.uppercase(),
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun StatsHeader(user: User?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Nivel ${user?.level ?: 1}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${user?.coins ?: 0} Monedas", color = Color.Yellow, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ((user?.xp?.toFloat() ?: 0f) / 1000f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = CyberAction,
                trackColor = Color(0xFF334155)
            )
        }
    }
}

private fun getCurrentTimeStr(): String {
    val cal = Calendar.getInstance()
    return "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}

private fun calculateSleepProgress(startTimeStr: String?, nowStr: String): Float {
    if (startTimeStr == null) return 0f
    try {
        val s = startTimeStr.split(":")
        val n = nowStr.split(":")
        val startMin = s[0].toInt() * 60 + s[1].toInt()
        val nowMin = n[0].toInt() * 60 + n[1].toInt()
        var minutesPassed = nowMin - startMin
        if (minutesPassed < 0) minutesPassed += 24 * 60
        return minutesPassed / 60.0f
    } catch (e: Exception) { return 0f }
}

private fun isTimeAfter(time1: String, time2: String): Boolean {
    val t1 = time1.split(":"); val t2 = time2.split(":")
    val m1 = t1[0].toInt() * 60 + t1[1].toInt()
    val m2 = t2[0].toInt() * 60 + t2[1].toInt()
    return m1 > m2
}

private fun isTimeBefore(time1: String, time2: String): Boolean {
    val t1 = time1.split(":"); val t2 = time2.split(":")
    val m1 = t1[0].toInt() * 60 + t1[1].toInt()
    val m2 = t2[0].toInt() * 60 + t2[1].toInt()
    return m1 < m2
}