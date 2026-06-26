package com.example.universitymanagementsystem.data.firebase

data class AdminFirebaseModel(
    val adminId: String = "",
    val name: String = "",
    val email: String = "",
    val department: String = "",
    val password: String = "",   // (Later you can remove & use FirebaseAuth)
    val createdAt: Long = System.currentTimeMillis()
)
