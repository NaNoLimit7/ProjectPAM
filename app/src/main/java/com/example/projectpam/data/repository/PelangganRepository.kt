package com.example.projectpam.data.repository

import com.example.projectpam.data.SupabaseClientProvider
import com.example.projectpam.data.model.Pelanggan
import io.github.jan.supabase.postgrest.postgrest

class PelangganRepository {
    private val supabase = SupabaseClientProvider.client

    suspend fun getAllPelanggan() : List<Pelanggan> {
        return supabase.postgrest["pelanggan"].select().decodeList<Pelanggan>()
    }

    suspend fun insertPelanggan(pelanggan: Pelanggan) {
        supabase.postgrest["pelanggan"].insert(pelanggan)
    }

    suspend fun updatePelanggan(pelanggan: Pelanggan) {
        val id = pelanggan.idPelanggan ?: return
        supabase.postgrest["pelanggan"].update(pelanggan) {
            filter {
                eq("id_pelanggan", id)
            }
        }
    }

    suspend fun deletePelanggan(id: String) {
        supabase.postgrest["pelanggan"].delete {
            filter {
                eq("id_pelanggan", id)
            }
        }
    }

}