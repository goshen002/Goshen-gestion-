package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SupabaseUser(
    val id: String,
    val email: String,
    val role: String,
    val tenant: String,
    val accessToken: String? = null
)

object SupabaseService {
    private const val TAG = "SupabaseService"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Retrieve credentials from BuildConfig safely
    fun getSupabaseUrl(): String {
        return try {
            BuildConfig.SUPABASE_URL
        } catch (e: Exception) {
            "https://your-supabase-project.supabase.co"
        }
    }

    fun getSupabaseAnonKey(): String {
        return try {
            BuildConfig.SUPABASE_ANON_KEY
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Checks if Supabase has been properly configured by the user.
     * If using placeholder values or left blank, we fallback to highly polished simulation mode.
     */
    fun isConfigured(): Boolean {
        val url = getSupabaseUrl()
        val key = getSupabaseAnonKey()
        return url.isNotEmpty() && 
               !url.contains("your-supabase-project") && 
               key.isNotEmpty() && 
               !key.contains("placeholder-key")
    }

    /**
     * Signs up a new user on Supabase auth.
     * Incorporates custom user metadata such as role & company tenant.
     */
    suspend fun signUp(
        context: Context,
        email: String,
        password: String,
        role: String,
        tenant: String
    ): Result<SupabaseUser> = withContext(Dispatchers.IO) {
        val url = getSupabaseUrl()
        val key = getSupabaseAnonKey()

        if (!isConfigured()) {
            // Simulation Sign Up fallback
            Log.d(TAG, "Supabase not configured. Simulating sign up.")
            val userId = "sim-usr-" + java.util.UUID.randomUUID().toString().take(8)
            val simulatedUser = SupabaseUser(userId, email, role, tenant, "simulated-token")
            saveLocalSession(context, simulatedUser)
            return@withContext Result.success(simulatedUser)
        }

        try {
            val signUpUrl = "$url/auth/v1/signup"

            val jsonBody = JSONObject().apply {
                put("email", email)
                put("password", password)
                
                // Set metadata in both options.data and data format to match GoTrue v1/v2 expectations
                val metadata = JSONObject().apply {
                    put("role", role)
                    put("tenant", tenant)
                }
                put("data", metadata)
                
                val options = JSONObject().apply {
                    put("data", metadata)
                }
                put("options", options)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(signUpUrl)
                .post(requestBody)
                .addHeader("apikey", key)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val errMsg = extractErrorMessage(bodyStr)
                    return@withContext Result.failure(Exception("Erreur d'inscription code ${response.code}: $errMsg"))
                }

                val jsonResponse = JSONObject(bodyStr)
                val userObj = jsonResponse.optJSONObject("user") 
                    ?: return@withContext Result.failure(Exception("Réponse inattendue de Supabase : User absent."))

                val id = userObj.optString("id", "")
                val userEmail = userObj.optString("email", email)
                
                // Fetch credentials back from response metadata (with fallback to arguments)
                var userRole = role
                var userTenant = tenant
                val userMetadata = userObj.optJSONObject("user_metadata")
                if (userMetadata != null) {
                    userRole = userMetadata.optString("role", role)
                    userTenant = userMetadata.optString("tenant", tenant)
                }

                val token = jsonResponse.optString("access_token", "empty-token")
                val supabaseUser = SupabaseUser(id, userEmail, userRole, userTenant, token)
                
                saveLocalSession(context, supabaseUser)
                return@withContext Result.success(supabaseUser)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase sign up error", e)
            return@withContext Result.failure(e)
        }
    }

    /**
     * Signs in an existing user using password grant.
     */
    suspend fun signIn(
        context: Context,
        email: String,
        password: String
    ): Result<SupabaseUser> = withContext(Dispatchers.IO) {
        val url = getSupabaseUrl()
        val key = getSupabaseAnonKey()

        if (!isConfigured()) {
            // Simulation Sign In fallback
            Log.d(TAG, "Supabase not configured. Simulating sign in.")
            
            // Check if email looks like a mock
            val userRole = if (email.contains("admin")) "Super Administrateur" else "Agent"
            val userTenant = "Goshen Holding SA"
            val simulatedUser = SupabaseUser("sim-usr-default", email, userRole, userTenant, "simulated-token")
            saveLocalSession(context, simulatedUser)
            return@withContext Result.success(simulatedUser)
        }

        try {
            val loginUrl = "$url/auth/v1/token?grant_type=password"

            val jsonBody = JSONObject().apply {
                put("email", email)
                put("password", password)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(loginUrl)
                .post(requestBody)
                .addHeader("apikey", key)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val errMsg = extractErrorMessage(bodyStr)
                    return@withContext Result.failure(Exception("Échec de connexion : $errMsg"))
                }

                val jsonResponse = JSONObject(bodyStr)
                val token = jsonResponse.optString("access_token", "")
                val userObj = jsonResponse.optJSONObject("user")
                    ?: return@withContext Result.failure(Exception("Données utilisateur manquantes dans la réponse de connexion."))

                val id = userObj.optString("id", "")
                val userEmail = userObj.optString("email", email)

                // Retrieve custom metadata role & tenant
                var userRole = "Agent"
                var userTenant = "Goshen Holding SA"
                val userMetadata = userObj.optJSONObject("user_metadata")
                if (userMetadata != null) {
                    userRole = userMetadata.optString("role", "Agent")
                    userTenant = userMetadata.optString("tenant", "Goshen Holding SA")
                }

                val supabaseUser = SupabaseUser(id, userEmail, userRole, userTenant, token)
                saveLocalSession(context, supabaseUser)
                return@withContext Result.success(supabaseUser)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase sign in error", e)
            return@withContext Result.failure(e)
        }
    }

    /**
     * Clear active session.
     */
    fun signOut(context: Context) {
        val prefs = context.getSharedPreferences("goshen_supa_auth", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    /**
     * Checks inside SharedPreferences whether an active user session is saved.
     */
    fun getSavedSession(context: Context): SupabaseUser? {
        val prefs = context.getSharedPreferences("goshen_supa_auth", Context.MODE_PRIVATE)
        val id = prefs.getString("user_id", null) ?: return null
        val email = prefs.getString("user_email", "") ?: ""
        val role = prefs.getString("user_role", "Agent") ?: "Agent"
        val tenant = prefs.getString("user_tenant", "Goshen Holding SA") ?: "Goshen Holding SA"
        val token = prefs.getString("user_token", null)
        
        return SupabaseUser(id, email, role, tenant, token)
    }

    private fun saveLocalSession(context: Context, user: SupabaseUser) {
        val prefs = context.getSharedPreferences("goshen_supa_auth", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("user_id", user.id)
            putString("user_email", user.email)
            putString("user_role", user.role)
            putString("user_tenant", user.tenant)
            putString("user_token", user.accessToken)
            apply()
        }
    }

    private fun extractErrorMessage(responseBody: String): String {
        return try {
            val json = JSONObject(responseBody)
            json.optString("error_description", json.optString("msg", json.optString("error", "Erreur inconnue")))
        } catch (e: Exception) {
            "Erreur lors de la requête"
        }
    }
}
