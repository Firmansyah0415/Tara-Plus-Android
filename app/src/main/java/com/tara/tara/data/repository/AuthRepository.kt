package com.tara.tara.data.repository

import com.google.gson.Gson
import com.tara.tara.data.model.AuthResponse
import com.tara.tara.data.model.ErrorResponse
import com.tara.tara.data.model.ValidationErrorResponse
import com.tara.tara.data.remote.api.AuthApiService
import com.tara.tara.util.PreferencesManager
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApiService: AuthApiService,
    private val preferencesManager: PreferencesManager
) {

    suspend fun login(phone: String, password: String): Flow<Resource<AuthResponse>> = flow {
        try {
            emit(Resource.Loading())

            val response = authApiService.login(phone, password)

            if (response.isSuccessful) {
                val authResponse = response.body()
                authResponse?.let {
                    // Simpan token dan info user ke SharedPreferences
                    preferencesManager.saveToken(it.accessToken)
                    preferencesManager.saveUserId(it.user.id.toString())
                    preferencesManager.saveUserName(it.user.name)
                    preferencesManager.savePhoneNumber(it.user.phone)
                    preferencesManager.saveProfilePhotoUrl(it.user.profilePhotoPath)
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Respons login kosong."))
            } else {
                var errorMessage = "Login gagal: Terjadi kesalahan tidak diketahui."
                val errorBody = response.errorBody()?.string()

                if (errorBody != null) {
                    try {
                        val errorResponse = Gson().fromJson(errorBody, ErrorResponse::class.java)
                        errorMessage = errorResponse.message
                    } catch (e: Exception) {
                        errorMessage = "Login Gagal (${response.code()}): ${response.message()}"
                    }
                }
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun register(
        name: String,
        phone: String,
        dateOfBirth: String,
        gender: String,
        address: String,
        password: String,
        passwordConfirmation: String
    ): Flow<Resource<AuthResponse>> = flow {
        try {
            emit(Resource.Loading())
            val response = authApiService.register(
                name,
                phone,
                dateOfBirth,
                gender,
                address,
                password,
                passwordConfirmation)

            if (response.isSuccessful) {
                val authResponse = response.body()
                authResponse?.let {
                    // Simpan token dan info user agar langsung login setelah daftar
                    preferencesManager.saveToken(it.accessToken)
                    preferencesManager.saveUserId(it.user.id.toString())
                    preferencesManager.saveUserName(it.user.name)
                    preferencesManager.savePhoneNumber(it.user.phone)
                    preferencesManager.saveProfilePhotoUrl(it.user.profilePhotoPath)
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Respons registrasi kosong."))
            } else {
                var errorMessage = "Registrasi gagal: Terjadi kesalahan."
                val errorBody = response.errorBody()?.string()

                if (errorBody != null) {
                    try {
                        val validationError = Gson().fromJson(errorBody, ValidationErrorResponse::class.java)
                        val firstError = validationError.errors.values.firstOrNull()?.firstOrNull()
                        errorMessage = firstError ?: validationError.message
                    } catch (e: Exception) {
                        errorMessage = "Registrasi Gagal (${response.code()}): ${response.message()}"
                    }
                }
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun logout(): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            // clearAll() sudah menangani pembersihan cache gambar
            preferencesManager.clearAll()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            // Tetap bersihkan cache meskipun ada error
            preferencesManager.clearAll()
            emit(Resource.Error("Gagal logout, membersihkan sesi lokal."))
        }
    }

    fun isLoggedIn(): Boolean = preferencesManager.isLoggedIn()
}