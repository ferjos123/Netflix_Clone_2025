package com.example.practica.Data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase


object AuthRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Error al iniciar sesión")
                }
            }
    }

    fun register(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Guardar datos adicionales en Realtime Database
                    val userId = auth.currentUser?.uid ?: ""
                    val database = FirebaseDatabase.getInstance().reference
                    val userMap = mapOf(
                        "name" to name,
                        "email" to email
                    )
                    database.child("users").child(userId).setValue(userMap)
                        .addOnCompleteListener { dbTask ->
                            if (dbTask.isSuccessful) {
                                onResult(true, null)
                            } else {
                                onResult(false, dbTask.exception?.localizedMessage ?: "Error al guardar en DB")
                            }
                        }
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Error al registrar")
                }
            }
    }

}
