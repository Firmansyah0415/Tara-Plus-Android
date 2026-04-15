package com.tara.tara.data.repository

import com.tara.tara.data.model.GenericResponse
import com.tara.tara.data.model.UpdateUserResponse
import com.tara.tara.data.model.User
import com.tara.tara.data.remote.UserApiService
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userApiService: UserApiService
) {

    fun getUserProfile(): Flow<Resource<User>> = flow {
        try {
            emit(Resource.Loading())
            val response = userApiService.getUserProfile()
            if (response.isSuccessful) {
                // PERBAIKAN: Ekstrak objek 'User' dari 'response.body().data'
                val user = response.body()?.data
                if (user != null) {
                    emit(Resource.Success(user))
                } else {
                    emit(Resource.Error("Respon berhasil namun data kosong."))
                }
            } else {
                emit(Resource.Error("Gagal mengambil data profil: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    // ==========================================================
    // PERBAIKAN: Fungsi updateProfile yang baru
    // ==========================================================
    fun updateProfile(
        name: String,
        email: String,
        phone: String,
        address: String,
        gender: String,
        dateOfBirth: String,
        photoFile: File? // File foto bersifat opsional
    ): Flow<Resource<UpdateUserResponse>> = flow {
        try {
            emit(Resource.Loading())

            // 1. Siapkan semua data teks sebagai RequestBody
            val fields = mutableMapOf<String, RequestBody>()
            fields["name"] = name.toRequestBody("text/plain".toMediaTypeOrNull())
            fields["email"] = email.toRequestBody("text/plain".toMediaTypeOrNull())
            fields["phone"] = phone.toRequestBody("text/plain".toMediaTypeOrNull())
            fields["address"] = address.toRequestBody("text/plain".toMediaTypeOrNull())
            fields["gender"] = gender.toRequestBody("text/plain".toMediaTypeOrNull())
            fields["date_of_birth"] = dateOfBirth.toRequestBody("text/plain".toMediaTypeOrNull())

            // 2. Siapkan file gambar jika ada
            var photoPart: MultipartBody.Part? = null
            if (photoFile != null) {
                val requestFile = photoFile.asRequestBody("image/*".toMediaTypeOrNull())
                photoPart = MultipartBody.Part.createFormData("profile_photo", photoFile.name, requestFile)
            }

            // 3. Panggil API
            val response = userApiService.updateProfile(fields, photoPart)

            if (response.isSuccessful) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error("Gagal memperbarui profil: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Terjadi kesalahan saat update profil"))
        }
    }

//    fun changePassword(
//        currentPassword: String,
//        newPassword: String,
//        confirmPassword: String
//    ): Flow<Resource<GenericResponse>> = flow {
//        try {
//            emit(Resource.Loading())
//            val response = userApiService.changePassword(currentPassword, newPassword, confirmPassword)
//            if (response.isSuccessful) {
//                emit(Resource.Success(response.body()!!))
//            } else {
//                emit(Resource.Error("Gagal mengganti password: ${response.message()}"))
//            }
//        } catch (e: Exception) {
//            emit(Resource.Error("Terjadi kesalahan: ${e.localizedMessage}"))
//        }
//    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Flow<Resource<GenericResponse>> = flow {
        try {
            emit(Resource.Loading())
            val response = userApiService.changePassword(currentPassword, newPassword, confirmPassword)
            if (response.isSuccessful) {
                emit(Resource.Success(response.body()!!))
            } else {
                // Baca error body
                val errorBody = response.errorBody()?.string()
                emit(Resource.Error("Gagal mengganti password: $errorBody"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }


}