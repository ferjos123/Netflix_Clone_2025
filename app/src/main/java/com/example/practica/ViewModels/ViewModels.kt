package com.example.practica.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica.Data.RetrofitInstance
import com.example.practica.Models.Movie
import com.example.practica.Models.Cast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovieDetailViewModel : ViewModel() {

    private val _movieDetail = MutableStateFlow<Movie?>(null)
    val movieDetail: StateFlow<Movie?> = _movieDetail

    private val _castList = MutableStateFlow<List<Cast>>(emptyList())
    val castList: StateFlow<List<Cast>> = _castList

    fun loadMovieDetails(movieId: Int, apiKey: String) {
        viewModelScope.launch {
            try {
                // Llamadas a Retrofit
                val movie = RetrofitInstance.api.getMovieDetails(movieId, apiKey, "es-ES")
                val credits = RetrofitInstance.api.getMovieCredits(movieId, apiKey, "es-ES")

                // Actualizar states
                _movieDetail.value = movie
                _castList.value = credits.cast
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}


