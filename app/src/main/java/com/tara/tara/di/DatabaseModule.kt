package com.tara.tara.di

import android.content.Context
import androidx.room.Room
import com.tara.tara.data.local.db.AppDatabase
import com.tara.tara.data.local.dao.BmiDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // Module ini hidup selama aplikasi hidup
object DatabaseModule {

    // 1. Menyediakan Instance Database Utama
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "tara_plus_database" // Nama file database di HP user
        ).fallbackToDestructiveMigration() // Aman untuk development (reset db jika struktur berubah)
            .build()
    }

    // 2. Menyediakan Instance BmiDao (Ini yang dicari oleh BmiRepository!)
    @Provides
    fun provideBmiDao(database: AppDatabase): BmiDao {
        return database.bmiDao()
    }
}