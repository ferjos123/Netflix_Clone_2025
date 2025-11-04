package com.example.practica.ViewModels

import androidx.lifecycle.ViewModel
import com.example.practica.Models.Profile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val _profiles = MutableStateFlow<List<Profile>>(emptyList())
    val profiles: StateFlow<List<Profile>> = _profiles

    // 🔹 Cargar perfiles del usuario
    fun loadProfiles() {
        val userId = auth.currentUser?.uid ?: return
        val profilesRef = db.child("users").child(userId).child("profiles")

        profilesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profileList = snapshot.children.mapNotNull { it.getValue(Profile::class.java)?.copy(id = it.key ?: "") }
                _profiles.value = profileList
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejar error si es necesario
            }
        })
    }

    // 🔹 Agregar nuevo perfil
    fun addProfile(name: String, avatarUrl: String? = null) {
        val userId = auth.currentUser?.uid ?: return
        val profilesRef = db.child("users").child(userId).child("profiles")
        val newProfileRef = profilesRef.push()
        val profile = Profile(id = newProfileRef.key ?: "", name = name, avatarUrl = avatarUrl)
        newProfileRef.setValue(profile)
    }

    object SelectedProfile {
        var current: Profile? = null
    }

}
