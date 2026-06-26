package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.FacultyAssignmentDao
import com.example.universitymanagementsystem.data.entity.FacultyAssignmentEntity
import com.example.universitymanagementsystem.data.firebase.FacultyAssignmentFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class FacultyAssignmentRepository(
    private val dao: FacultyAssignmentDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("faculty_assignments")

    /* ---------------- SAVE (Room + Firebase, Safe) ---------------- */
    suspend fun saveAssignments(assignments: List<FacultyAssignmentEntity>) {

        assignments.forEach { entity ->

            // 🔍 1️⃣ Check Room first
            val localExists = dao.assignmentExists(
                subject = entity.subject,
                semester = entity.semester,
                classType = entity.classType,
                room = entity.room,
                department = entity.department
            )
            if (localExists > 0) return@forEach

            // 🔍 2️⃣ Check Firebase (important after reinstall)
            val key =
                "${entity.department}_${entity.semester}_${entity.classType}_${entity.room}_${entity.subject}"

            val snapshot = collection.document(key).get().await()
            if (snapshot.exists()) return@forEach

            // 3️⃣ Save locally
            dao.insertAssignment(entity)

            // 4️⃣ Save to Firebase
            val firebaseModel = FacultyAssignmentFirebaseModel(
                subject = entity.subject,
                faculty1 = entity.faculty1,
                faculty2 = entity.faculty2,
                semester = entity.semester,
                classType = entity.classType,
                room = entity.room,
                department = entity.department,
                isLab = entity.isLab
            )

            collection.document(key).set(firebaseModel).await()
        }
    }

    /* ---------------- SYNC Firebase → Room (Idempotent) ---------------- */
    suspend fun syncFromFirebase(
        department: String,
        semester: String,
        classType: String,
        room: String
    ) {

        // 🔥 Clear local cache for this class
        dao.clearAssignments(
            department = department,
            semester = semester,
            classType = classType,
            room = room
        )

        val snapshot = collection
            .whereEqualTo("department", department)
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(FacultyAssignmentFirebaseModel::class.java)
                ?: return@forEach

            dao.insertAssignment(
                FacultyAssignmentEntity(
                    subject = model.subject,
                    faculty1 = model.faculty1,
                    faculty2 = model.faculty2,
                    semester = model.semester,
                    classType = model.classType,
                    room = model.room,
                    department = model.department,
                    isLab = model.isLab
                )
            )
        }
    }
}
