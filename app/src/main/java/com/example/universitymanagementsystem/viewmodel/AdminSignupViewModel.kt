package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.AdminEntity
import com.example.universitymanagementsystem.data.repository.AdminRepository
import kotlinx.coroutines.launch
import java.util.UUID

class AdminSignupViewModel(application: Application) :
    AndroidViewModel(application) {

    private val adminDao =
        AppDatabase.getDatabase(application).adminDao()

    private val repository = AdminRepository(adminDao)

    fun registerAdmin(
        name: String,
        email: String,
        department: String,
        password: String,
        onSuccess: () -> Unit,
        onDuplicate: () -> Unit,
        onDepartmentExists: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {

            // 1️⃣ Check duplicate email (offline + online)
            if (repository.isAdminExists(email)) {
                onDuplicate()
                return@launch
            }

            // 2️⃣ Check if department already has an HOD
            if (repository.isDepartmentHasHOD(department)) {
                onDepartmentExists()
                return@launch
            }

            // 3️⃣ Create AdminEntity
            val admin = AdminEntity(
                adminId = UUID.randomUUID().toString(),
                name = name,
                email = email,
                department = department,
                password = password
            )

            // 4️⃣ Save Room + Firebase
            val result = repository.registerAdmin(admin)

            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}
