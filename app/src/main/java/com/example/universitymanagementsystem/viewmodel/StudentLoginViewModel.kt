package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.StudentEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class StudentLoginViewModel(application: Application) : AndroidViewModel(application) {

    private val studentDao = AppDatabase.getDatabase(application).studentDao()
    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Authenticates student using unique Roll Number and Password.
     * Prioritizes cloud sync to handle cross-device logins.
     */
    fun loginStudent(
        roll: String,
        password: String,
        onSuccess: (String, String, String) -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                // 1. Attempt Cloud Sync first to get the latest student profile
                val snapshot = firestore.collection("students")
                    .whereEqualTo("rollNumber", roll)
                    .whereEqualTo("password", password)
                    .get()
                    .await()

                if (!snapshot.isEmpty) {
                    val doc = snapshot.documents.first()
                    val student = StudentEntity(
                        name = doc.getString("name") ?: "",
                        rollNumber = doc.getString("rollNumber") ?: "",
                        email = doc.getString("email") ?: "",
                        department = doc.getString("department") ?: "",
                        course = doc.getString("course") ?: "",
                        yearSem = doc.getString("yearSem") ?: "",
                        password = doc.getString("password") ?: ""
                    )
                    
                    // Cache locally for offline access
                    studentDao.insertStudent(student)
                    
                    onSuccess(student.name, student.rollNumber, student.department)
                    return@launch
                }

                // 2. Fallback to local SQLite if offline or not in cloud results
                val localStudent = studentDao.loginStudent(roll, password)
                if (localStudent != null) {
                    onSuccess(localStudent.name, localStudent.rollNumber, localStudent.department)
                } else {
                    onError()
                }

            } catch (e: Exception) {
                // Network error, try local
                val localStudent = studentDao.loginStudent(roll, password)
                if (localStudent != null) {
                    onSuccess(localStudent.name, localStudent.rollNumber, localStudent.department)
                } else {
                    onError()
                }
            }
        }
    }
}
