package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

const val BOOTSTRAPPED_ADMIN_EMAIL = "banglag819@gmail.com"

fun Context?.findActivity(): Activity? {
  var current = this
  while (current is ContextWrapper) {
    if (current is Activity) return current
    current = current.baseContext
  }
  return null
}

fun isBootstrappedAdmin(user: FirebaseUser?): Boolean {
  if (user == null) return false
  return user.isEmailVerified && user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
}

suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
  val activity = context.findActivity() ?: return null
  val clientId = context.getString(R.string.default_web_client_id)
  if (clientId.isBlank()) return null

  return try {
    val credentialManager = CredentialManager.create(activity)
    val googleIdOption =
      GetGoogleIdOption.Builder()
        .setServerClientId(clientId)
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    val result = credentialManager.getCredential(context = activity, request = request)
    signInWithCredentialResponse(result)
  } catch (e: CancellationException) {
    throw e
  } catch (e: NoCredentialException) {
    Log.d("Auth", "No authorized Google account available for auto sign-in", e)
    null
  } catch (e: GetCredentialCancellationException) {
    Log.w("Auth", "Auto sign-in cancelled by user", e)
    null
  } catch (e: GetCredentialException) {
    Log.w("Auth", "Auto sign-in credential lookup failed", e)
    null
  } catch (e: Exception) {
    Log.e("Auth", "Unexpected auto sign-in error", e)
    null
  }
}

suspend fun onGoogleSignInClicked(context: Context): Result<FirebaseUser> {
  val activity = context.findActivity()
    ?: return Result.failure(IllegalStateException("Activity context unavailable"))
  val clientId = context.getString(R.string.default_web_client_id)
  if (clientId.isBlank()) {
    return Result.failure(IllegalStateException("Google Sign-In configuration missing"))
  }

  return try {
    val credentialManager = CredentialManager.create(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    val result = credentialManager.getCredential(context = activity, request = request)
    val user = signInWithCredentialResponse(result)
    if (user != null) {
      Result.success(user)
    } else {
      Result.failure(IllegalStateException("Google Sign-In returned no user"))
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: GetCredentialCancellationException) {
    Log.w("Auth", "User cancelled Google Sign-In", e)
    Result.failure(e)
  } catch (e: GoogleIdTokenParsingException) {
    Log.e("Auth", "Invalid Google ID token", e)
    Result.failure(e)
  } catch (e: GetCredentialException) {
    Log.e("Auth", "Google Sign-In failed", e)
    Result.failure(e)
  } catch (e: Exception) {
    Log.e("Auth", "Firebase Auth sign-in failed", e)
    Result.failure(e)
  }
}

private suspend fun signInWithCredentialResponse(result: GetCredentialResponse): FirebaseUser? {
  val credential = result.credential
  if (
    credential is CustomCredential &&
      credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
  ) {
    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
    val firebaseCredential =
      GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
    val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
    return authResult.user
  }
  return null
}

suspend fun signOutUser(context: Context) {
  withContext(NonCancellable) {
    try {
      val credentialManager = CredentialManager.create(context)
      credentialManager.clearCredentialState(ClearCredentialStateRequest())
    } catch (e: Exception) {
      Log.w("Auth", "Failed to clear credential state on sign-out", e)
    }
    Firebase.auth.signOut()
  }
}
