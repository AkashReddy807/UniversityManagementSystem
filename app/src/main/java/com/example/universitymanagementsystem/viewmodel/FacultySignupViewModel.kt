package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.FacultyEntity
import com.example.universitymanagementsystem.data.repository.FacultyRepository
import kotlinx.coroutines.launch
import java.util.UUID

class FacultySignupViewModel(application: Application) :
    AndroidViewModel(application) {

    private val facultyDao =
        AppDatabase.getDatabase(application).facultyDao()

    private val repository = FacultyRepository(facultyDao)

    fun registerFaculty(
        name: String,
        email: String,
        department: String,
        password: String,
        onSuccess: () -> Unit,
        onDuplicate: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {

            // 1️⃣ Duplicate check (offline)
            if (repository.isFacultyExists(email)) {
                onDuplicate()
                return@launch
            }

            // 2️⃣ Create FacultyEntity
            val faculty = FacultyEntity(
                facultyId = UUID.randomUUID().toString(),
                name = name,
                email = email,
                department = department,
                password = password
            )

            // 3️⃣ Save Room + Firebase
            val result = repository.registerFaculty(faculty)

            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}
