package com.example.data

object ActivityType {
  const val EARN = "EARN"
  const val WITHDRAW_DEMO = "WITHDRAW_DEMO"
}

data class ActivityRecord(
  val id: String = "",
  val type: String,
  val pointsDelta: Int,
  val amountBdt: Double,
  val paymentMethod: String = "",
  val phoneNumber: String = "",
  val title: String,
  val videoId: String? = null,
  val timestampMillis: Long = System.currentTimeMillis(),
)
