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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.practica.Components.SeriesRow
import com.example.practica.Data.ApiKeys
import com.example.practica.Data.AuthRepository
import com.example.practica.Data.RetrofitInstance
import com.example.practica.ViewModels.FavoritesViewModel
import com.example.practica.ViewModels.SeriesDetailViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.viewinterop.AndroidView
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Person
import com.example.practica.ViewModels.ProfileViewModel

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
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 🔹 TopBar con buscador
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black,
                titleContentColor = Color.White
            ),
            title = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar...", color = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = Color.White
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.Red,
                        focusedBorderColor = Color.Red,
                        unfocusedBorderColor = Color.Gray,
                        focusedContainerColor = Color.DarkGray,
                        unfocusedContainerColor = Color.DarkGray
                    )
                )
            },
            actions = {
                // 🔹 Nuevo icono de perfil
                IconButton(
                    onClick = {
                        navController.navigate("profileSelection")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Person, // puedes cambiar por otro
                        contentDescription = "Perfil",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier.clickable {
                        navController.navigate("favorites")
                    }
                ) {
                    MyImageNew()
                }
            }
        )

        // 🔹 Resto del contenido
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(12.dp)
        ) {
            Button(
                onClick = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                    Log.d("MyApp", "Sesión cerrada")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White
                )
            ) {
                Text("Cerrar Sesión")
            }

            MoviesRow(
                title = "Lo más popular",
                fetchMovies = { RetrofitInstance.api.getPopularMovies(ApiKeys.TMDB_API_KEY).results },
                searchQuery = searchQuery,
                onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
            )

            MoviesRow(
                title = "Tendencias",
                fetchMovies = { RetrofitInstance.api.getTrendingMovies(ApiKeys.TMDB_API_KEY).results },
                searchQuery = searchQuery,
                onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
            )

            SeriesRow(
                title = "Series populares",
                fetchSeries = { RetrofitInstance.api.getPopularSeries(ApiKeys.TMDB_API_KEY, "es-ES").results },
                searchQuery = searchQuery,
                onSerieClick = { serie -> navController.navigate("serieDetail/${serie.id}") }
            )

            Spacer(modifier = Modifier.weight(1f))

            // 🔹 Bottom nav improvisado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
    movieId: Int,
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val context = LocalContext.current
    val viewModel = remember { MovieDetailViewModel() }

    // 🔹 Cargar detalles y favoritos al abrir pantalla
    LaunchedEffect(movieId) {
        viewModel.loadMovieDetails(movieId, BuildConfig.TMDB_API_KEY)
        favoritesViewModel.loadFavorites() // ✅ ya no requiere userId como parámetro
    }

    val movieDetail by viewModel.movieDetail.collectAsState()
    val castList by viewModel.castList.collectAsState()
    val favorites by favoritesViewModel.favorites.collectAsState()

    val isFavorite = favorites.any { it.id == movieId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 🔹 Imagen del póster
        movieDetail?.poster_path?.let { poster ->
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500$poster",
                contentDescription = movieDetail?.title ?: "Póster",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 🔹 Botón reproducir video local
        Button(
            onClick = { navController.navigate("videoPlayer") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Reproducir",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reproducir Video")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔹 Botón de favoritos
        movieDetail?.let { movie ->
            Button(
                onClick = {
                    if (isFavorite) {
                        favoritesViewModel.removeFromFavorites(movie.id)
                    } else {
                        favoritesViewModel.addToFavorites(movie)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFavorite) Color.Red else Color.DarkGray,
                    contentColor = Color.White
                )
            ) {
                Text(if (isFavorite) "Quitar de Favoritos" else "Agregar a Favoritos")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔹 Botón volver
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray,
                contentColor = Color.White
            )
        ) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Información de la película ---
        movieDetail?.let { movie ->
            Text(
                text = movie.title ?: "Sin título",
                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = movie.overview ?: "Sin descripción",
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Reparto ---
        Text(
            text = "Reparto",
            style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow {
            items(castList) { cast ->
                CastItem(cast)
            }
        }
    }
}



@Composable
fun SeriesDetailScreen(
    navController: NavController,
    serieId: Int,
    viewModel: SeriesDetailViewModel = viewModel()
) {
    // 🚀 Llamar a la API cuando cambia el ID de la serie
    LaunchedEffect(serieId) {
        viewModel.loadSeriesDetails(serieId, BuildConfig.TMDB_API_KEY)
    }

    val serieDetail by viewModel.serieDetail.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Imagen de la serie
        serieDetail?.poster_path?.let { poster ->
            val imageUrl = "https://image.tmdb.org/t/p/w500$poster"
            AsyncImage(
                model = imageUrl,
                contentDescription = serieDetail?.name ?: "Póster serie",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 🎬 BOTÓN REPRODUCIR VIDEO LOCAL
        Button(
            onClick = {
                // Navegar a la pantalla del reproductor de video
                navController.navigate("videoPlayer")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red, // Color estilo Netflix 😎
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Reproducir",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reproducir Video")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón volver
        Button(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray,
                contentColor = Color.White
            )
        ) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Información de la serie
        serieDetail?.let { serie ->
            Text(
                text = serie.name ?: "Sin título",
                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = serie.overview ?: "Sin descripción",
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Fecha de estreno: ${serie.first_air_date ?: "Desconocida"}",
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Temporadas: ${serie.number_of_seasons ?: 0} - Episodios: ${serie.number_of_episodes ?: 0}",
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Puntuación: ${serie.vote_average ?: 0.0}/10",
                color = Color.Gray
            )

            //  Lista de capítulos
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Capítulos",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val totalEpisodes = serie.number_of_episodes ?: 0

            if (totalEpisodes > 0) {
                Column {
                    repeat(totalEpisodes) { index ->
                        val numero = index + 1
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    Log.d("SeriesDetail", "Capítulo $numero seleccionado")
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.DarkGray),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Capítulo $numero",
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No hay información de capítulos disponible.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val favorites by favoritesViewModel.favorites.collectAsState()

    // 🔹 Cargar favoritos al entrar (solo del perfil actual)
    LaunchedEffect(Unit) {
        favoritesViewModel.loadFavorites()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 🔹 Barra superior
        TopAppBar(
            title = {
                Text(
                    text = "Mis Favoritos",
                    color = Color.White,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.DarkGray,
                titleContentColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tienes favoritos aún",
                    color = Color.Gray,
                    fontSize = 18.sp
                )
            }
        } else {
            LazyColumn {
                items(favorites) { movie ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("movieDetail/${movie.id}")
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.poster_path}",
                            contentDescription = movie.title,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = movie.title ?: "Sin título",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun VideoPlayerScreen(navController: NavController) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // ✅ Fondo negro
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    // ✅ Video local desde /res/raw/hamantha.mp4
                    val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.video}")
                    setVideoURI(videoUri)

                    val mediaController = MediaController(ctx)
                    mediaController.setAnchorView(this)
                    setMediaController(mediaController)

                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        start()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver al inicio")
        }
    }
}


@Composable
fun ProfileSelectionScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profiles by profileViewModel.profiles.collectAsState()
    val context = LocalContext.current

    // Cargar perfiles al entrar
    LaunchedEffect(Unit) {
        profileViewModel.loadProfiles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Selecciona un perfil",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn {
            items(profiles) { profile ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            // Guardar perfil seleccionado en SharedPreferences o en ViewModel
                            ProfileViewModel.SelectedProfile.current = profile
                            navController.navigate("home") {
                                popUpTo("profileSelection") { inclusive = true }
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar circular
                        if (profile.avatarUrl != null) {
                            AsyncImage(
                                model = profile.avatarUrl,
                                contentDescription = profile.name,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            // Si no hay avatar, mostrar círculo gris con inicial
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.Gray)
                            ) {
                                Text(
                                    text = profile.name.firstOrNull()?.toString() ?: "",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))
                        Text(profile.name, color = Color.White, fontSize = 18.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // Navegar a la pantalla para crear un nuevo perfil
                navController.navigate("createProfile")
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1DB954),
                contentColor = Color.White
            )
        ) {
            Text("Añadir nuevo perfil")
        }
    }
}

@Composable
fun CreateProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel()
) {
    var profileName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Crear nuevo perfil",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = profileName,
            onValueChange = { profileName = it },
            label = { Text("Nombre del perfil") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.Red,
                focusedBorderColor = Color.Red,
                unfocusedBorderColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (profileName.isBlank()) {
                    errorMessage = "Ingrese un nombre"
                    return@Button
                }

                profileViewModel.addProfile(profileName)

                // Volver a la pantalla de selección de perfiles
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1DB954),
                contentColor = Color.White
            )
        ) {
            Text("Crear Perfil")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mostrar mensaje de error
        errorMessage?.let {
            Text(text = it, color = Color.Red)
        }
    }
}


@Preview
@Composable
fun PreviewTexts(){
    //AppNavigation()
    HomeScreen(navController = rememberNavController())
}


