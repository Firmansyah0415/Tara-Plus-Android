package com.tara.tara.util

object Constants {
    // URL dasar untuk API

//    Base URL Production
     const val BASE_URL = "https://taraplush.my.id/api/"

//    Base URL Local Test
//    const val BASE_URL = "http://192.168.68.213:8000/api/"

    // Nama file untuk SharedPreferences
    const val PREF_NAME = "nara_prefs"
    const val USER_PHOTO_PATH_KEY = "user_photo_path_key"
    const val USER_PHOTO_URL_KEY = "user_photo_url"

    // Key baru untuk cache gambar
    const val CACHED_PROFILE_IMAGE_KEY = "cached_profile_image"

    // Kunci untuk data yang disimpan di SharedPreferences
    const val TOKEN_KEY = "auth_token"
    const val USER_ID_KEY = "user_id"
    const val USER_NAME_KEY = "user_name_key"
    // Diperbarui agar konsisten dengan `PreferencesManager.kt` dan API
    const val PHONE_KEY = "phone_key"

    // Kategori Edukasi
    const val CATEGORY_MATERNAL_HEALTH = "kesehatan_ibu_anak"
    const val CATEGORY_TEEN_HEALTH = "kesehatan_remaja"
    const val CATEGORY_ENVIRONMENTAL_HEALTH = "kesehatan_lingkungan"
    const val CATEGORY_NUTRITIOUS_FOOD = "kesehatan_pangan_lokal"

    // Kategori Resep
    const val RECIPE_STAPLE_FOOD = "makanan_pokok"
    const val RECIPE_PROTEIN = "lauk_berprotein"
    const val RECIPE_BABY_FOOD = "mpasi_balita"
    const val RECIPE_TRADITIONAL = "tradisional_lokal"
    const val RECIPE_HEALTHY_DRINKS = "minuman_sehat"

    // Kode Permintaan (Request Codes)
    const val REQUEST_PERMISSION_CAMERA = 100
    const val REQUEST_PERMISSION_STORAGE = 101

    const val POSYANDU_ENDPOINT = "posyandus"
}