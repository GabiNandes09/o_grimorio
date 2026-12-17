package com.rogue.ogrimorio.repository

import com.rogue.ogrimorio.models.Critical
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CriticalRepository(
    private val db: FirebaseFirestore
) {
    /**
     * Críticos ativos de um tipo que valem para a categoria.
     *
     * O filtro `active == true` é obrigatório: as regras do Firestore só liberam a leitura
     * para usuários comuns se a query garantir que só vêm críticos ativos.
     * Esta combinação usa o índice composto declarado em firebase/firestore.indexes.json.
     */
    suspend fun getAllByTypeAndCategory(type: Int, category: Int): List<Critical> =
        db.collection("criticals")
            .whereEqualTo("active", true)
            .whereEqualTo("typeId", type)
            .whereArrayContains("categoryIds", category)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                Critical(
                    id = doc.id,
                    name = doc.getString("name") ?: return@mapNotNull null,
                    effect = doc.getString("effect") ?: return@mapNotNull null,
                    typeId = doc.getLong("typeId")?.toInt() ?: return@mapNotNull null,
                    categoryIds = (doc.get("categoryIds") as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toInt() }
                        ?: return@mapNotNull null
                )
            }
}
