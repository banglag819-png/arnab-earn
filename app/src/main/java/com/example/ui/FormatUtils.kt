package com.example.ui

import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
  const val COINS_PER_BDT = 10.0
  const val MIN_WITHDRAW_COINS = 1000
  const val MIN_WITHDRAW_BDT = 100.0
  const val TARGET_VIDEOS_FOR_WITHDRAW = 500

  fun coinsToBdt(coins: Int): Double = coins / COINS_PER_BDT

  fun coinsToBdt(coins: Long): Double = coins / COINS_PER_BDT

  private val englishToBanglaMap =
    mapOf(
      '0' to '০',
      '1' to '১',
      '2' to '২',
      '3' to '৩',
      '4' to '৪',
      '5' to '৫',
      '6' to '৬',
      '7' to '৭',
      '8' to '৮',
      '9' to '৯',
    )

  fun formatBdt(amount: Double): String = String.format(Locale.US, "%.2f", amount)

  fun toBanglaDigits(input: String): String =
    input.map { englishToBanglaMap[it] ?: it }.joinToString("")

  fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    return formatter.format(Date(millis))
  }

  fun formatDate(millis: Long): String {
    if (millis <= 0L) return "—"
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return formatter.format(Date(millis))
  }

  fun isValidBdPhone(raw: String): Boolean {
    val cleaned = raw.trim().replace(" ", "").replace("-", "")
    return cleaned.matches(Regex("^01[3-9]\\d{8}$"))
  }

  fun maskColorAlpha(color: Color, alpha: Float): Color = color.copy(alpha = alpha)
}
