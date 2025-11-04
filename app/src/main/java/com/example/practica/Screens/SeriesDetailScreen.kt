package com.example.practica.Screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.practica.BuildConfig
import com.example.practica.Components.BottomNav
import com.example.practica.ViewModels.SeriesDetailViewModel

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
//        Button(
//            onClick = {
//                navController.popBackStack()
//            },
//            modifier = Modifier.fillMaxWidth(),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Color.DarkGray,
//                contentColor = Color.White
//            )
//        ) {
//            Text("Volver")
//        }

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
    BottomNav(navController = navController)
}