package com.example.universitymanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminLoginViewModel(application: Application) :
    AndroidViewModel(application) {

    private val adminDao =
        AppDatabase.getDatabase(application).adminDao()

    private val repository = AdminRepository(adminDao)

    fun loginAdmin(
        email: String,
        password: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val admin = repository.loginAdmin(email, password)

            if (admin != null) {
                onSuccess(admin.department)
            } else {
                onError("Invalid email or password")
            }
        }
    }
}
