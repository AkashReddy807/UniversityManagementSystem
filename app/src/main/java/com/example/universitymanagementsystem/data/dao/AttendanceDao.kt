package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.AttendanceEntity
import com.example.universitymanagementsystem.data.model.AttendanceDetail
import com.example.universitymanagementsystem.data.model.AttendanceSummary
import com.example.universitymanagementsystem.data.model.SavedAttendance

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Query("""
        SELECT roll_no, attendance_status 
        FROM attendance
        WHERE faculty = :faculty
          AND semester = :semester
          AND classType = :classType
          AND subject = :subject
          AND date = :date
    """)
    suspend fun getSavedAttendance(
        faculty: String,
        semester: String,
        classType: String,
        subject: String,
        date: String
    ): List<SavedAttendance>
    /* ===== SUMMARY (like get_attendance.php) ===== */
    @Query("""
        SELECT 
            subject AS subject,
            faculty AS faculty,
            SUM(CASE WHEN attendance_status = 'present' THEN 1 ELSE 0 END) AS attended,
            COUNT(*) AS total
        FROM attendance
        WHERE roll_no = :roll
        GROUP BY subject, faculty
        ORDER BY subject
    """)
    suspend fun getAttendanceSummary(
        roll: String
    ): List<AttendanceSummary>

    /* ===== DETAILS ===== */
    @Query("""
        SELECT 
            date AS date,
            attendance_status AS attendance_status
        FROM attendance
        WHERE roll_no = :roll
          AND subject = :subject
          AND faculty = :faculty
        ORDER BY date ASC
    """)
    suspend fun getAttendanceDetails(
        roll: String,
        subject: String,
        faculty: String
    ): List<AttendanceDetail>

    @Query("""
    DELETE FROM attendance
    WHERE faculty = :faculty
      AND semester = :semester
      AND classType = :classType
      AND subject = :subject
      AND date = :date
""")
    suspend fun clearForSession(
        faculty: String,
        semester: String,
        classType: String,
        subject: String,
        date: String
    )

}
