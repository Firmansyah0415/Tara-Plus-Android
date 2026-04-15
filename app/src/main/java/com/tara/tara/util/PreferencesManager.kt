package com.tara.tara.util

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Ubah menjadi lateinit var agar bisa diinisialisasi di dalam init block
    private lateinit var prefs: SharedPreferences

    // Cache directory untuk menyimpan gambar profile
    private val cacheDir = File(context.cacheDir, "profile_images")

    init {
        // 1. Inisialisasi Cache Dir
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }

        // 2. Inisialisasi EncryptedSharedPreferences dengan Try-Catch (Anti Crash)
        try {
            prefs = createEncryptedPrefs()
        } catch (e: Exception) {
            Log.e("PreferencesManager", "Error initializing EncryptedSharedPreferences: ${e.message}")
            // Jika gagal (kena AEADBadTagException), hapus file lama yang rusak
            deleteSharedPreferencesFile()
            // Coba buat ulang (Retry)
            prefs = createEncryptedPrefs()
        }
    }

    // Fungsi Helper untuk membuat EncryptedSharedPreferences
    private fun createEncryptedPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            Constants.PREF_NAME, // Pastikan Constants.PREF_NAME isinya string, misal "nara_prefs"
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // Fungsi Helper untuk menghapus file XML fisik jika enkripsi rusak
    private fun deleteSharedPreferencesFile() {
        try {
            // Hapus file XML utama
            val file = File(
                "${context.filesDir.parent}/shared_prefs/${Constants.PREF_NAME}.xml"
            )
            if (file.exists()) {
                file.delete()
            }

            // Hapus file backup (.bak) jika ada
            val backupFile = File(
                "${context.filesDir.parent}/shared_prefs/${Constants.PREF_NAME}.bak"
            )
            if (backupFile.exists()) {
                backupFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- DI BAWAH INI KODE LOGIKA KAMU (TIDAK BERUBAH) ---

    // Simpan URL foto profil (dari API)
    fun saveProfilePhotoUrl(url: String?) {
        prefs.edit().putString(Constants.USER_PHOTO_URL_KEY, url).apply()
    }

    // Ambil URL foto profil (untuk Glide langsung)
    fun getProfilePhotoUrl(): String? {
        return prefs.getString(Constants.USER_PHOTO_URL_KEY, null)
    }

    fun getProfilePhotoPath(): String? {
        return prefs.getString(Constants.USER_PHOTO_PATH_KEY, null)
    }

    fun saveProfilePhotoPath(path: String?) {
        prefs.edit().putString(Constants.USER_PHOTO_PATH_KEY, path).apply()
    }

    // Fungsi baru untuk menyimpan gambar ke cache lokal
    fun saveProfileImageToCache(bitmap: Bitmap): String? {
        return try {
            val fileName = "profile_${System.currentTimeMillis()}.jpg"
            val file = File(cacheDir, fileName)

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }

            // Simpan path file lokal
            val localPath = file.absolutePath
            prefs.edit().putString(Constants.CACHED_PROFILE_IMAGE_KEY, localPath).apply()
            localPath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Fungsi untuk mendapatkan path gambar cache lokal
    fun getCachedProfileImagePath(): String? {
        val path = prefs.getString(Constants.CACHED_PROFILE_IMAGE_KEY, null)
        return if (path != null && File(path).exists()) {
            path
        } else {
            null
        }
    }

    // Fungsi untuk menghapus cache gambar
    fun clearProfileImageCache() {
        val cachedPath = getCachedProfileImagePath()
        if (cachedPath != null) {
            val file = File(cachedPath)
            if (file.exists()) {
                file.delete()
            }
        }
        prefs.edit().remove(Constants.CACHED_PROFILE_IMAGE_KEY).apply()
    }

    fun saveToken(token: String) {
        prefs.edit().putString(Constants.TOKEN_KEY, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(Constants.TOKEN_KEY, null)
    }

    fun saveUserName(name: String?) {
        prefs.edit().putString(Constants.USER_NAME_KEY, name).apply()
    }

    fun getUserName(): String? {
        return prefs.getString(Constants.USER_NAME_KEY, null)
    }

    fun saveUserId(userId: String) {
        prefs.edit().putString(Constants.USER_ID_KEY, userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString(Constants.USER_ID_KEY, null)
    }

    fun savePhoneNumber(phone: String?) {
        prefs.edit().putString(Constants.PHONE_KEY, phone).apply()
    }

    fun getPhoneNumber(): String? {
        return prefs.getString(Constants.PHONE_KEY, null)
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }

    fun clearAll() {
        // Hapus cache gambar sebelum clear all
        clearProfileImageCache()

        // Hapus semua file cache gambar profile
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { file ->
                if (file.name.startsWith("profile_")) {
                    file.delete()
                }
            }
        }

        prefs.edit().clear().apply()
    }

    // Tambahkan di dalam class PreferencesManager
    fun savePhotoSignature(timeMillis: Long) {
        prefs.edit().putLong("PHOTO_SIGNATURE", timeMillis).apply()
    }

    fun getPhotoSignature(): Long {
        // Return 0L sebagai default jika belum pernah update
        return prefs.getLong("PHOTO_SIGNATURE", 0L)
    }
}