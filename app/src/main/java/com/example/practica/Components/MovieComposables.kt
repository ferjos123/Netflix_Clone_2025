package com.example.practica.Components

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import com.example.practica.Models.Movie
import com.example.practica.Data.RetrofitInstance
import com.example.practica.Data.ApiKeys
import com.example.practica.Models.Cast
import com.example.practica.Utils.getProfileUrl
import kotlinx.coroutines.launch

@Composable
fun MoviesRow(
    title: String,
    fetchMovies: suspend () -> List<Movie>,   // 👈 función que obtiene las pelis
    onMovieClick: (Movie) -> Unit
) {
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(title) {
        scope.launch {
            try {
                movies = fetchMovies()
            } catch (e: Exception) {
                Log.e("MoviesRow", "Error fetching movies: ${e.message}", e)
                error = e.message ?: "Error desconocido"
            } finally {
                isLoading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 18.sp,
            color = Color.White,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        when {
            isLoading -> Text("Cargando...", color = Color.Gray, modifier = Modifier.padding(start = 8.dp))
            error != null -> Text("Error: $error", color = Color.Red, modifier = Modifier.padding(start = 8.dp))
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(movies) { movie ->
                    MovieItem(movie = movie, onClick = { onMovieClick(movie) })
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie, onClick: () -> Unit) {
    val posterUrl = movie.poster_path?.let { "https://image.tmdb.org/t/p/w500$it" }
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .width(130.dp)
            .height(220.dp)
            .clickable {
                onClick()
                Toast.makeText(context, movie.title ?: "Sin título", Toast.LENGTH_SHORT).show()
            },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black // 🔹 fondo oscuro
        )
    ) {
        Column {
            if (posterUrl != null) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500${movie.poster_path}",
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(8.dp)
                ) {
                    Text("No image", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = movie.title ?: "Sin título",
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }

}
@Composable
fun CastItem(cast: Cast) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .width(100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = "https://image.tmdb.org/t/p/w200${cast.profile_path ?: ""}",
            contentDescription = cast.name,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = cast.name ?: "Desconocido",
            color = Color.White,
            fontSize = 12.sp
        )
    }
}


