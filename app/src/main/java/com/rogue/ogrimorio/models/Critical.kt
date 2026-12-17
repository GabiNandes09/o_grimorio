package com.rogue.ogrimorio.models

/**
 * Efeito de crítico. Documento da coleção `criticals` no Firestore.
 * Um crítico pode valer para várias categorias ([categoryIds]).
 */
data class Critical(
    val id: String,
    val name: String,
    val effect: String,
    val typeId: Int,
    val categoryIds: List<Int>
)
