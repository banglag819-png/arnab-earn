package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val bio: String = "",
  val photoUrl: String = "",
  val demoCoins: Long = 0L,
  val videosCompleted: Long = 0L,
  val withdrawRequestCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudActivityRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val type: String = ActivityType.EARN,
  val coinsDelta: Long = 0L,
  val amountBdt: Double = 0.0,
  val paymentMethod: String = "",
  val phoneNumber: String = "",
  val title: String = "",
  val videoId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toDomain(): ActivityRecord =
    ActivityRecord(
      id = id,
      type = type,
      pointsDelta = coinsDelta.toInt(),
      amountBdt = amountBdt,
      paymentMethod = paymentMethod,
      phoneNumber = phoneNumber,
      title = title,
      videoId = videoId.ifBlank { null },
      timestampMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}

@Keep
@IgnoreExtraProperties
data class CloudManagedVideo(
  @DocumentId val id: String = "",
  val title: String = "",
  val description: String = "",
  val videoUrl: String = "",
  val thumbnailUrl: String = "",
  val sourceType: String = VideoSourceType.PEXELS,
  val category: String = VideoCategories.DEFAULT,
  val creatorName: String = "",
  val sponsored: Boolean = false,
  val published: Boolean = false,
  val rightsConfirmed: Boolean = true,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(): ManagedVideo =
    ManagedVideo(
      id = id,
      title = title,
      description = description,
      videoUrl = videoUrl,
      thumbnailUrl = thumbnailUrl,
      sourceType = sourceType,
      creatorName = creatorName,
      category = category,
      isSponsored = sponsored,
      isPublished = published,
      rightsConfirmed = rightsConfirmed,
      createdBy = createdBy,
      createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
      updatedAtMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}
