package com.example.levelup.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.levelup.receiver.NotificationRepository

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationHistoryScreen(onNavigateBack: () -> Unit) {
    val notifications = NotificationRepository.notifications

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HISTORIAL PUSH", fontWeight = FontWeight.Black) },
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
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(64.dp))
                    Text("No hay notificaciones push aún", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { msg ->
                    NotificationItem(msg)
                }
            }
        }
    }
}

@Composable
fun NotificationItem(message: String) {
    val parts = message.split(": ", limit = 2)
    val title = parts.getOrNull(0) ?: "Notificación"
    val body = parts.getOrNull(1) ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = CyberAction, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(body, color = Color.White, fontSize = 14.sp)
        }
    }
}
