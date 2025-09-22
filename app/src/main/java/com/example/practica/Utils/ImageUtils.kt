package com.example.practica.Utils

fun getProfileUrl(path: String?): String? {
    return path?.let { "https://image.tmdb.org/t/p/w185$it" }
}