package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.FacultyEntity
import com.example.universitymanagementsystem.data.repository.FacultyRepository
import kotlinx.coroutines.launch
class FacultyLoginViewModel(application: Application) :
    AndroidViewModel(application) {

    private val facultyDao =
        AppDatabase.getDatabase(application).facultyDao()

    private val repository = FacultyRepository(facultyDao)

    fun loginFaculty(
        email: String,
        password: String,
        onSuccess: (FacultyEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val faculty = repository.loginFaculty(email, password)

            if (faculty != null) {
                onSuccess(faculty)
            } else {
                onError("Invalid email or password")
            }
        }
    }
}
