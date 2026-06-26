package com.example.universitymanagementsystem.data.model

data class StudentsAuthFirebaseModel(
    val name: String = "",
    val rollNumber: String = "",
    val email: String = "",
    val department: String = "",
    val course: String = "",
    val yearSem: String = "",
    val password: String = ""   // (later you can hash)
)
