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

class FirestoreWithdrawalRepository(
  private val firestore: FirebaseFirestore,
  private val currentUserId: String,
) {
  private val requestsRef
    get() = firestore.collection("withdrawalRequests")

  fun observeUserWithdrawals(): Flow<List<WithdrawalRequest>> = callbackFlow {
    val query = requestsRef.whereEqualTo("userId", currentUserId)
    val registration =
      query.addSnapshotListener { snapshot, error ->
        if (error != null) {
          handleFirestoreError(error, OperationType.LIST, requestsRef.path)
          close(error)
          return@addSnapshotListener
        }
        val list =
          snapshot?.documents
            ?.mapNotNull { parseRequest(it) }
            ?.sortedByDescending { it.createdAtMillis }
            .orEmpty()
        trySend(list)
      }
    awaitClose { registration.remove() }
  }

  fun observeAllWithdrawalsForAdmin(): Flow<List<WithdrawalRequest>> = callbackFlow {
    val registration =
      requestsRef
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, requestsRef.path)
            close(error)
            return@addSnapshotListener
          }
          val list =
            snapshot?.documents
              ?.mapNotNull { parseRequest(it) }
              ?.sortedByDescending { it.createdAtMillis }
              .orEmpty()
          trySend(list)
        }
    awaitClose { registration.remove() }
  }

  suspend fun reviewWithdrawal(
    requestId: String,
    newStatus: String,
    adminNote: String,
  ): Result<Unit> {
    if (requestId.isBlank()) {
      return Result.failure(IllegalArgumentException("Missing withdrawal request ID"))
    }
    if (newStatus !in WithdrawalStatus.all) {
      return Result.failure(IllegalArgumentException("Invalid withdrawal status"))
    }
    val docRef = requestsRef.document(requestId)
    return try {
      docRef
        .update(
          mapOf(
            "status" to newStatus,
            "adminNote" to adminNote.trim().take(300),
            "reviewedBy" to currentUserId,
            "reviewedAt" to FieldValue.serverTimestamp(),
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

  private fun parseRequest(doc: DocumentSnapshot): WithdrawalRequest? {
    val data = doc.data ?: return null
    val created = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    val reviewed = doc.getTimestamp("reviewedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    return WithdrawalRequest(
      id = doc.id,
      userId = data["userId"] as? String ?: "",
      userDisplayName = data["userDisplayName"] as? String ?: "",
      userEmail = data["userEmail"] as? String ?: "",
      paymentMethod = data["paymentMethod"] as? String ?: "বিকাশ",
      demoNumber = data["demoNumber"] as? String ?: "",
      coinsRequested = (data["coinsRequested"] as? Number)?.toInt() ?: 0,
      amountBdt = (data["amountBdt"] as? Number)?.toDouble() ?: 0.0,
      status = data["status"] as? String ?: WithdrawalStatus.PENDING,
      demoOnly = data["demoOnly"] as? Boolean ?: true,
      adminNote = data["adminNote"] as? String ?: "",
      createdAtMillis = created?.toDate()?.time ?: System.currentTimeMillis(),
      updatedAtMillis = updated?.toDate()?.time ?: System.currentTimeMillis(),
      reviewedAtMillis = reviewed?.toDate()?.time,
      reviewedBy = data["reviewedBy"] as? String ?: "",
    )
  }
}
