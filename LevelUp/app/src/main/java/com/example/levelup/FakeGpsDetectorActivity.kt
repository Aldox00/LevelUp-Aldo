package com.example.levelup

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat

class FakeGpsDetectorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FakeGpsScreen()
        }
    }

    @Composable
    fun FakeGpsScreen() {
        var isMockLocation by remember { mutableStateOf<Boolean?>(null) }
        var locationInfo by remember { mutableStateOf("Detectando...") }
        val context = this

        LaunchedEffect(Unit) {
            detectFakeGps { isFake, info ->
                isMockLocation = isFake
                locationInfo = info
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "DETECTOR DE FAKE GPS",
                    color = Color(0xFF8B5CF6),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                val statusText = when (isMockLocation) {
                    true -> "¡GPS FALSO DETECTADO!"
                    false -> "GPS REAL"
                    null -> "ESPERANDO SEÑAL..."
                }
                
                val statusColor = when (isMockLocation) {
                    true -> Color.Red
                    false -> Color.Green
                    null -> Color.Gray
                }

                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = locationInfo,
                    color = Color.White,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { finish() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                ) {
                    Text("VOLVER")
                }
            }
        }
    }

    private fun detectFakeGps(onResult: (Boolean, String) -> Unit) {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            onResult(false, "Permisos de ubicación denegados")
            return
        }

        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val isMock = location.isFromMockProvider
                val info = "Lat: ${location.latitude}, Lon: ${location.longitude}\n" +
                          "Proveedor: ${location.provider}\n" +
                          "Mock: $isMock"
                onResult(isMock, info)
                locationManager.removeUpdates(this)
            }
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, locationListener)
        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, locationListener)
    }
}
