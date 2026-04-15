package com.tara.tara.data.remote.api

import com.tara.tara.data.model.AuthResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST


interface AuthApiService {

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("phone") phone: String, // Kunci "phone", bukan "phone_number"
        @Field("password") password: String
    ): Response<AuthResponse>

    // Endpoint register, disesuaikan dengan api.php
    // Menggunakan @FormUrlEncoded dan @Field untuk mengirim data formulir
    @FormUrlEncoded
    @POST("register")
    suspend fun register(
        @Field("name") name: String,
        @Field("phone") phone: String,
        @Field("date_of_birth") dateOfBirth: String,
        @Field("gender") gender: String,
        @Field("address") address: String,
        @Field("password") password: String,
        @Field("password_confirmation") passwordConfirmation: String
    ): Response<AuthResponse>

}