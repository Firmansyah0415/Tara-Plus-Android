package com.tara.tara.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_history")
data class BmiHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val date: String,      // Format: dd MMM yyyy, HH:mm
    val bmi: Float,
    val weight: Float,
    val height: Float,
    val category: String,  // "Adult" atau "Child"
    val status: String,    // "Normal", "Obesitas", dll
    val gender: String,
    val age: Int
)
