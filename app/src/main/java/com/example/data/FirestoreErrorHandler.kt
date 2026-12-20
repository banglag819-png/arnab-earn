package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
  CREATE,
  UPDATE,
  DELETE,
  LIST,
  GET,
  WRITE,
}

fun handleFirestoreError(
  exception: Exception,
  operationType: OperationType,
  path: String?,
) {
  val currentUser = Firebase.auth.currentUser
  val providers = JSONArray()
  currentUser?.providerData?.forEach { info ->
    providers.put(
      JSONObject().apply {
        put("providerId", info.providerId)
        put("hasEmail", !info.email.isNullOrBlank())
      }
    )
  }

  val authInfo =
    JSONObject().apply {
      put("userId", currentUser?.uid ?: JSONObject.NULL)
      put("hasEmail", !currentUser?.email.isNullOrBlank())
      put("emailVerified", currentUser?.isEmailVerified ?: false)
      put("isAnonymous", currentUser?.isAnonymous ?: false)
      put("providerInfo", providers)
    }

  val payload =
    JSONObject().apply {
      put("error", exception.message ?: exception.toString())
      put("operationType", operationType.name)
      put("path", path ?: JSONObject.NULL)
      put("authInfo", authInfo)
    }

  Log.e("FirestoreError", payload.toString(), exception)
}
