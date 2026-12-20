package com.example.data

object WithdrawalStatus {
  const val PENDING = "PENDING"
  const val APPROVED = "APPROVED"
  const val REJECTED = "REJECTED"

  val all: List<String> = listOf(PENDING, APPROVED, REJECTED)

  fun labelBn(status: String): String =
    when (status) {
      APPROVED -> "অনুমোদিত"
      REJECTED -> "প্রত্যাখ্যাত"
      else -> "অপেক্ষমাণ"
    }

  fun labelEn(status: String): String =
    when (status) {
      APPROVED -> "Approved"
      REJECTED -> "Rejected"
      else -> "Pending"
    }
}

data class WithdrawalRequest(
  val id: String = "",
  val userId: String = "",
  val userDisplayName: String = "",
  val userEmail: String = "",
  val paymentMethod: String = "বিকাশ",
  val demoNumber: String = "",
  val coinsRequested: Int = 0,
  val amountBdt: Double = 0.0,
  val status: String = WithdrawalStatus.PENDING,
  val demoOnly: Boolean = true,
  val adminNote: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val reviewedAtMillis: Long? = null,
  val reviewedBy: String = "",
)
