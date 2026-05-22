package com.example.projectpam.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth

object SupabaseClientProvider {
    /*
         * object digunakan agar Supabase client cukup dibuat satu kali.
         * Ini mirip singleton sederhana di Kotlin.
         */
    val client = createSupabaseClient(
        supabaseUrl = "https://rdlvxtemtwdtphwfpafi.supabase.co",
        supabaseKey = "sb_publishable_GBsCYqHoC3MYyXuQWArTBQ_2jD5Jpiu"
    ) {
        /*
         * install(Auth) digunakan agar aplikasi bisa memakai fitur autentikasi,
         * seperti login, register, logout, dan membaca session user.
         */
        install(Auth)
    }

}