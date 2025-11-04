package com.example.practica.Components

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.practica.R


@Composable
fun MyText(text: String ){
    Text(text)
}

@Composable
fun MyImageLogin(){
    Image(painterResource(R.drawable.logo_netflix),
        contentDescription = "imagen de netflix del login ",
        modifier = Modifier.fillMaxWidth().height(120.dp),contentScale = ContentScale.Crop)
}
@Composable
fun MyTextBoxEmail(value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Usuario") },
        modifier = Modifier.fillMaxWidth()
    )
}
@Composable
fun MyTextBoxPassword(value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Contraseña") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation()
    )
}

@Composable
fun MyButtonLogin(onLoginClick: () -> Unit){
    Button(
        onClick = {
            Log.d("MyApp", "Botón Login presionado ")
            onLoginClick()
        }
        , modifier = Modifier.fillMaxWidth().padding(16.dp), colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White
        )) {
        MyText("Entrar")
    }
}
@Composable
fun MyButtonSingUp(onSignUpClick: () -> Unit){
    Button(
        onClick = {
            Log.d("MyApp", "Botón SignUp presionado")
            onSignUpClick() // aquí sí se usa el callback
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White
        )
    ) {
        MyText("¿Nuevo aqui? Inscribete ahora!")
    }
}
@Composable
fun MyImageHome(onClick: () -> Unit) {
    Image(
        painter = painterResource(id = R.drawable.inicio_logo),
        contentDescription = "Inicio",
        modifier = Modifier
            .size(32.dp)
            .clickable { onClick() }
    )
}

@Composable
fun MyImageGames(){
    Image(painterResource(R.drawable.games_logo),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(30.dp).clip(CircleShape) .background(Color.Black))
}
@Composable
fun MyImageNew(onClick: () -> Unit) {
    Image(
        painter = painterResource(id = R.drawable.nuevo_recomendado),
        contentDescription = "Novedades",
        modifier = Modifier
            .size(32.dp)
            .clickable() { onClick() }
    )
}

@Composable
fun MyImagePerfil(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp) // un poco más grande para el fondo
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f)) // fondo blanco suave
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.person),
            contentDescription = "Ir al perfil",
            modifier = Modifier.size(24.dp), // Ícono más pequeño dentro del fondo
        )
    }
}



@Composable
fun BottomNav(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row (
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Color.Black)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MyImageHome { navController.navigate("home") }
            MyImageGames()
            MyImageNew { navController.navigate("favorites") }
            MyImagePerfil(onClick = {navController.navigate("profileSelection")})
        }
    }
}