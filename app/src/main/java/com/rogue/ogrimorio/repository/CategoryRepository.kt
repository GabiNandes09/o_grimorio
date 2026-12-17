package com.rogue.ogrimorio.repository

import com.rogue.ogrimorio.models.CategoryModel
import com.rogue.ogrimorio.util.listFlow
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

class CategoryRepository(
    private val db: FirebaseFirestore
) {
    fun getCategories(): Flow<List<CategoryModel>> =
        db.collection("categories")
            .orderBy("id")
            .listFlow { doc ->
                CategoryModel(
                    id = doc.getLong("id")?.toInt() ?: return@listFlow null,
                    name = doc.getString("name") ?: return@listFlow null
                )
            }
}
