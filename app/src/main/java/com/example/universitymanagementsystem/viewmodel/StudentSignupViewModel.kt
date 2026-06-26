package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.StudentEntity
import com.example.universitymanagementsystem.data.repository.StudentRepository
import kotlinx.coroutines.launch
class StudentSignupViewModel(application: Application) :
    AndroidViewModel(application) {

    private val studentDao =
        AppDatabase.getDatabase(application).studentDao()

    private val repository = StudentRepository(studentDao)

    fun registerStudent(
        student: StudentEntity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {

            // 🔍 Check duplicate in Room + Firebase
            val exists = repository.isStudentExists(student.rollNumber)
            if (exists) {
                onError("Student already exists")
                return@launch
            }

            // 📝 Register
            val result = repository.registerStudent(student)

            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun syncStudents() {
        viewModelScope.launch {
            repository.syncFromFirebase()
        }
    }
}
