package com.rogue.ogrimorio.models

import com.rogue.ogrimorio.interfaces.OptionItem

/** Tipo de crítico (Acerto / Erro). Documento da coleção `types` no Firestore. */
data class TypeModel(
    override val id: Int?,
    override val name: String
) : OptionItem
