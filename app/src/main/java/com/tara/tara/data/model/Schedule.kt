package com.tara.tara.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Schedule(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("location")
    val location: String,

    @SerializedName("schedule_date")
    val scheduleDate: String,

    @SerializedName("target_audience")
    val targetAudience: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
) : Parcelable

data class ScheduleResponse(
    @SerializedName("data")
    val data: List<Schedule>,

    @SerializedName("links")
    val links: PaginationLinks,

    @SerializedName("meta")
    val meta: PaginationMeta
)
