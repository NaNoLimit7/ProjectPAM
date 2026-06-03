package com.example.projectpam.data.repository

import com.example.projectpam.data.SupabaseClientProvider
import com.example.projectpam.data.model.Pet
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import java.util.UUID

class PetRepository {
    private val supabase = SupabaseClientProvider.client

    suspend fun getAllPet() : List<Pet> {
        return supabase.postgrest["pet"]
            .select()
            .decodeList<Pet>()
    }

    suspend fun insertPet(pet : Pet) {
        supabase.postgrest["pet"].insert(pet)
    }

    suspend fun updatePet(pet : Pet) {
        val id = pet.idPet ?: return
        supabase.postgrest["pet"].update(pet) {
            filter {
                eq("id_pet", id)
            }
        }
    }

    suspend fun deletePet(id: String) {
        supabase.postgrest["pet"].delete {
            filter {
                eq("id_pet", id)
            }
        }
    }

    suspend fun uploadImage(imageBytes: ByteArray, extension: String = "jpg"): String {
        val fileName = "${UUID.randomUUID()}.$extension"
        val bucket = supabase.storage.from("pet_images")

        bucket.upload(fileName, imageBytes)

        return bucket.publicUrl(fileName)
    }

    suspend fun deleteImage(imageUrl: String) {
        try {
            val fileName = imageUrl.substringAfterLast("/")

            supabase.storage.from("pet_images").delete(fileName)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}