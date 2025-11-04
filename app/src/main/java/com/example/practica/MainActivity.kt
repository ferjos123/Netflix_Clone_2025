package com.example.practica
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.google.firebase.FirebaseApp
import com.example.practica.Screens.*
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // 🔹 Pantalla de Login
        composable("login") {
            MyScreenLogin(
                onLoginSuccess = {
                    // 🔹 Navegar a la selección de perfiles en vez de home
                    navController.navigate("profileSelection") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate("signup")
                }
            )
        }

        // 🔹 Pantalla de Registro
        composable("signup") {
            SignUpScreen(
                onRegisterClick = {
                    navController.navigate("profileSelection") {
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }

        // 🔹 Pantalla de selección de perfiles
        composable("profileSelection") {
            ProfileSelectionScreen(navController = navController)
        }

        // 🔹 Pantalla Principal (Home)
        composable("home") {
            HomeScreen(navController = navController)
        }

        // 🔹 Detalle de Película
        composable(
            route = "movieDetail/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
            MovieDetailScreen(
                navController = navController,
                movieId = movieId
            )
        }

        // 🔹 Detalle de Serie
        composable(
            route = "serieDetail/{serieId}",
            arguments = listOf(navArgument("serieId") { type = NavType.IntType })
        ) { backStackEntry ->
            val serieId = backStackEntry.arguments?.getInt("serieId") ?: 0
            SeriesDetailScreen(
                navController = navController,
                serieId = serieId
            )
        }

        // 🔹 Pantalla de Favoritos
        composable("favorites") {
            FavoritesScreen(navController = navController)
        }

        // 🔹 Pantalla del Reproductor de Video Local
        composable("videoPlayer") {
            VideoPlayerScreen(navController = navController)
        }

        // Pantalla para crear perfil
        composable("createProfile") {
            CreateProfileScreen(navController = navController)
        }

    }
}
@Preview
@Composable
fun PreviewTexts(){
    //AppNavigation()
    HomeScreen(navController = rememberNavController())
}


