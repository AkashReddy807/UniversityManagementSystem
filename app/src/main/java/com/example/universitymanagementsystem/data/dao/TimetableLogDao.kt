package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.TimetableLogEntity

@Dao
interface TimetableLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: TimetableLogEntity)

    @Query("SELECT room FROM timetable_log WHERE semester = :semester AND classType = :classType AND department = :department LIMIT 1")
    suspend fun getRoom(semester: String, classType: String, department: String): String?

    @Query("SELECT * FROM timetable_log WHERE semester = :semester AND classType = :classType AND room = :room LIMIT 1")
    suspend fun exactMatch(semester: String, classType: String, room: String): TimetableLogEntity?

    @Query("SELECT * FROM timetable_log WHERE room = :room AND (semester != :semester OR classType != :classType) LIMIT 1")
    suspend fun roomConflict(semester: String, classType: String, room: String): TimetableLogEntity?

    @Query("SELECT * FROM timetable_log WHERE semester = :semester AND classType = :classType AND room != :room LIMIT 1")
    suspend fun semClassConflict(semester: String, classType: String, room: String): TimetableLogEntity?
}
