package com.example.universitymanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universitymanagementsystem.data.entity.AdminEntity
import com.example.universitymanagementsystem.data.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: AdminRepository
) : ViewModel() {

    fun signupAdmin(admin: AdminEntity) {
        viewModelScope.launch {
            repository.registerAdmin(admin)
        }
    }

    fun loginAdmin(
        email: String,
        password: String,
        onResult: (AdminEntity?) -> Unit
    ) {
        viewModelScope.launch {
            val admin = repository.loginAdmin(email, password)
            onResult(admin)
        }
    }
}
