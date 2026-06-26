package com.example.universitymanagementsystem.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.universitymanagementsystem.data.dao.AdminDao
import com.example.universitymanagementsystem.data.dao.AttendanceDao
import com.example.universitymanagementsystem.data.dao.BiometricAttendanceDao
import com.example.universitymanagementsystem.data.dao.FaceDao
import com.example.universitymanagementsystem.data.dao.FacultyAssignmentDao
import com.example.universitymanagementsystem.data.dao.FacultyDao
import com.example.universitymanagementsystem.data.dao.SemesterDao
import com.example.universitymanagementsystem.data.dao.StudentDao
import com.example.universitymanagementsystem.data.dao.StudentsDao
import com.example.universitymanagementsystem.data.dao.SubjectDao
import com.example.universitymanagementsystem.data.dao.TimetableDao
import com.example.universitymanagementsystem.data.dao.TimetableLogDao
import com.example.universitymanagementsystem.data.entity.AdminEntity
import com.example.universitymanagementsystem.data.entity.AttendanceEntity
import com.example.universitymanagementsystem.data.entity.BiometricAttendanceEntity
import com.example.universitymanagementsystem.data.entity.FacultyEntity
import com.example.universitymanagementsystem.data.entity.TimetableLogEntity
import com.example.universitymanagementsystem.data.entity.SubjectEntity
import com.example.universitymanagementsystem.data.entity.FacultyAssignmentEntity
import com.example.universitymanagementsystem.data.entity.StudentEntity
import com.example.universitymanagementsystem.data.entity.SemesterEntity
import com.example.universitymanagementsystem.data.entity.TimetableEntity
import com.example.universitymanagementsystem.data.entity.StudentsEntity
import com.example.universitymanagementsystem.data.entity.FaceEntity
import android.util.Log // Import Log

@Database(
    entities = [
        AdminEntity::class,
        FacultyEntity::class,
        TimetableLogEntity::class,
        SubjectEntity::class,
        FacultyAssignmentEntity::class ,
        StudentEntity::class,
        SemesterEntity::class,
        StudentsEntity::class,
        TimetableEntity::class,
        AttendanceEntity::class,
        FaceEntity::class,
        BiometricAttendanceEntity::class

    ],
    version = 27,
    exportSchema = false
)


abstract class AppDatabase : RoomDatabase() {

    abstract fun adminDao(): AdminDao
    abstract fun facultyDao(): FacultyDao
    abstract fun timetableLogDao(): TimetableLogDao
    abstract fun subjectDao(): SubjectDao
    abstract fun facultyAssignmentDao(): FacultyAssignmentDao
    abstract fun studentDao(): StudentDao
    abstract fun semesterDao(): SemesterDao
    abstract fun timetableDao(): TimetableDao
    abstract fun studentsDao(): StudentsDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun faceDao(): FaceDao

    abstract fun  biometricAttendanceDao(): BiometricAttendanceDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = try {
                    Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "university_database"
                    )
                        .fallbackToDestructiveMigration()
                        .build()
                } catch (e: Exception) {
                    Log.e("AppDatabase", "Database creation failed", e)
                    throw e // Re-throw to ensure crash is visible in Logcat
                }

                INSTANCE = instance
                instance
            }
        }
    }
}
