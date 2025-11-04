package com.example.practica.Screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.practica.ViewModels.ProfileViewModel

@Composable
fun ProfileSelectionScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profiles by profileViewModel.profiles.collectAsState()

    LaunchedEffect(Unit) {
        profileViewModel.loadProfiles()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Título estilo Netflix
        Text(
            text = "¿Quién está viendo?",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        // GRID DE PERFILES
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(profiles.chunked(2)) { rowProfiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowProfiles.forEach { profile ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(8.dp)
                                .clickable {
                                    ProfileViewModel.SelectedProfile.current = profile
                                    navController.navigate("home") {
                                        popUpTo("profileSelection") { inclusive = true }
                                    }
                                }
                        ) {
                            // Avatar estilo Netflix
                            Card(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                            ) {
                                if (profile.avatarUrl != null) {
                                    AsyncImage(
                                        model = profile.avatarUrl,
                                        contentDescription = profile.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            profile.name.firstOrNull()?.toString() ?: "",
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = profile.name,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))


        Text(
            text = "Añadir perfil",
            color = Color.Gray,
            modifier = Modifier
                .clickable { navController.navigate("createProfile") }
                .padding(12.dp),
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(16.dp))


        Text(
            text = "Cerrar sesión",
            color = Color(0xFFB0B0B0),
            fontSize = 14.sp,
            modifier = Modifier
                .clickable {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true } // limpiar backstack
                    }
                }
                .padding(top = 8.dp)
        )
    }
}
