package com.tara.tara.data.remote.api

import android.content.Context
import android.util.Log
import com.tara.tara.data.model.ScheduleResponse
import com.tara.tara.util.Constants
import com.tara.tara.util.PreferencesManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface ScheduleApiService {

    @GET("appointments")
    suspend fun getUpcomingSchedules(
        @Query("page") page: Int = 1
    ): Response<ScheduleResponse>

    @GET("appointments/history")
    suspend fun getScheduleHistory(
        @Query("page") page: Int = 1
    ): Response<ScheduleResponse>

    companion object {
        private const val TAG = "ScheduleApiService"

        fun create(context: Context): ScheduleApiService {
            // Auth interceptor
            val authInterceptor = Interceptor { chain ->
                val preferencesManager = PreferencesManager(context)
                val token = preferencesManager.getToken()

                val requestBuilder = chain.request().newBuilder()

                if (!token.isNullOrEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                    Log.d(TAG, "Adding auth token: Bearer ${token.take(10)}...")
                } else {
                    Log.w(TAG, "No auth token found!")
                }

                requestBuilder.addHeader("Accept", "application/json")
                requestBuilder.addHeader("Content-Type", "application/json")

                chain.proceed(requestBuilder.build())
            }

            // Logging interceptor
            val loggingInterceptor = HttpLoggingInterceptor { message ->
                Log.d(TAG, message)
            }.apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            // OkHttp client
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            Log.d(TAG, "Base URL: ${Constants.BASE_URL}")
            return retrofit.create(ScheduleApiService::class.java)
        }
    }
}