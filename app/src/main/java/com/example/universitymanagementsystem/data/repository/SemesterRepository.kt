package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.SemesterDao
import com.example.universitymanagementsystem.data.entity.SemesterEntity
import com.example.universitymanagementsystem.data.model.SemesterFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SemesterRepository(
    private val dao: SemesterDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("semester_dates")

    /* ---------- START / UPDATE SEMESTER ---------- */
    suspend fun saveSemester(entity: SemesterEntity) {

        // ROOM
        dao.saveSemester(entity)

        // FIREBASE
        val docId =
            "${entity.department}_${entity.semester}_${entity.classType}_${entity.room}"

        collection.document(docId)
            .set(
                SemesterFirebaseModel(
                    semester = entity.semester,
                    classType = entity.classType,
                    room = entity.room,
                    department = entity.department,
                    startDate = entity.startDate,
                    endDate = entity.endDate
                )
            )
            .await()
    }

    /* ---------- SYNC FIREBASE → ROOM ---------- */
    suspend fun syncFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        // 🔥 Clear local first for this class
        dao.deleteSemester(semester, classType, room, department)

        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model =
                doc.toObject(SemesterFirebaseModel::class.java)
                    ?: return@forEach

            dao.saveSemester(
                SemesterEntity(
                    semester = model.semester,
                    classType = model.classType,
                    room = model.room,
                    department = model.department,
                    startDate = model.startDate,
                    endDate = model.endDate
                )
            )
        }
    }

    /* ---------- END SEMESTER ---------- */
    suspend fun deleteSemester(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {

        // ROOM
        dao.deleteSemester(semester, classType, room, department)

        // FIREBASE
        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach {
            it.reference.delete().await()
        }
    }
}
