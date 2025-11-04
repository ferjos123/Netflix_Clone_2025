package com.example.practica.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica.Data.RetrofitInstance
import com.example.practica.Models.SerieDetailResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SeriesDetailViewModel : ViewModel() {

    private val _serieDetail = MutableStateFlow<SerieDetailResponse?>(null)
    val serieDetail: StateFlow<SerieDetailResponse?> = _serieDetail

    fun loadSeriesDetails(serieId: Int, apiKey: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getSeriesDetail(serieId, apiKey, "es-ES")
                _serieDetail.value = response
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

