package com.campusshare.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.campusshare.models.MaterialItem
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SupabaseManager {
    private const val SUPABASE_URL = "https://ebualoodduphjleaizjr.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVidWFsb29kZHVwaGpsZWFpempyIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI3ODU3MTgsImV4cCI6MjA4ODM2MTcxOH0.tYpZec3zV59nfCbuQ2khiT3cPH3ngF650Sn9XEBJqZE"

    val client: SupabaseClient = createSupabaseClient(SUPABASE_URL, SUPABASE_KEY) {
        install(Auth) {
            alwaysAutoRefresh = true
        }
        install(Postgrest)
        install(Storage)
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    @JvmStatic
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    @JvmStatic
    fun getCurrentUser(): UserInfo? {
        return try {
            client.auth.currentUserOrNull()
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun signUp(emailStr: String, passwordStr: String, callback: SupabaseCallback<Unit>) {
        scope.launch {
            try {
                client.auth.signUpWith(Email) {
                    email = emailStr
                    password = passwordStr
                }
                withContext(Dispatchers.Main) { callback.onSuccess(Unit) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    @JvmStatic
    fun signIn(emailStr: String, passwordStr: String, callback: SupabaseCallback<Unit>) {
        scope.launch {
            try {
                client.auth.signInWith(Email) {
                    email = emailStr
                    password = passwordStr
                }
                withContext(Dispatchers.Main) { callback.onSuccess(Unit) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    @JvmStatic
    fun signOut(callback: SupabaseCallback<Unit>) {
        scope.launch {
            try {
                client.auth.signOut()
                withContext(Dispatchers.Main) { callback.onSuccess(Unit) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    @JvmStatic
    fun uploadFileAndInsertMetadata(
        fileName: String,
        fileData: ByteArray,
        item: MaterialItem,
        callback: SupabaseCallback<Unit>
    ) {
        scope.launch {
            try {
                val user = client.auth.currentUserOrNull()
                if (user == null) {
                    withContext(Dispatchers.Main) { callback.onError(Exception("SESSION_EXPIRED")) }
                    return@launch
                }

                val bucket = client.storage["materials"]
                bucket.upload(fileName, fileData) {
                    upsert = true
                }
                val publicUrl = bucket.publicUrl(fileName)

                val newItem = item.copy(id = null, fileUrl = publicUrl)
                client.postgrest["materials"].insert(newItem)

                withContext(Dispatchers.Main) { callback.onSuccess(Unit) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    @JvmStatic
    fun fetchMaterials(branch: String, semester: String, subject: String, callback: SupabaseCallback<List<MaterialItem>>) {
        scope.launch {
            try {
                val results = client.postgrest["materials"].select(Columns.ALL) {
                    filter {
                        eq("branch", branch)
                        eq("semester", semester)
                        eq("subject", subject)
                    }
                }.decodeList<MaterialItem>()
                withContext(Dispatchers.Main) { callback.onSuccess(results) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    @JvmStatic
    fun downloadFile(fileName: String, callback: SupabaseCallback<ByteArray>) {
        scope.launch {
            try {
                val bucket = client.storage["materials"]
                val data = bucket.downloadPublic(fileName)
                withContext(Dispatchers.Main) { callback.onSuccess(data) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { callback.onError(e) }
            }
        }
    }

    interface SupabaseCallback<T> {
        fun onSuccess(result: T)
        fun onError(error: Throwable)
    }
}
