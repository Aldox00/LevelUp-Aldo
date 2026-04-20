package com.example.levelup

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.levelup.data.AppDatabase
import com.example.levelup.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CyberBackground = Color(0xFF0F172A)
private val CyberAction = Color(0xFF8B5CF6)
private val CyberCard = Color(0xFF1E293B)

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RegisterScreen(onBack = { finish() })
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun RegisterScreen(onBack: () -> Unit) {
        var username by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("Seleccione...") }
        var expanded by remember { mutableStateOf(false) }

        val database = remember { AppDatabase.getDatabase(this@RegisterActivity) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Nuevo Héroe", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CyberBackground,
                        titleContentColor = Color.White
                    )
                )
            },
            containerColor = CyberBackground
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "CREAR CUENTA",
                        color = CyberAction,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                item {
                    CyberTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Nombre de usuario"
                    )
                }

                item {
                    CyberTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Correo electrónico",
                        keyboardType = KeyboardType.Email
                    )
                }

                item {
                    CyberTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Contraseña",
                        isPassword = true
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // --- CAMPO DE EDAD ACTUALIZADO (MAX 2 DÍGITOS) ---
                        CyberTextField(
                            value = age,
                            onValueChange = { newValue ->
                                // Solo permite si son números Y si el tamaño es menor o igual a 2
                                if (newValue.all { it.isDigit() } && newValue.length <= 2) {
                                    age = newValue
                                }
                            },
                            label = "Edad",
                            keyboardType = KeyboardType.NumberPassword,
                            modifier = Modifier.weight(1f)
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.weight(1.5f)
                        ) {
                            OutlinedTextField(
                                value = gender,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Género") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = CyberAction,
                                    unfocusedBorderColor = Color.Gray,
                                    focusedLabelColor = CyberAction
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(CyberCard)
                            ) {
                                listOf("Hombre", "Mujer", "Otro").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option, color = Color.White) },
                                        onClick = {
                                            gender = option
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    CyberTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Número de celular",
                        keyboardType = KeyboardType.Phone
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (username.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                                handleRegister(username, email, password, age, gender, phone, database)
                            } else {
                                Toast.makeText(this@RegisterActivity, "Por favor llena los campos", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberAction),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("REGISTRAR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun CyberTextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        keyboardType: KeyboardType = KeyboardType.Text,
        isPassword: Boolean = false,
        modifier: Modifier = Modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = modifier.fillMaxWidth(),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = CyberAction,
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = CyberAction
            )
        )
    }

    private fun handleRegister(username: String, email: String, pass: String, age: String, gender: String, phone: String, database: AppDatabase) {
        lifecycleScope.launch(Dispatchers.IO) {
            val existingUser = database.userDao().getUserByEmail(email)
            if (existingUser == null) {
                val newUser = User(
                    username = email,
                    password = pass,
                    name = username,
                    age = age.toIntOrNull() ?: 0,
                    gender = gender,
                    email = email,
                    phone = phone,
                    xp = 0,
                    level = 1,
                    coins = 0
                )
                database.userDao().insertUser(newUser)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RegisterActivity, "¡Héroe Registrado!", Toast.LENGTH_LONG).show()
                    finish()
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RegisterActivity, "Este correo ya está registrado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}