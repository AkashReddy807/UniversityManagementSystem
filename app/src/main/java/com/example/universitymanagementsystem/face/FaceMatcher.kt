package com.example.universitymanagementsystem.face

import kotlin.math.sqrt

object FaceMatcher {

    /**
     * Calculates Cosine Similarity between two vectors.
     * This is generally more robust than L2 distance for facial embeddings.
     */
    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dotProduct = 0.0f
        var normA = 0.0f
        var normB = 0.0f
        for (i in a.indices) {
            dotProduct += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        val denominator = sqrt(normA) * sqrt(normB)
        return if (denominator > 0) dotProduct / denominator else 0f
    }

    /**
     * Finds the best match with adaptive threshold for group photos.
     * Lower threshold for group photos to account for varying angles/lighting.
     * Higher similarity score (closer to 1.0) means a better match.
     */
    fun findBestMatch(
        input: FloatArray,
        known: List<Pair<String, FloatArray>>,
        threshold: Float = 0.75f,
        isGroupPhoto: Boolean = true
    ): String? {
        var bestRoll: String? = null
        var bestScore = -1.0f

        // Adaptive threshold: lower for group photos to handle varying conditions
        val adaptiveThreshold = if (isGroupPhoto) threshold * 0.95f else threshold

        for ((roll, emb) in known) {
            val score = cosineSimilarity(input, emb)
            if (score > bestScore) {
                bestScore = score
                bestRoll = roll
            }
        }

        return if (bestScore >= adaptiveThreshold) bestRoll else null
    }

    /**
     * Batch matching for group photos - finds all matches above threshold.
     * Useful for identifying multiple students in a single photo.
     */
    fun findAllMatches(
        input: FloatArray,
        known: List<Pair<String, FloatArray>>,
        threshold: Float = 0.70f,
        maxResults: Int = 3
    ): List<Pair<String, Float>> {
        val matches = mutableListOf<Pair<String, Float>>()

        for ((roll, emb) in known) {
            val score = cosineSimilarity(input, emb)
            if (score >= threshold) {
                matches.add(roll to score)
            }
        }

        // Sort by score descending and return top matches
        return matches.sortedByDescending { it.second }.take(maxResults)
    }
}
