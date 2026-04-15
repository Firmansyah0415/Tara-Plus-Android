package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Education(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("description")
    val description: String?,

    @SerializedName("video_url")
    val videoUrl: String?,

    @SerializedName("created_at")
    val createdAt: String?
) {
    val youtubeUrl: String?
        get() = videoUrl

    val thumbnailUrl: String?
        get() = videoUrl?.let { extractYouTubeThumbnail(it) }

    val categoryName: String?
        get() = null

    val duration: String?
        get() = null

    val viewsCount: Int?
        get() = null

    val publishedAt: String?
        get() = createdAt

    val formattedDuration: String
        get() = "Video"

    var parentCategoryName: String? = null
    private fun extractYouTubeThumbnail(url: String): String? {
        return try {
            val videoId = when {
                url.contains("youtu.be/") -> {
                    url.substringAfter("youtu.be/").substringBefore("?")
                }
                url.contains("youtube.com/watch?v=") -> {
                    url.substringAfter("v=").substringBefore("&")
                }
                else -> null
            }
            videoId?.let { "https://img.youtube.com/vi/$it/maxresdefault.jpg" }
        } catch (e: Exception) {
            null
        }
    }
}

data class EducationCategory(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")  // API menggunakan 'name' bukan 'title'
    val name: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("education_posts")
    val educationPosts: List<Education> = emptyList()
)

// Response untuk endpoint /api/education (categories)
data class EducationCategoryResponse(
    @SerializedName("data")
    val data: List<EducationCategory>
)

// Response untuk endpoint /api/education/categories/{slug} (education posts)
data class EducationPaginationResponse(
    @SerializedName("data")
    val data: List<Education>,

    @SerializedName("links")
    val links: PaginationLinks?,

    @SerializedName("meta")
    val meta: PaginationMeta?
)

data class EducationDetailResponse(
    @SerializedName("data")
    val data: Education?
)