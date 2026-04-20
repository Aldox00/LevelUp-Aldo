package com.example.levelup

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.levelup.ui.dashboard.BadgesScreen
import com.example.levelup.ui.dashboard.DashboardScreen
import com.example.levelup.ui.dashboard.NotificationHistoryScreen
import com.example.levelup.ui.dashboard.ProfileScreen
import com.example.levelup.ui.dashboard.StatsScreen
import com.example.levelup.ui.mission.NewMissionScreen

class  MainActivity : ComponentActivity(), SensorEventListener {

    private val viewModel: MainViewModel by viewModels()
    private var sensorManager: SensorManager? = null
    private var stepDetectorSensor: Sensor? = null
    private var stepCounterSensor: Sensor? = null
    private var initialSteps = -1

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[Manifest.permission.ACTIVITY_RECOGNITION] == true) setupSensors()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()
        checkExactAlarmPermission()
        setContent { LevelUpApp() }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACTIVITY_RECOGNITION)
            } else {
                setupSensors()
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissions.isNotEmpty()) requestPermissionLauncher.launch(permissions.toTypedArray())
    }

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                try {
                    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                } catch (e: Exception) {}
            }
        }
    }

    private fun setupSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepDetectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        stepCounterSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        registerSensors()
    }

    private fun registerSensors() {
        stepDetectorSensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST) }
        stepCounterSensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onResume() {
        super.onResume()
        registerSensors()
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_DETECTOR) {
            viewModel.addStepsToActiveChallenges(1)
        }
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSteps = event.values[0].toInt()
            if (initialSteps == -1) {
                initialSteps = totalSteps
                return
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    @Composable
    fun LevelUpApp() {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "dashboard") {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel, 
                    onNavigateToNewMission = { id -> 
                        if (id == null) navController.navigate("new_mission")
                        else navController.navigate("edit_mission/$id")
                    },
                    onNavigateToStats = { navController.navigate("stats") },
                    onNavigateToBadges = { navController.navigate("badges") },
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToHistory = { navController.navigate("history") },
                    onNavigateToFakeGps = {
                        startActivity(Intent(this@MainActivity, FakeGpsDetectorActivity::class.java))
                    }
                )
            }
            composable("new_mission") {
                NewMissionScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("edit_mission/{missionId}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("missionId")?.toIntOrNull()
                NewMissionScreen(missionId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable("stats") {
                StatsScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable("badges") {
                BadgesScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable("profile") {
                ProfileScreen(viewModel = viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable("history") {
                NotificationHistoryScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
