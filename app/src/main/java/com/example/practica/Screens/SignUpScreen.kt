package com.example.practica.Screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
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
import com.example.practica.Components.MyImageLogin
import com.example.practica.Components.MyTextBoxEmail
import com.example.practica.Components.MyTextBoxPassword
import com.example.practica.Data.AuthRepository

@Composable
fun SignUpScreen(onRegisterClick: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) } // Para mostrar errores
    val context = LocalContext.current // Contexto para Toast

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo
        MyImageLogin()
        Spacer(modifier = Modifier.height(60.dp))

        // Campo Nombre
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))

        // Campo Email
        MyTextBoxEmail(value = username, onValueChange = { username = it })
        Spacer(modifier = Modifier.height(14.dp))

        // Campo Password
        MyTextBoxPassword(value = password, onValueChange = { password = it })
        Spacer(modifier = Modifier.height(16.dp))

        // Botón Registrar
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank()) {
                    errorMessage = "Complete todos los campos"
                    return@Button
                }

                AuthRepository.register(name, username, password) { success, message ->
                    if (success) {
                        Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        errorMessage = null
                        onRegisterClick()
                    } else {
                        errorMessage = message
                    }
                }

            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
        ) {
            Text("Registrarse")
        }


        // Mostrar error si existe
        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = Color.Red)
        }
    }
}