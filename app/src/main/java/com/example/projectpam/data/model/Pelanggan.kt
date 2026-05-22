package com.example.projectpam.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pelanggan (
    @SerialName("id_pelanggan") val idPelanggan : String? = null,
    val name : String,
    val phone : String,
    val address : String,
    val id : String,
    @SerialName("created_at") val createdAt : String? = null,
    @SerialName("updated_at") val updatedAt : String? = null
)