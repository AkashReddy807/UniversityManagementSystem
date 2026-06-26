package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "face_data")
data class FaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rollNumber: String,
    val embedding: String // Encrypted AES-GCM string
)
