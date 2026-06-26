package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FacultySession(
    val name: String = "",
    val department: String = "",
    val email: String = ""
)

class FacultySessionViewModel : ViewModel() {

    private val _faculty = MutableStateFlow(FacultySession())
    val faculty = _faculty.asStateFlow()

    fun setFaculty(name: String, department: String, email: String) {
        _faculty.value = FacultySession(name, department, email)
    }

    fun clear() {
        _faculty.value = FacultySession()
    }
}
