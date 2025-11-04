package com.example.practica.Models

data class MovieResponse(
    val page: Int,
    val results: List<Movie>
)

data class Movie(
    val id: Int,
    val title: String?,
    val poster_path: String?,
    val overview: String?
){
    // Constructor vacío requerido por Firebase
    constructor() : this(0, null, null, null)
}

data class Credits(
    val cast: List<Cast>,
    val crew: List<Crew>
)

data class Cast(
    val name: String,
    val character: String,
    val profile_path: String?
)

data class Crew(
    val name: String,
    val job: String
)
