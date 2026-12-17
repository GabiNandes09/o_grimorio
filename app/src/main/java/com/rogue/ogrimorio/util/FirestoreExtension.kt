package com.rogue.ogrimorio.util

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch

private const val TAG = "Firestore"

/**
 * Observa a query em tempo real e converte cada documento com [map].
 * Documentos que [map] devolver null (campos faltando) são ignorados.
 * Em caso de erro (ex.: sem permissão), registra no log e emite lista vazia.
 */
fun <T : Any> Query.listFlow(map: (DocumentSnapshot) -> T?): Flow<List<T>> =
    callbackFlow<List<T>> {
        val registration = addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.documents?.mapNotNull(map).orEmpty())
        }
        awaitClose { registration.remove() }
    }.catch { e ->
        Log.w(TAG, "Falha ao observar a coleção", e)
        emit(emptyList())
    }
