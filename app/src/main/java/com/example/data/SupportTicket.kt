package com.example.data

object SupportCategory {
  const val GENERAL = "GENERAL"
  const val DEMO_COINS = "DEMO_COINS"
  const val WITHDRAWAL = "WITHDRAWAL"
  const val ACCOUNT = "ACCOUNT"
  const val BUG = "BUG"

  val ALL = listOf(GENERAL, DEMO_COINS, WITHDRAWAL, ACCOUNT, BUG)

  fun labelBn(category: String): String =
    when (category) {
      GENERAL -> "সাধারণ"
      DEMO_COINS -> "ডেমো কয়েন"
      WITHDRAWAL -> "ডেমো উত্তোলন"
      ACCOUNT -> "অ্যাকাউন্ট"
      BUG -> "সমস্যা / বাগ"
      else -> "সাধারণ"
    }
}

object SupportStatus {
  const val OPEN = "OPEN"
  const val IN_PROGRESS = "IN_PROGRESS"
  const val RESOLVED = "RESOLVED"

  fun labelBn(status: String): String =
    when (status) {
      OPEN -> "অপেক্ষমাণ"
      IN_PROGRESS -> "চলমান"
      RESOLVED -> "সমাধান হয়েছে"
      else -> "অপেক্ষমাণ"
    }
}

data class SupportTicket(
  val id: String = "",
  val userId: String = "",
  val userDisplayName: String = "",
  val userEmail: String = "",
  val category: String = SupportCategory.GENERAL,
  val subject: String = "",
  val message: String = "",
  val status: String = SupportStatus.OPEN,
  val demoOnly: Boolean = true,
  val adminReply: String = "",
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
)
