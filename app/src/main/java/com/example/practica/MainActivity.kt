package com.example.practica
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}
@Composable
fun MyScreenLogin(onLoginClick:() -> Unit){
    Column(modifier = Modifier.fillMaxSize().background(Color.Black).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        MyImageLogin()
        Spacer(modifier = Modifier.height(90.dp))
        MyTextBoxEmail()
        Spacer(modifier = Modifier.height(14.dp))
        MyTextBoxPassword()
        Spacer(modifier = Modifier.height(8.dp))
        MyButtonLogin(onLoginClick)
        Spacer(modifier = Modifier.height(8.dp))
        MyButtonSingUp()

    }
}

@Composable
fun MyText(text: String ){
    Text(text)
}

@Composable
fun MyTexts(){
    Column {
        MyText(text = "Bienvenido FerJos!")
        MyText(text = "Ready?")
    }
}

@Composable
fun MyImage(){
    Image(painterResource(R.drawable.netflix),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(60.dp).clip(CircleShape) .background(Color.Black))
}
@Composable
fun MyImageLogin(){
    Image(painterResource(R.drawable.logo_netflix),
        contentDescription = "imagen de netflix del login ",
        modifier = Modifier.fillMaxWidth().height(120.dp),contentScale = ContentScale.Crop)
}
@Composable
fun MyTextBoxEmail() {
    var email by remember { mutableStateOf("") }

    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email or phone number") },
        modifier = Modifier.fillMaxWidth()
    )
}
@Composable
fun MyTextBoxPassword() {
    var password by remember { mutableStateOf("") }

    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        modifier = Modifier.fillMaxWidth()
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
    MyText("Sing In")
    }
}
@Composable
fun MyButtonSingUp(){
    Button(onClick = {}, modifier = Modifier.fillMaxWidth().padding(16.dp), colors = ButtonDefaults.buttonColors(
        containerColor = Color.Black,
        contentColor = Color.White
    )) {
        MyText("New in Netflix? Sing up now!")
    }
}
@Composable
fun AppNavigation() {
    // Controlador de navegación
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login" // pantalla inicial
    ) {
        // Pantalla Login
        composable("login") {
            MyScreenLogin(
                onLoginClick = {
                    // Aquí navegamos a Home
                    navController.navigate("home")
                }
            )
        }

        // Pantalla Home
        composable("home") {
            HomeScreen()
        }
    }
}
@Composable
fun MyImageDawnload(){
    Image(painterResource(R.drawable.logo_descarga),
        contentDescription = "logo de descarga",
        modifier = Modifier.size(30.dp).background(color = Color.White))
}
@Composable
fun MyImageSearch(){
    Image(painterResource(R.drawable.search),
        contentDescription = "logo de buscar",
        modifier = Modifier.size(30.dp).background(color = Color.White))
}
@Composable
fun MyButtonSeries(){
    Button(onClick = {}, colors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = Color.White
    ),shape = RoundedCornerShape(16.dp)) {
        MyText("Series")
    }
}
@Composable
fun MyButtonPeliculas(){
    Button(onClick = {}, colors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = Color.White
    ),shape = RoundedCornerShape(16.dp)
    ) {
        MyText("Películas")
    }
}
@Composable
fun MyButtonCategorias(){
    Button(onClick = {}, colors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = Color.White
    ),shape = RoundedCornerShape(16.dp)) {
        MyText("Categorías")
    }
}
@Composable
fun MyImageHome(){
    Image(painterResource(R.drawable.inicio_logo),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(60.dp).clip(CircleShape) .background(Color.Black))
}
@Composable
fun MyImageGames(){
    Image(painterResource(R.drawable.games_logo),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(30.dp).clip(CircleShape) .background(Color.Black))
}
@Composable
fun MyImageNew(){
    Image(painterResource(R.drawable.nuevo_recomendado),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(30.dp).clip(CircleShape) .background(Color.Black))
}
@Composable
fun MyImagePerfil(){
    Image(painterResource(R.drawable.perfil),
        contentDescription = "imagen de netflix pequeña ",
        modifier = Modifier.size(30.dp).clip(CircleShape) .background(Color.White))
}
@Composable
fun HomeScreen() {
    Box(){
        Column(modifier = Modifier.fillMaxSize().background(Color.Black).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center){
            Row {
                MyImage()
                Text(text="Inicio",
                    color = Color.White,
                    fontSize = 25.sp,
                    modifier = Modifier.padding(top=14.dp))
                Spacer(modifier = Modifier.padding(40.dp))
                Spacer(modifier = Modifier.padding(40.dp))
                MyImageDawnload()
                MyImageSearch()

            }


            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(600.dp)
                    .background(Color.Black)
            ) {
                Column {
                    Row {
                        //botones series/peliculas/categorias
                        MyButtonSeries()
                        Spacer(modifier = Modifier.padding(6.dp))
                        MyButtonPeliculas()
                        Spacer(modifier = Modifier.padding(6.dp))
                        MyButtonCategorias()
                    }

                    Text("Bienvenido a Netflix!", color = Color.White)
                }
            }
            Row(){
                MyImageHome()
                Spacer(modifier = Modifier.padding(8.dp))
                MyImageGames()
                Spacer(modifier = Modifier.padding(8.dp))
                MyImageNew()
                Spacer(modifier = Modifier.padding(8.dp))
                MyImagePerfil()
            }
        }
    }


}


@Preview
@Composable
fun PreviewTexts(){
    //AppNavigation()
    HomeScreen()
}


