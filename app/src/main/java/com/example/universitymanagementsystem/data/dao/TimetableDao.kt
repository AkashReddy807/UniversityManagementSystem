package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.TimetableEntity
import com.example.universitymanagementsystem.data.model.FacultyTimetableEntry

@Dao
interface TimetableDao {

    /* ---------- INSERT / UPDATE (save_timetable.php equivalent) ---------- */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(entity: TimetableEntity)

    /* ---------- LOAD TIMETABLE ---------- */
    @Query(
        """
        SELECT * FROM timetable
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
        ORDER BY day, timeSlot
    """
    )
    suspend fun getTimetable(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<TimetableEntity>

    /* ---------- CHECK FACULTY CONFLICT ---------- */
    @Query(
        """
        SELECT * FROM timetable
        WHERE faculty = :faculty
        AND day = :day
        AND timeSlot = :timeSlot
        AND NOT (
            semester = :semester
            AND classType = :classType
            AND room = :room
            AND department = :department
        )
        LIMIT 1
    """
    )
    suspend fun checkFacultyConflict(
        faculty: String,
        day: String,
        timeSlot: String,
        semester: String,
        classType: String,
        room: String,
        department: String
    ): TimetableEntity?

    /* ---------- CLEAR TIMETABLE (END SEMESTER) ---------- */
    @Query(
        """
        DELETE FROM timetable
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """
    )
    suspend fun clearTimetable(
        semester: String,
        classType: String,
        room: String,
        department: String
    )

    /* ---------- LOAD FACULTY TIMETABLE (PHP EQUIVALENT) ---------- */
    @Query(
        """
        SELECT 
            day,
            timeSlot,
            subject,
            semester,
            classType,
            room,
            twoSections,
            department
        FROM timetable
WHERE faculty LIKE '%' || :faculty || '%'
        ORDER BY 
            CASE day
                WHEN 'Monday' THEN 1
                WHEN 'Tuesday' THEN 2
                WHEN 'Wednesday' THEN 3
                WHEN 'Thursday' THEN 4
                WHEN 'Friday' THEN 5
                WHEN 'Saturday' THEN 6
            END,
            timeSlot
    """
    )
    suspend fun getFacultyTimetable(
        faculty: String
    ): List<com.example.universitymanagementsystem.data.model.FacultyTimetableEntry>

    @Query("""
    SELECT room FROM timetable
    WHERE semester = :semester
    AND classType = :classType
    AND department = :department
    LIMIT 1
""")
    suspend fun getRoomForClass(
        semester: String,
        classType: String,
        department: String
    ): String?

}