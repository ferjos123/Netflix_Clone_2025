package com.example.practica.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica.Models.Movie
import com.example.practica.ViewModels.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {

    private val _favorites = MutableStateFlow<List<Movie>>(emptyList())
    val favorites: StateFlow<List<Movie>> = _favorites

    private val db = FirebaseDatabase.getInstance().getReference("favorites")
    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

    /**
     * 🔹 Cargar favoritos del perfil actualmente seleccionado
     */
    fun loadFavorites() {
        val profileId = ProfileViewModel.SelectedProfile.current?.id ?: return

        db.child(userId).child(profileId).get().addOnSuccessListener { snapshot ->
            val favList = mutableListOf<Movie>()
            for (child in snapshot.children) {
                val movie = child.getValue(Movie::class.java)
                movie?.let { favList.add(it) }
            }
            _favorites.value = favList
        }
    }

    /**
     * 🔹 Agregar película a favoritos del perfil activo
     */
    fun addToFavorites(movie: Movie) {
        val profileId = ProfileViewModel.SelectedProfile.current?.id ?: return

        viewModelScope.launch {
            db.child(userId).child(profileId).child(movie.id.toString()).setValue(movie)
                .addOnSuccessListener {
                    val updatedList = _favorites.value.toMutableList()
                    if (!updatedList.any { it.id == movie.id }) {
                        updatedList.add(movie)
                        _favorites.value = updatedList
                    }
                }
        }
    }

    /**
     * 🔹 Eliminar película de favoritos del perfil activo
     */
    fun removeFromFavorites(movieId: Int) {
        val profileId = ProfileViewModel.SelectedProfile.current?.id ?: return

        viewModelScope.launch {
            db.child(userId).child(profileId).child(movieId.toString()).removeValue()
                .addOnSuccessListener {
                    _favorites.value = _favorites.value.filterNot { it.id == movieId }
                }
        }
    }

    /**
     * 🔹 Verificar si una película está en favoritos
     */
    fun isFavorite(movieId: Int): Boolean {
        return _favorites.value.any { it.id == movieId }
    }
}
