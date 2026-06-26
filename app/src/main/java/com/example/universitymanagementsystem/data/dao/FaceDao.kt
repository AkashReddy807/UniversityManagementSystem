package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.FaceEntity

@Dao
interface FaceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFace(face: FaceEntity)

    @Query("SELECT * FROM face_data")
    suspend fun getAllFaces(): List<FaceEntity>

    @Query("DELETE FROM face_data")
    suspend fun clearAll()

}
