package com.wealthacademy.app.data
import com.wealthacademy.app.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable data class Course(val id: String, val title: String, val level: Int, val description: String? = null)

object Repo {
    // المفتاح العام (anon) فقط؛ الحماية الفعلية عبر Row Level Security
    val client by lazy {
        createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) { install(Auth); install(Postgrest) }
    }
    fun isLoggedIn() = runCatching { client.auth.currentSessionOrNull() != null }.getOrDefault(false)
    suspend fun signIn(email: String, pass: String) = client.auth.signInWith(Email) { this.email = email; password = pass }
    suspend fun signUp(email: String, pass: String) = client.auth.signUpWith(Email) { this.email = email; password = pass }
    suspend fun resetPassword(email: String) = client.auth.resetPasswordForEmail(email)
    suspend fun courses(): List<Course> = client.from("courses").select().decodeList()
}
