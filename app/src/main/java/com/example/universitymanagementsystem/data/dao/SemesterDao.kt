package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.SemesterEntity

@Dao
interface SemesterDao {

    /* ---------------- SAVE / UPDATE SEMESTER ---------------- */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSemester(entity: SemesterEntity)

    /* ---------------- GET SEMESTER ROW ---------------- */
    @Query(
        """
        SELECT * FROM semester_dates
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
        LIMIT 1
        """
    )
    suspend fun getSemester(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): SemesterEntity?

    /* ---------------- GET START DATE ONLY ---------------- */
    @Query(
        """
        SELECT startDate FROM semester_dates
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
        LIMIT 1
        """
    )
    suspend fun getStartDate(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): String?

    /* ---------------- DELETE SEMESTER (END SEMESTER) ---------------- */
    @Query(
        """
        DELETE FROM semester_dates
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
        """
    )
    suspend fun deleteSemester(
        semester: String,
        classType: String,
        room: String,
        department: String
    )
}
