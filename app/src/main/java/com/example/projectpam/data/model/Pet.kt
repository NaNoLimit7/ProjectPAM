package com.example.projectpam.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pet(
    @SerialName("id_pet") val idPet : String? = null,
    val name : String,
    val description : String,
    @SerialName("image_url") val imageUrl : String,
    val cost : Double,
    @SerialName("id_pelanggan") val idPelanggan : String,
    @SerialName("created_at") val createdAt : String? = null,
    @SerialName("updated_at") val updatedAt : String? = null
)

