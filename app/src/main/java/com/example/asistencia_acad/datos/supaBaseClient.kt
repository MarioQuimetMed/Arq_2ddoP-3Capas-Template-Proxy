package com.example.asistencia_acad.datos

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val instance = createSupabaseClient(
        supabaseUrl = "https://zwplotrsdcdyjmmeqvcy.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inp3cGxvdHJzZGNkeWptbWVxdmN5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTc2NTIyMzUsImV4cCI6MjA3MzIyODIzNX0.Nl-CzE-IcmB5AP9cO19H8FzDX35IKqHBe-Jr99kou7U"
    ) {
        install(Postgrest)
        //install other modules
    }

}