package com.example.data

object VideoSourceType {
  const val PEXELS = "PEXELS"
  const val PIXABAY = "PIXABAY"
  const val CREATOR = "CREATOR"

  fun labelBn(source: String): String =
    when (source) {
      PEXELS -> "Pexels"
      PIXABAY -> "Pixabay"
      else -> "ক্রিয়েটর"
    }
}

object VideoCategories {
  const val ALL = "সব"
  val list: List<String> =
    listOf("প্রকৃতি", "টেকনোলজি", "শিক্ষা", "বিনোদন", "ভ্রমণ", "অন্যান্য")
  const val DEFAULT = "প্রকৃতি"
}

data class ManagedVideo(
  val id: String = "",
  val title: String,
  val description: String,
  val videoUrl: String,
  val thumbnailUrl: String,
  val sourceType: String,
  val creatorName: String,
  val category: String = VideoCategories.DEFAULT,
  val isSponsored: Boolean = false,
  val isPublished: Boolean = false,
  val rightsConfirmed: Boolean = true,
  val createdBy: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)
