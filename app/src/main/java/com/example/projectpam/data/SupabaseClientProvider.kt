package com.example.projectpam.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {
    val client = createSupabaseClient(
        supabaseUrl = "https://rdlvxtemtwdtphwfpafi.supabase.co",
        supabaseKey = "sb_publishable_GBsCYqHoC3MYyXuQWArTBQ_2jD5Jpiu"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }

}