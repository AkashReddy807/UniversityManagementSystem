package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admin_table")
data class AdminEntity(
    @PrimaryKey
    val adminId: String,        // ✅ STRING PRIMARY KEY (NO autoGenerate)
    val name: String,
    val email: String,
    val department: String,
    val password: String
)
