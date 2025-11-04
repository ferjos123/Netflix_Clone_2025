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
import com.example.practica.Models.Serie
import com.example.practica.Utils.getProfileUrl
import kotlinx.coroutines.launch

@Composable
fun MoviesRow(
    title: String,
    fetchMovies: suspend () -> List<Movie>,
    searchQuery: String = "",
    onMovieClick: (Movie) -> Unit
) {
    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    // Traer películas solo una vez
    LaunchedEffect(Unit) {
        try {
            movies = fetchMovies()
        } catch (e: Exception) {
            e.printStackTrace()
            error = e.message ?: "Error desconocido"
        } finally {
            isLoading = false
        }
    }

    // Filtrar en memoria
    val filtered = remember(movies, searchQuery) {
        if (searchQuery.isBlank()) {
            movies
        } else {
            movies.filter { it.title.orEmpty().contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        when {
            isLoading -> Text("Cargando...", color = Color.Gray, modifier = Modifier.padding(16.dp))
            error != null -> Text("Error: $error", color = Color.Red, modifier = Modifier.padding(16.dp))
            filtered.isEmpty() -> Text("No hay resultados", color = Color.Gray, modifier = Modifier.padding(16.dp))
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { movie ->
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { onMovieClick(movie) }
                    ) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.poster_path}",
                            contentDescription = movie.title.orEmpty(),
                            modifier = Modifier
                                .height(180.dp)
                                .width(120.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = movie.title.orEmpty(),
                            color = Color.White,
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier.width(120.dp)
                        )
                    }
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

//series
@Composable
fun SeriesRow(
    title: String,
    fetchSeries: suspend () -> List<Serie>,
    searchQuery: String = "",
    onSerieClick: (Serie) -> Unit
) {
    var series by remember { mutableStateOf<List<Serie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    // Traemos la lista UNA VEZ cuando el composable entra en escena
    LaunchedEffect(Unit) {
        try {
            series = fetchSeries()
        } catch (e: Exception) {
            e.printStackTrace()
            error = e.message ?: "Error desconocido"
        } finally {
            isLoading = false
        }
    }

    // Filtrado en memoria; se recalcula solo cuando cambian `series` o `searchQuery`
    val filtered = remember(series, searchQuery) {
        if (searchQuery.isBlank()) {
            series
        } else {
            series.filter { it.name.orEmpty().contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        when {
            isLoading -> Text("Cargando...", color = Color.Gray, modifier = Modifier.padding(16.dp))
            error != null -> Text("Error: $error", color = Color.Red, modifier = Modifier.padding(16.dp))
            filtered.isEmpty() -> Text("No hay resultados", color = Color.Gray, modifier = Modifier.padding(16.dp))
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { serie ->
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { onSerieClick(serie) }
                    ) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${serie.poster_path}",
                            contentDescription = serie.name.orEmpty(),
                            modifier = Modifier
                                .height(180.dp)
                                .width(120.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = serie.name.orEmpty(),
                            color = Color.White,
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }
            }
        }
    }
}




