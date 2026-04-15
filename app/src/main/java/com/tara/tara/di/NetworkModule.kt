package com.tara.tara.di

import com.tara.tara.data.remote.UserApiService
import com.tara.tara.data.remote.api.AuthApiService
import com.tara.tara.data.remote.api.BalitaApiService
import com.tara.tara.data.remote.api.ConsultationApiService
import com.tara.tara.data.remote.api.EducationApiService
import com.tara.tara.data.remote.api.NotificationApiService
import com.tara.tara.data.remote.api.RecipeApiService
import com.tara.tara.data.remote.api.ScheduleApiService
import com.tara.tara.data.repository.BalitaRepository
import com.tara.tara.data.repository.ConsultationRepository
import com.tara.tara.data.repository.NotificationRepository
import com.tara.tara.util.Constants
import com.tara.tara.util.PreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /**
     * Menyediakan interceptor untuk menambahkan token otentikasi.
     */
    @Provides
    @Singleton
    fun provideAuthInterceptor(preferencesManager: PreferencesManager): Interceptor {
        return Interceptor { chain ->
            val originalRequest = chain.request()
            val token = preferencesManager.getToken()

            val newRequest = if (token != null) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                originalRequest
            }
            chain.proceed(newRequest)
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: Interceptor, // Ganti tipe data menjadi Interceptor
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEducationApiService(retrofit: Retrofit): EducationApiService {
        return retrofit.create(EducationApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    // TAMBAHKAN FUNGSI INI DI SINI
    @Provides
    @Singleton
    fun provideRecipeApiService(retrofit: Retrofit): RecipeApiService {
        return retrofit.create(RecipeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideScheduleApiService(retrofit: Retrofit): ScheduleApiService {
        return retrofit.create(ScheduleApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideConsultationApiService(retrofit: Retrofit): ConsultationApiService {
        return retrofit.create(ConsultationApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideConsultationRepository(apiService: ConsultationApiService): ConsultationRepository {
        return ConsultationRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideBalitaApiService(retrofit: Retrofit): BalitaApiService {
        return retrofit.create(BalitaApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBalitaRepository(apiService: BalitaApiService): BalitaRepository {
        return BalitaRepository(apiService)
    }

    @Provides
    @Singleton
    fun provideNotificationApiService(retrofit: Retrofit): NotificationApiService {
        return retrofit.create(NotificationApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNotificationRepository(apiService: NotificationApiService): NotificationRepository {
        return NotificationRepository(apiService)
    }
}