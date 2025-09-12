package com.example.tareasem04

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tareasem04.ui.theme.TareaSem04Theme
import com.example.tareasem04.Clases.Cancion
import com.google.firebase.database.*

class MainActivity : ComponentActivity() {
    private val canciones = mutableStateListOf<Cancion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = com.google.firebase.Firebase.database
        val cancionesRef = database.getReference("canciones")

        val listaCanciones = listOf(
            Cancion("Bohemian Rhapsody", "Queen"),
            Cancion("Imagine", "John Lennon"),
            Cancion("Billie Jean", "Michael Jackson")
        )

        cancionesRef.setValue(listaCanciones)


        cancionesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                canciones.clear()
                for (child in snapshot.children) {
                    val cancion = child.getValue(Cancion::class.java)
                    if (cancion != null) {
                        canciones.add(cancion)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejo de error
            }
        })

        setContent {
            TareaSem04Theme  {
                CancionesScreen(canciones)
            }
        }
    }

    @Composable
    fun CancionesScreen(canciones: List<Cancion>) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            if (canciones.isEmpty()) {
                // 🔹 Mensaje cuando no hay canciones (para que no veas pantalla en blanco)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text("No hay canciones disponibles")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    items(canciones) { cancion ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = cancion.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = cancion.artista,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
