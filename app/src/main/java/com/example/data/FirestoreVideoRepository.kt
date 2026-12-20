package com.example.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreVideoRepository(
  private val firestore: FirebaseFirestore,
  private val currentUserId: String,
) {
  private val videosRef
    get() = firestore.collection("managedVideos")

  fun observePublishedVideos(): Flow<List<ManagedVideo>> = callbackFlow {
    val query = videosRef.whereEqualTo("published", true)
    val registration =
      query.addSnapshotListener { snapshot, error ->
        if (error != null) {
          handleFirestoreError(error, OperationType.LIST, videosRef.path)
          close(error)
          return@addSnapshotListener
        }
        val list =
          snapshot?.documents?.mapNotNull { parseVideo(it) }?.sortedByDescending { it.updatedAtMillis }
            .orEmpty()
        trySend(list)
      }
    awaitClose { registration.remove() }
  }

  fun observeAllVideosForAdmin(): Flow<List<ManagedVideo>> = callbackFlow {
    val registration =
      videosRef
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, videosRef.path)
            close(error)
            return@addSnapshotListener
          }
          val list =
            snapshot?.documents?.mapNotNull { parseVideo(it) }?.sortedByDescending { it.updatedAtMillis }
              .orEmpty()
          trySend(list)
        }
    awaitClose { registration.remove() }
  }

  suspend fun createVideo(video: ManagedVideo): Result<String> {
    return try {
      val docRef = videosRef.document()
      val payload =
        mapOf<String, Any>(
          "title" to video.title.trim().take(160),
          "description" to video.description.trim().take(2000),
          "videoUrl" to video.videoUrl.trim().take(1000),
          "thumbnailUrl" to video.thumbnailUrl.trim().take(1000),
          "sourceType" to video.sourceType,
          "category" to video.category.trim().ifBlank { VideoCategories.DEFAULT }.take(60),
          "creatorName" to video.creatorName.trim().take(120),
          "sponsored" to video.isSponsored,
          "published" to video.isPublished,
          "rightsConfirmed" to true,
          "createdBy" to currentUserId,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, videosRef.path)
      Result.failure(e)
    }
  }

  suspend fun updateVideo(video: ManagedVideo): Result<Unit> {
    if (video.id.isBlank()) {
      return Result.failure(IllegalArgumentException("Missing video ID"))
    }
    val docRef = videosRef.document(video.id)
    return try {
      val updates =
        mapOf<String, Any>(
          "title" to video.title.trim().take(160),
          "description" to video.description.trim().take(2000),
          "videoUrl" to video.videoUrl.trim().take(1000),
          "thumbnailUrl" to video.thumbnailUrl.trim().take(1000),
          "sourceType" to video.sourceType,
          "category" to video.category.trim().ifBlank { VideoCategories.DEFAULT }.take(60),
          "creatorName" to video.creatorName.trim().take(120),
          "sponsored" to video.isSponsored,
          "published" to video.isPublished,
          "rightsConfirmed" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun setPublished(videoId: String, published: Boolean): Result<Unit> {
    if (videoId.isBlank()) return Result.failure(IllegalArgumentException("Missing video ID"))
    val docRef = videosRef.document(videoId)
    return try {
      docRef
        .update(
          mapOf(
            "published" to published,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun deleteVideo(videoId: String): Result<Unit> {
    if (videoId.isBlank()) return Result.failure(IllegalArgumentException("Missing video ID"))
    val docRef = videosRef.document(videoId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      Result.failure(e)
    }
  }

  private fun parseVideo(doc: DocumentSnapshot): ManagedVideo? {
    val data = doc.data ?: return null
    val created = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    return ManagedVideo(
      id = doc.id,
      title = data["title"] as? String ?: "",
      description = data["description"] as? String ?: "",
      videoUrl = data["videoUrl"] as? String ?: "",
      thumbnailUrl = data["thumbnailUrl"] as? String ?: "",
      sourceType = data["sourceType"] as? String ?: VideoSourceType.PEXELS,
      creatorName = data["creatorName"] as? String ?: "",
      category = data["category"] as? String ?: VideoCategories.DEFAULT,
      isSponsored = data["sponsored"] as? Boolean ?: false,
      isPublished = data["published"] as? Boolean ?: false,
      rightsConfirmed = data["rightsConfirmed"] as? Boolean ?: true,
      createdBy = data["createdBy"] as? String ?: "",
      createdAtMillis = created?.toDate()?.time ?: System.currentTimeMillis(),
      updatedAtMillis = updated?.toDate()?.time ?: System.currentTimeMillis(),
    )
  }
}
