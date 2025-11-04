package com.example.practica.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.practica.Components.BottomNav
import com.example.practica.Components.MoviesRow
import com.example.practica.Components.MyImageGames
import com.example.practica.Components.MyImageHome
import com.example.practica.Components.MyImageNew
import com.example.practica.Components.MyImagePerfil
import com.example.practica.Components.SeriesRow
import com.example.practica.Data.ApiKeys
import com.example.practica.Data.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: androidx.navigation.NavController) {
    var searchQuery by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        // 🔹 Contenido scrollable
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 70.dp) // espacio para el menú inferior
        ) {

            item {
                // Top Bar estilo Netflix
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Text("Netflix", color = Color.Red)
                    },
                    actions = {
                        IconButton(onClick = { /* abrir buscador */ }) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.White)
                        }
                        IconButton(onClick = {
                            navController.navigate("profileSelection")
                        }) {
                            Icon(Icons.Default.Person, contentDescription = "Perfil", tint = Color.White)
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar...", color = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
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
            }

            // 🔹 Carruseles
            item {
                MoviesRow(
                    title = "Lo más popular",
                    fetchMovies = { RetrofitInstance.api.getPopularMovies(ApiKeys.TMDB_API_KEY).results },
                    searchQuery = searchQuery,
                    onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
                )
            }

            item {
                MoviesRow(
                    title = "Tendencias hoy",
                    fetchMovies = { RetrofitInstance.api.getTrendingMovies(ApiKeys.TMDB_API_KEY).results },
                    searchQuery = searchQuery,
                    onMovieClick = { movie -> navController.navigate("movieDetail/${movie.id}") }
                )
            }

            item {
                SeriesRow(
                    title = "Series populares",
                    fetchSeries = { RetrofitInstance.api.getPopularSeries(ApiKeys.TMDB_API_KEY, "es-ES").results },
                    searchQuery = searchQuery,
                    onSerieClick = { serie -> navController.navigate("serieDetail/${serie.id}") }
                )
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        BottomNav(navController = navController)

    }
}
