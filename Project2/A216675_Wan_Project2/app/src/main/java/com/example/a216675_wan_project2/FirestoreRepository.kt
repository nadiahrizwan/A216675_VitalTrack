package com.example.a216675_wan_project2.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class CommunityFood(
    val id: String = "",
    val productName: String = "",
    val brand: String = "",
    val calories: Int = 0,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val barcode: String = "",
    val sharedBy: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("community_foods")

    // ── Share food to Firestore ──
    suspend fun shareFood(food: CommunityFood): Result<Unit> {
        return try {
            collection.add(
                hashMapOf(
                    "productName" to food.productName,
                    "brand"       to food.brand,
                    "calories"    to food.calories,
                    "protein"     to food.protein,
                    "carbs"       to food.carbs,
                    "fat"         to food.fat,
                    "barcode"     to food.barcode,
                    "sharedBy"    to food.sharedBy,
                    "timestamp"   to food.timestamp
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get community foods realtime ──
    fun getCommunityFoods(): Flow<List<CommunityFood>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val foods = snapshot?.documents?.map { doc ->
                    CommunityFood(
                        id          = doc.id,
                        productName = doc.getString("productName") ?: "",
                        brand       = doc.getString("brand") ?: "",
                        calories    = doc.getLong("calories")?.toInt() ?: 0,
                        protein     = doc.getDouble("protein")?.toFloat() ?: 0f,
                        carbs       = doc.getDouble("carbs")?.toFloat() ?: 0f,
                        fat         = doc.getDouble("fat")?.toFloat() ?: 0f,
                        barcode     = doc.getString("barcode") ?: "",
                        sharedBy    = doc.getString("sharedBy") ?: "",
                        timestamp   = doc.getLong("timestamp") ?: 0L
                    )
                } ?: emptyList()
                trySend(foods)
            }
        awaitClose { listener.remove() }
    }
}