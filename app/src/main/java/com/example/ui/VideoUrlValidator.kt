package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.VideoSourceType
import java.net.URI
import java.util.Locale

sealed class UrlValidationResult {
  data class Valid(val normalizedUrl: String, val host: String) : UrlValidationResult()
  data class Invalid(val errorBn: String) : UrlValidationResult()
}

object VideoUrlValidator {
  private val privateIpv4Regex =
    Regex("^(127\\.|10\\.|192\\.168\\.|169\\.254\\.|0\\.|172\\.(1[6-9]|2[0-9]|3[0-1])\\.)")

  fun validateExternalUrl(
    rawUrl: String,
    sourceType: String? = null,
    allowBlank: Boolean = false,
  ): UrlValidationResult {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
      return if (allowBlank) {
        UrlValidationResult.Valid("", "")
      } else {
        UrlValidationResult.Invalid("একটি বৈধ HTTPS লিঙ্ক দাও।")
      }
    }

    val parsed =
      try {
        URI(trimmed)
      } catch (_: Exception) {
        return UrlValidationResult.Invalid("লিঙ্কটির ফরম্যাট সঠিক নয়।")
      }

    val scheme = parsed.scheme?.lowercase(Locale.US)
    if (scheme != "https") {
      return UrlValidationResult.Invalid("নিরাপত্তার জন্য শুধুমাত্র https:// লিঙ্ক গ্রহণযোগ্য।")
    }

    if (parsed.userInfo != null) {
      return UrlValidationResult.Invalid("নিরাপত্তার জন্য এই ধরনের লিঙ্ক ব্যবহার করা যাবে না।")
    }

    val host = parsed.host?.lowercase(Locale.US)?.trimEnd('.')
    if (host.isNullOrBlank() || !host.contains(".")) {
      return UrlValidationResult.Invalid("সঠিক ডোমেইনসহ একটি পূর্ণাঙ্গ HTTPS লিঙ্ক দাও।")
    }

    if (
      host == "localhost" ||
        host.endsWith(".local") ||
        host.startsWith("[") ||
        privateIpv4Regex.containsMatchIn(host)
    ) {
      return UrlValidationResult.Invalid("প্রাইভেট বা লোকাল নেটওয়ার্ক লিঙ্ক ব্যবহার করা যাবে না।")
    }

    if (sourceType != null) {
      val sourceValid =
        when (sourceType) {
          VideoSourceType.PEXELS -> host == "pexels.com" || host.endsWith(".pexels.com")
          VideoSourceType.PIXABAY -> host == "pixabay.com" || host.endsWith(".pixabay.com")
          else -> true
        }
      if (!sourceValid) {
        val expected = if (sourceType == VideoSourceType.PEXELS) "pexels.com" else "pixabay.com"
        return UrlValidationResult.Invalid(
          "নির্বাচিত উৎসের সাথে মিল রেখে $expected ডোমেইনের লিঙ্ক দাও।"
        )
      }
    }

    return UrlValidationResult.Valid(trimmed, host)
  }

  fun safeHostLabel(rawUrl: String): String {
    return try {
      URI(rawUrl.trim()).host?.lowercase(Locale.US)?.removePrefix("www.") ?: "external"
    } catch (_: Exception) {
      "external"
    }
  }

  fun openAuthorizedExternalUrl(context: Context, rawUrl: String): Boolean {
    val validation = validateExternalUrl(rawUrl)
    if (validation !is UrlValidationResult.Valid || validation.normalizedUrl.isEmpty()) {
      return false
    }
    return try {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(validation.normalizedUrl)).apply {
          addCategory(Intent.CATEGORY_BROWSABLE)
        }
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    } catch (_: Exception) {
      false
    }
  }
}
