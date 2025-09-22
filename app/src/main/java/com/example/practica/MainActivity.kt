package com.example.practica
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.practica.Components.CastItem
import com.example.practica.Components.MoviesRow
import com.example.practica.ViewModels.MovieDetailViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.practica.Data.ApiKeys
import com.example.practica.Data.AuthRepository
import com.example.practica.Data.RetrofitInstance
import com.google.firebase.FirebaseApp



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



@Composable
fun MyText(text: String ){
    Text(text)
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
        MyText("New in Netflix? Sign up now!")
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "login") {
        // Pantalla Login
        composable("login") {
            MyScreenLogin(
                onLoginSuccess = { navController.navigate("home") },
                onSignUpClick = { navController.navigate("signup") }
            )
        }

        // Pantalla Home
        composable("home") {
            HomeScreen(navController = navController)
        }

        // Pantalla Registro
        composable("signup") {
            SignUpScreen(
                onRegisterClick = {
                    navController.navigate("home")
                }
            )
        }

        // Pantalla detalle de película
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

    }
}

@Composable
fun MyImageDawnload(onClick: () -> Unit){
    IconButton (onClick = onClick) {
        Image(
            painter = painterResource(R.drawable.logo_descarga),
            contentDescription = "logo de descarga",
            modifier = Modifier.size(30.dp).background(color = Color.White)
        )
    }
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



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: androidx.navigation.NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 🔹 TopBar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black,
                titleContentColor = Color.White
            ),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MyImage()
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Inicio",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }
            },
            actions = {
                MyImageDawnload {
                    Log.d("MyApp", "Descarga clickeada")
                }

                Spacer(modifier = Modifier.width(16.dp))
                MyImageSearch()
            }
        )

        // 🔹 Resto del contenido
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(12.dp)
        ) {
            MoviesRow(
                title = "Lo más popular",
                fetchMovies = { RetrofitInstance.api.getPopularMovies(ApiKeys.TMDB_API_KEY).results },
                onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
            )

            MoviesRow(
                title = "Tendencias",
                fetchMovies = { RetrofitInstance.api.getTrendingMovies(ApiKeys.TMDB_API_KEY).results },
                onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
            )

            MoviesRow(
                title = "Próximos estrenos",
                fetchMovies = { RetrofitInstance.api.getUpcomingMovies(ApiKeys.TMDB_API_KEY).results },
                onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
            )


            Spacer(modifier = Modifier.weight(1f))

            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ){
                MyImageHome()
                Spacer(modifier = Modifier.width(8.dp))
                MyImageGames()
                Spacer(modifier = Modifier.width(8.dp))
                MyImageNew()
                Spacer(modifier = Modifier.width(8.dp))
                MyImagePerfil()
            }
        }
    }
}
@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: Int
) {
    val viewModel = remember { MovieDetailViewModel() }

    // cargar detalles cada vez que se abre la pantalla
    LaunchedEffect(movieId) {
        viewModel.loadMovieDetails(movieId, BuildConfig.TMDB_API_KEY)
    }

    val movieDetail by viewModel.movieDetail.collectAsState()
    val castList by viewModel.castList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // 🔹 Fondo negro para toda la pantalla
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 🔹 Imagen del póster de la película
        movieDetail?.poster_path?.let { poster ->
            val imageUrl = "https://image.tmdb.org/t/p/w500$poster"

            AsyncImage(
                model = imageUrl,
                contentDescription = movieDetail?.title ?: "Póster",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // 🔹 Botón Volver
        Button(
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray, // 🔹 botón oscuro
                contentColor = Color.White       // 🔹 texto blanco
            )
        ) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Información de la película ---
        movieDetail?.let { movie ->
            Text(
                text = movie.title ?: "Sin título",
                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White) // 🔹 texto blanco
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = movie.overview ?: "Sin descripción",
                color = Color.White // 🔹 texto blanco
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Reparto ---
        Text(
            text = "Reparto",
            style = MaterialTheme.typography.headlineSmall.copy(color = Color.White) // 🔹 texto blanco
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow {
            items(castList) { cast ->
                CastItem(cast) // ojo: asegúrate de que dentro de CastItem también uses texto blanco
            }
        }
    }
}


@Preview
@Composable
fun PreviewTexts(){
    //AppNavigation()
    HomeScreen(navController = rememberNavController())
}


