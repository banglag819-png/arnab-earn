package com.example.data

import com.example.ui.FormatUtils
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val DEMO_COINS_STEP = 2L
private const val DEMO_BDT_PER_VIDEO = 0.20

class FirestoreUserRepository(
  private val firestore: FirebaseFirestore,
  private val userId: String,
) {
  private val userDocRef
    get() = firestore.collection("users").document(userId)

  private val activitiesRef
    get() = userDocRef.collection("activities")

  private val claimedVideosRef
    get() = userDocRef.collection("claimedVideos")

  val userProfile: Flow<UserProfile?> = callbackFlow {
    val path = userDocRef.path
    val registration =
      userDocRef.addSnapshotListener { snapshot, error ->
        if (error != null) {
          handleFirestoreError(error, OperationType.GET, path)
          close(error)
          return@addSnapshotListener
        }
        if (snapshot == null || !snapshot.exists()) {
          trySend(null)
          return@addSnapshotListener
        }
        val profile = parseUserProfile(snapshot)
        trySend(profile)
      }
    awaitClose { registration.remove() }
  }

  val allRecords: Flow<List<ActivityRecord>> = callbackFlow {
    val path = activitiesRef.path
    val registration =
      activitiesRef
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, path)
            close(error)
            return@addSnapshotListener
          }
          val list =
            snapshot?.documents?.mapNotNull { doc -> parseActivityRecord(doc) }.orEmpty()
          trySend(list)
        }
    awaitClose { registration.remove() }
  }

  val claimedVideoIds: Flow<Set<String>> = callbackFlow {
    val path = claimedVideosRef.path
    val registration =
      claimedVideosRef.addSnapshotListener { snapshot, error ->
        if (error != null) {
          handleFirestoreError(error, OperationType.LIST, path)
          close(error)
          return@addSnapshotListener
        }
        val ids = snapshot?.documents?.map { it.id }?.toSet().orEmpty()
        trySend(ids)
      }
    awaitClose { registration.remove() }
  }

  suspend fun ensureUserProfile(
    displayName: String,
    email: String,
    photoUrl: String?,
  ): Result<Unit> {
    val safeName = displayName.trim().ifBlank { email.substringBefore('@').ifBlank { "Arnab User" } }.take(120)
    val safeEmail = email.trim().take(254)
    val safePhoto = photoUrl?.trim()?.takeIf { it.startsWith("https://") && it.length <= 1000 }

    return try {
      val snapshot = userDocRef.get().await()
      if (!snapshot.exists()) {
        val payload =
          mutableMapOf<String, Any>(
            "userId" to userId,
            "displayName" to safeName,
            "email" to safeEmail,
            "demoCoins" to 0L,
            "videosCompleted" to 0L,
            "withdrawRequestCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        if (safePhoto != null) {
          payload["photoUrl"] = safePhoto
        }
        userDocRef.set(payload).await()
      } else {
        val existingName = snapshot.getString("displayName").orEmpty()
        val existingEmail = snapshot.getString("email").orEmpty()
        val existingPhoto = snapshot.getString("photoUrl")
        val updates = mutableMapOf<String, Any>()
        if (existingName.isBlank()) updates["displayName"] = safeName
        if (existingEmail != safeEmail) updates["email"] = safeEmail
        if (safePhoto != null && existingPhoto != safePhoto) updates["photoUrl"] = safePhoto
        if (updates.isNotEmpty()) {
          updates["updatedAt"] = FieldValue.serverTimestamp()
          userDocRef.update(updates).await()
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
      Result.failure(e)
    }
  }

  suspend fun updateProfile(
    displayName: String,
    bio: String,
  ): Result<Unit> {
    val safeName = displayName.trim().take(120)
    val safeBio = bio.trim().take(160)
    if (safeName.isEmpty()) {
      return Result.failure(IllegalArgumentException("Display name cannot be blank."))
    }
    return try {
      userDocRef
        .update(
          mapOf(
            "displayName" to safeName,
            "bio" to safeBio,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
      Result.failure(e)
    }
  }

  suspend fun recordVideoEarned(title: String = "ভিডিও দেখা সম্পন্ন"): Result<Unit> {
    val safeTitle = title.trim().ifBlank { "ভিডিও দেখা সম্পন্ন" }.take(160)
    return try {
      firestore
        .runTransaction { tx ->
          val userSnap = tx.get(userDocRef)
          if (!userSnap.exists()) {
            throw IllegalStateException("User profile missing.")
          }
          val currentCoins = (userSnap.get("demoCoins") as? Number)?.toLong() ?: 0L
          val currentVideos = (userSnap.get("videosCompleted") as? Number)?.toLong() ?: 0L

          val activityRef = activitiesRef.document()
          val activityPayload =
            mapOf<String, Any>(
              "userId" to userId,
              "type" to ActivityType.EARN,
              "coinsDelta" to DEMO_COINS_STEP,
              "amountBdt" to DEMO_BDT_PER_VIDEO,
              "paymentMethod" to "",
              "phoneNumber" to "",
              "title" to safeTitle,
              "createdAt" to FieldValue.serverTimestamp(),
            )

          tx.set(activityRef, activityPayload)
          tx.update(
            userDocRef,
            mapOf(
              "demoCoins" to currentCoins + DEMO_COINS_STEP,
              "videosCompleted" to currentVideos + 1L,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
      Result.failure(e)
    }
  }

  suspend fun claimLibraryVideoRewardOnce(video: ManagedVideo): Result<Boolean> {
    if (video.isSponsored || !video.isPublished || video.id.isBlank()) {
      return Result.success(false)
    }
    val safeTitle = video.title.trim().ifBlank { "ভিডিও লাইব্রেরি" }.take(160)
    val claimDocRef = claimedVideosRef.document(video.id)

    return try {
      val granted =
        firestore
          .runTransaction { tx ->
            val claimSnap = tx.get(claimDocRef)
            if (claimSnap.exists()) {
              return@runTransaction false
            }
            val userSnap = tx.get(userDocRef)
            if (!userSnap.exists()) {
              throw IllegalStateException("User profile missing.")
            }
            val currentCoins = (userSnap.get("demoCoins") as? Number)?.toLong() ?: 0L
            val currentVideos = (userSnap.get("videosCompleted") as? Number)?.toLong() ?: 0L

            tx.set(
              claimDocRef,
              mapOf<String, Any>(
                "userId" to userId,
                "videoId" to video.id,
                "coinsAwarded" to DEMO_COINS_STEP,
                "claimedAt" to FieldValue.serverTimestamp(),
              ),
            )

            val activityRef = activitiesRef.document()
            tx.set(
              activityRef,
              mapOf<String, Any>(
                "userId" to userId,
                "type" to ActivityType.EARN,
                "coinsDelta" to DEMO_COINS_STEP,
                "amountBdt" to DEMO_BDT_PER_VIDEO,
                "paymentMethod" to "",
                "phoneNumber" to "",
                "title" to safeTitle,
                "videoId" to video.id,
                "createdAt" to FieldValue.serverTimestamp(),
              ),
            )

            tx.update(
              userDocRef,
              mapOf(
                "demoCoins" to currentCoins + DEMO_COINS_STEP,
                "videosCompleted" to currentVideos + 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
            true
          }
          .await()
      Result.success(granted)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, claimDocRef.path)
      Result.failure(e)
    }
  }

  suspend fun recordDemoWithdrawRequest(
    method: String,
    demoNumber: String,
    userDisplayName: String,
    userEmail: String,
  ): Result<Boolean> {
    val safeMethod = method.trim().take(40)
    val safeNumber = demoNumber.trim().take(40)
    val safeEmail = userEmail.trim().take(254)
    val safeName =
      userDisplayName.trim().ifBlank { safeEmail.substringBefore('@').ifBlank { "Arnab User" } }.take(120)
    val safeTitle = "$safeMethod ডেমো উত্তোলন".take(160)
    val withdrawalRequestsRef = firestore.collection("withdrawalRequests")

    return try {
      val allowed =
        firestore
          .runTransaction { tx ->
            val userSnap = tx.get(userDocRef)
            if (!userSnap.exists()) {
              throw IllegalStateException("User profile missing.")
            }
            val currentCoins = (userSnap.get("demoCoins") as? Number)?.toLong() ?: 0L
            val currentWithdraws =
              (userSnap.get("withdrawRequestCount") as? Number)?.toLong() ?: 0L

            if (currentCoins < FormatUtils.MIN_WITHDRAW_COINS.toLong()) {
              return@runTransaction false
            }

            val computedBdt = FormatUtils.coinsToBdt(currentCoins)
            val requestRef = withdrawalRequestsRef.document()
            tx.set(
              requestRef,
              mapOf<String, Any>(
                "userId" to userId,
                "userDisplayName" to safeName,
                "userEmail" to safeEmail,
                "paymentMethod" to safeMethod,
                "demoNumber" to safeNumber,
                "coinsRequested" to currentCoins,
                "amountBdt" to computedBdt,
                "status" to WithdrawalStatus.PENDING,
                "demoOnly" to true,
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )

            val activityRef = activitiesRef.document()
            tx.set(
              activityRef,
              mapOf<String, Any>(
                "userId" to userId,
                "type" to ActivityType.WITHDRAW_DEMO,
                "coinsDelta" to 0L,
                "amountBdt" to computedBdt,
                "paymentMethod" to safeMethod,
                "phoneNumber" to safeNumber,
                "title" to safeTitle,
                "createdAt" to FieldValue.serverTimestamp(),
              ),
            )
            tx.update(
              userDocRef,
              mapOf(
                "withdrawRequestCount" to currentWithdraws + 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
            true
          }
          .await()
      Result.success(allowed)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, withdrawalRequestsRef.path)
      Result.failure(e)
    }
  }

  suspend fun resetDemoData(): Result<Unit> {
    return try {
      val activityDocs = activitiesRef.get().await().documents
      val claimedDocs = claimedVideosRef.get().await().documents
      val withdrawalDocs =
        firestore
          .collection("withdrawalRequests")
          .whereEqualTo("userId", userId)
          .get()
          .await()
          .documents
      val allRefs =
        activityDocs.map { it.reference } +
          claimedDocs.map { it.reference } +
          withdrawalDocs.map { it.reference }

      allRefs.chunked(400).forEach { chunk ->
        val batch = firestore.batch()
        chunk.forEach { ref -> batch.delete(ref) }
        batch.commit().await()
      }

      userDocRef
        .update(
          mapOf(
            "demoCoins" to 0L,
            "videosCompleted" to 0L,
            "withdrawRequestCount" to 0L,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, userDocRef.path)
      Result.failure(e)
    }
  }

  suspend fun isAdminInDatabase(): Boolean {
    return try {
      val snap = firestore.collection("admins").document(userId).get().await()
      snap.exists()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, "admins/$userId")
      false
    }
  }

  private fun parseUserProfile(doc: DocumentSnapshot): UserProfile {
    val data = doc.data ?: return UserProfile(id = doc.id, userId = userId)
    return UserProfile(
      id = doc.id,
      userId = data["userId"] as? String ?: doc.id,
      displayName = data["displayName"] as? String ?: "",
      email = data["email"] as? String ?: "",
      bio = data["bio"] as? String ?: "",
      photoUrl = data["photoUrl"] as? String ?: "",
      demoCoins = (data["demoCoins"] as? Number)?.toLong() ?: 0L,
      videosCompleted = (data["videosCompleted"] as? Number)?.toLong() ?: 0L,
      withdrawRequestCount = (data["withdrawRequestCount"] as? Number)?.toLong() ?: 0L,
      createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
    )
  }

  private fun parseActivityRecord(doc: DocumentSnapshot): ActivityRecord? {
    val data = doc.data ?: return null
    val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    return ActivityRecord(
      id = doc.id,
      type = data["type"] as? String ?: ActivityType.EARN,
      pointsDelta = ((data["coinsDelta"] as? Number)?.toInt()) ?: 0,
      amountBdt = ((data["amountBdt"] as? Number)?.toDouble()) ?: 0.0,
      paymentMethod = data["paymentMethod"] as? String ?: "",
      phoneNumber = data["phoneNumber"] as? String ?: "",
      title = data["title"] as? String ?: "কার্যক্রম",
      videoId = (data["videoId"] as? String)?.ifBlank { null },
      timestampMillis = ts?.toDate()?.time ?: System.currentTimeMillis(),
    )
  }
}
