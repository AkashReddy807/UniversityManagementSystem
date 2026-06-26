package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.AdminDao
import com.example.universitymanagementsystem.data.entity.AdminEntity
import com.example.universitymanagementsystem.data.firebase.AdminFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val adminDao: AdminDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val adminCollection = firestore.collection("admins")

    /* ---------------- SIGN UP ---------------- */
    suspend fun registerAdmin(admin: AdminEntity): Result<Unit> {
        return try {
            // 1️⃣ Save OFFLINE (Room)
            adminDao.insertAdmin(admin)

            // 2️⃣ Save ONLINE (Firebase)
            val firebaseAdmin = AdminFirebaseModel(
                adminId = admin.adminId,
                name = admin.name,
                email = admin.email,
                department = admin.department,
                password = admin.password
            )

            adminCollection
                .document(admin.email.lowercase()) // 🔥 UNIQUE
                .set(firebaseAdmin)

            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("ADMIN_INSERT", "Insert failed", e)
            Result.failure(e)
        }

    }

    /* ---------------- LOGIN ---------------- */
    suspend fun loginAdmin(
        email: String,
        password: String
    ): AdminEntity? {
        // 1️⃣ Try from Room (offline)
        val localAdmin = adminDao.loginAdmin(email, password)
        if (localAdmin != null) return localAdmin

        // 2️⃣ If not found, fetch from Firebase
        return try {
            val snapshot = adminCollection
                .document(email.lowercase())
                .get()
                .await()

            if (!snapshot.exists()) return null

            val firebaseAdmin = snapshot.toObject(AdminFirebaseModel::class.java)
                ?: return null

            // Check password
            if (firebaseAdmin.password != password) return null

            val entity = AdminEntity(
                adminId = firebaseAdmin.adminId,
                name = firebaseAdmin.name,
                email = firebaseAdmin.email,
                department = firebaseAdmin.department,
                password = firebaseAdmin.password
            )

            // 3️⃣ Save back to Room for offline use
            adminDao.insertAdmin(entity)

            entity
        } catch (e: Exception) {
            null
        }
    }

    /* ---------------- CHECK DUPLICATE EMAIL ---------------- */
    suspend fun isAdminExists(email: String): Boolean {

        // 1️⃣ Check Room
        if (adminDao.getAdminByEmail(email) != null) return true

        // 2️⃣ Check Firebase
        return try {
            val snapshot = adminCollection
                .document(email.lowercase())
                .get()
                .await()

            snapshot.exists()
        } catch (e: Exception) {
            false
        }
    }

    /* ---------------- CHECK IF DEPARTMENT ALREADY HAS HOD ---------------- */
    suspend fun isDepartmentHasHOD(department: String): Boolean {
        // 1️⃣ Check Room
        if (adminDao.getAdminByDepartment(department) != null) return true

        // 2️⃣ Check Firebase
        return try {
            val snapshot = adminCollection
                .whereEqualTo("department", department)
                .limit(1)
                .get()
                .await()

            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

}