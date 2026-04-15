package com.tara.tara.data.remote

import com.tara.tara.data.model.GenericResponse
import com.tara.tara.data.model.UpdateUserResponse
import com.tara.tara.data.model.UserResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap

interface UserApiService {

    @GET("user")
    suspend fun getUserProfile(): Response<UserResponse>

    // ==========================================================
    // PERBAIKAN: Satu fungsi untuk update semua data (teks dan foto)
    // Menggunakan @Multipart untuk mengirim data form
    // ==========================================================
    @Multipart
    @POST("user/update") // Sesuaikan dengan endpoint Anda
    suspend fun updateProfile(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part profile_photo: MultipartBody.Part? // Foto bersifat opsional
    ): Response<UpdateUserResponse>

    @FormUrlEncoded
    @POST("change-password") // tanpa slash depan
    @Headers("Accept: application/json")
    suspend fun changePassword(
        @Field("current_password") currentPassword: String,
        @Field("new_password") newPassword: String,
        @Field("new_password_confirmation") newPasswordConfirmation: String
    ): Response<GenericResponse>

}