package com.example.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreSupportRepository(
  private val firestore: FirebaseFirestore,
  private val userId: String,
) {
  private val ticketsRef
    get() = firestore.collection("supportTickets")

  fun observeUserTickets(): Flow<List<SupportTicket>> = callbackFlow {
    if (userId.isBlank()) {
      trySend(emptyList())
      close()
      return@callbackFlow
    }
    val path = ticketsRef.path
    val registration =
      ticketsRef
        .whereEqualTo("userId", userId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, path)
            close(error)
            return@addSnapshotListener
          }
          val list =
            snapshot
              ?.documents
              ?.mapNotNull { doc -> parseSupportTicket(doc) }
              ?.sortedByDescending { it.createdAtMillis }
              .orEmpty()
          trySend(list)
        }
    awaitClose { registration.remove() }
  }

  suspend fun submitTicket(
    userDisplayName: String,
    userEmail: String,
    category: String,
    subject: String,
    message: String,
  ): Result<Unit> {
    if (userId.isBlank()) {
      return Result.failure(IllegalStateException("User is not signed in."))
    }
    val safeEmail = userEmail.trim().take(254)
    val safeName =
      userDisplayName
        .trim()
        .ifBlank { safeEmail.substringBefore('@').ifBlank { "Arnab User" } }
        .take(120)
    val safeCategory = if (category in SupportCategory.ALL) category else SupportCategory.GENERAL
    val safeSubject = subject.trim().take(120)
    val safeMessage = message.trim().take(1500)

    if (safeSubject.length < 3 || safeMessage.length < 10) {
      return Result.failure(IllegalArgumentException("Subject or message is too short."))
    }

    val docRef = ticketsRef.document()
    return try {
      val payload =
        mapOf<String, Any>(
          "userId" to userId,
          "userDisplayName" to safeName,
          "userEmail" to safeEmail,
          "category" to safeCategory,
          "subject" to safeSubject,
          "message" to safeMessage,
          "status" to SupportStatus.OPEN,
          "demoOnly" to true,
          "adminReply" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docRef.path)
      Result.failure(e)
    }
  }

  private fun parseSupportTicket(doc: DocumentSnapshot): SupportTicket? {
    val data = doc.data ?: return null
    val createdTs =
      doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    val updatedTs =
      doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    return SupportTicket(
      id = doc.id,
      userId = data["userId"] as? String ?: "",
      userDisplayName = data["userDisplayName"] as? String ?: "",
      userEmail = data["userEmail"] as? String ?: "",
      category = data["category"] as? String ?: SupportCategory.GENERAL,
      subject = data["subject"] as? String ?: "",
      message = data["message"] as? String ?: "",
      status = data["status"] as? String ?: SupportStatus.OPEN,
      demoOnly = data["demoOnly"] as? Boolean ?: true,
      adminReply = data["adminReply"] as? String ?: "",
      createdAtMillis = createdTs?.toDate()?.time ?: System.currentTimeMillis(),
      updatedAtMillis = updatedTs?.toDate()?.time ?: System.currentTimeMillis(),
    )
  }
}
