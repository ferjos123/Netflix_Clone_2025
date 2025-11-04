package com.example.practica.Models

data class SeriesResponse(
    val page: Int,
    val results: List<Serie>
)

data class Serie(
    val id: Int,
    val name: String?,
    val poster_path: String?,
    val overview: String?
)

data class SerieDetailResponse(
    val id: Int,
    val name: String?,
    val overview: String?,
    val poster_path: String?,
    val first_air_date: String?,
    val number_of_seasons: Int?,
    val number_of_episodes: Int?,
    val vote_average: Double?
)
