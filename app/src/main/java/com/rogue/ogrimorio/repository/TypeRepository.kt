package com.rogue.ogrimorio.repository

import com.rogue.ogrimorio.models.TypeModel
import com.rogue.ogrimorio.util.listFlow
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

class TypeRepository(
    private val db: FirebaseFirestore
) {
    fun getTypes(): Flow<List<TypeModel>> =
        db.collection("types")
            .orderBy("id")
            .listFlow { doc ->
                TypeModel(
                    id = doc.getLong("id")?.toInt() ?: return@listFlow null,
                    name = doc.getString("name") ?: return@listFlow null
                )
            }
}
