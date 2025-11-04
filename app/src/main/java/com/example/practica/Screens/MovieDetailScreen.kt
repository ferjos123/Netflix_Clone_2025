package com.example.practica.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.practica.BuildConfig
import com.example.practica.Components.BottomNav
import com.example.practica.Components.CastItem
import com.example.practica.ViewModels.FavoritesViewModel
import com.example.practica.ViewModels.MovieDetailViewModel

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
//        Button(
//            onClick = { navController.popBackStack() },
//            modifier = Modifier.fillMaxWidth(),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Color.DarkGray,
//                contentColor = Color.White
//            )
//        ) {
//            Text("Volver")
//        }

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
    BottomNav(navController = navController)
}