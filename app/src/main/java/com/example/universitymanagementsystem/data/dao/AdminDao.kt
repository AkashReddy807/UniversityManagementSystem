package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.AdminEntity

@Dao
interface AdminDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmin(admin: AdminEntity)

    // ✅ LOGIN QUERY
    @Query("""
SELECT * FROM admin_table
WHERE TRIM(LOWER(email)) = TRIM(LOWER(:email))
AND TRIM(password) = TRIM(:password)
LIMIT 1
""")
    suspend fun loginAdmin(
        email: String,
        password: String
    ): AdminEntity?


    @Query("SELECT * FROM admin_table")
    suspend fun getAllAdmins(): List<AdminEntity>

    @Query("SELECT * FROM admin_table WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getAdminByEmail(email: String): AdminEntity?

    @Query("SELECT * FROM admin_table WHERE LOWER(department) = LOWER(:department) LIMIT 1")
    suspend fun getAdminByDepartment(department: String): AdminEntity?

}
