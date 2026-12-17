package com.rogue.ogrimorio.models

import com.rogue.ogrimorio.interfaces.OptionItem

/** Categoria de dano (Cortante, Mágico...). Documento da coleção `categories` no Firestore. */
data class CategoryModel(
    override val id: Int?,
    override val name: String
) : OptionItem
