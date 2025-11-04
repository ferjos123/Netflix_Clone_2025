package com.example.practica.Screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.practica.Components.MyButtonLogin
import com.example.practica.Components.MyButtonSingUp
import com.example.practica.Components.MyImageLogin
import com.example.practica.Components.MyTextBoxEmail
import com.example.practica.Components.MyTextBoxPassword
import com.example.practica.Data.AuthRepository

@Composable
fun MyScreenLogin(
    onLoginSuccess: () -> Unit,
    onSignUpClick: () -> Unit
) {
    val context = LocalContext.current
    val sharedPref = remember {
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    }

    // Recuperar credenciales guardadas al inicio
    var username by remember { mutableStateOf(sharedPref.getString("email", "") ?: "") }
    var password by remember { mutableStateOf(sharedPref.getString("password", "") ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MyImageLogin()
        Spacer(modifier = Modifier.height(90.dp))

        MyTextBoxEmail(value = username, onValueChange = { username = it })
        Spacer(modifier = Modifier.height(14.dp))
        MyTextBoxPassword(value = password, onValueChange = { password = it })
        Spacer(modifier = Modifier.height(8.dp))

        MyButtonLogin {
            if (username.isBlank() || password.isBlank()) {
                errorMessage = "Ingrese correo y contraseña"
                return@MyButtonLogin
            }

            AuthRepository.login(username, password) { success, message ->
                if (success) {
                    // Guardar credenciales en SharedPreferences
                    with(sharedPref.edit()) {
                        putString("email", username)
                        putString("password", password)
                        apply()
                    }

                    errorMessage = null
                    onLoginSuccess()
                } else {
                    errorMessage = message
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        MyButtonSingUp(onSignUpClick = onSignUpClick)

        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = Color.Red)
        }
    }
}