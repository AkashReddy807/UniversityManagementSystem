package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.FaceDao
import com.example.universitymanagementsystem.data.entity.FaceEntity
import com.example.universitymanagementsystem.data.model.FaceFirebaseModel
import com.example.universitymanagementsystem.face.EncryptionUtils
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FaceRepository(
    private val faceDao: FaceDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("face_data")

    /* ---------- SAVE (ROOM + FIREBASE with Encryption) ---------- */
    suspend fun saveFace(roll: String, embedding: String) {
        
        // 🔒 Encrypt embedding before storage for privacy/security
        val encryptedEmbedding = EncryptionUtils.encrypt(embedding)

        // 1️⃣ Save to ROOM
        // Since FaceEntity id is auto-generated, this adds a new sample
        faceDao.saveFace(
            FaceEntity(
                rollNumber = roll,
                embedding = encryptedEmbedding
            )
        )

        // 2️⃣ Save to FIREBASE
        // Use a unique ID to allow multiple samples per student in the cloud
        val sampleId = "${roll}_${UUID.randomUUID()}"
        collection.document(sampleId)
            .set(
                FaceFirebaseModel(
                    rollNumber = roll,
                    embedding = encryptedEmbedding
                )
            )
            .await()
    }

    /* ---------- SYNC FIREBASE → ROOM (REFRESH) ---------- */
    suspend fun syncFromFirebase() {

        // 🔥 Clear local cache first
        faceDao.clearAll()

        val snapshot = collection.get().await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(FaceFirebaseModel::class.java)
                ?: return@forEach

            // Data is already encrypted in Firebase, so we save it as is to Room
            faceDao.saveFace(
                FaceEntity(
                    rollNumber = model.rollNumber,
                    embedding = model.embedding
                )
            )
        }
    }
}
