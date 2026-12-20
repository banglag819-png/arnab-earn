package com.example

import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.SupportCategory
import com.example.data.SupportStatus
import com.example.data.VideoSourceType
import com.example.data.WithdrawalStatus
import com.example.ui.ArnabEarnUiState
import com.example.ui.FormatUtils
import com.example.ui.HistoryFilter
import com.example.ui.PaymentMethod
import com.example.ui.UrlValidationResult
import com.example.ui.VideoUrlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArnabEarnAuditUnitTest {

  @Test
  fun formatUtils_coinsToBdt_matchesExactConversionTiers() {
    assertEquals(0.20, FormatUtils.coinsToBdt(2), 0.0001)
    assertEquals(2.00, FormatUtils.coinsToBdt(20), 0.0001)
    assertEquals(10.00, FormatUtils.coinsToBdt(100), 0.0001)
    assertEquals(50.00, FormatUtils.coinsToBdt(500), 0.0001)
    assertEquals(100.00, FormatUtils.coinsToBdt(1000), 0.0001)
    assertEquals("100.00", FormatUtils.formatBdt(FormatUtils.coinsToBdt(1000)))
  }

  @Test
  fun formatUtils_coinsToBdtLongOverload_avoidsIntegerOverflow() {
    val largeCoins = 3_000_000_000L
    assertEquals(300_000_000.0, FormatUtils.coinsToBdt(largeCoins), 0.001)
  }

  @Test
  fun formatUtils_bdPhoneValidation_acceptsValidAndRejectsInvalid() {
    assertTrue(FormatUtils.isValidBdPhone("01700000000"))
    assertTrue(FormatUtils.isValidBdPhone("01812345678"))
    assertTrue(FormatUtils.isValidBdPhone("019 8765-4321"))
    assertTrue(FormatUtils.isValidBdPhone("01300000000"))

    assertFalse(FormatUtils.isValidBdPhone(""))
    assertFalse(FormatUtils.isValidBdPhone("abc"))
    assertFalse(FormatUtils.isValidBdPhone("12345"))
    assertFalse(FormatUtils.isValidBdPhone("01100000000"))
    assertFalse(FormatUtils.isValidBdPhone("01200000000"))
    assertFalse(FormatUtils.isValidBdPhone("017000000001"))
  }

  @Test
  fun formatUtils_formatDate_handlesZeroAndValidTimestamp() {
    assertEquals("—", FormatUtils.formatDate(0L))
    assertEquals("—", FormatUtils.formatDate(-100L))
    assertTrue(FormatUtils.formatDate(1700000000000L).contains("2023"))
  }

  @Test
  fun videoUrlValidator_acceptsAuthorizedHttpsSources() {
    assertTrue(
      VideoUrlValidator.validateExternalUrl(
        "https://www.pexels.com/video/nature-clip-12345/",
        VideoSourceType.PEXELS,
      ) is UrlValidationResult.Valid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl(
        "https://pixabay.com/videos/forest-123/",
        VideoSourceType.PIXABAY,
      ) is UrlValidationResult.Valid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl(
        "https://creator-studio.example/watch/demo",
        VideoSourceType.CREATOR,
      ) is UrlValidationResult.Valid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("", allowBlank = true) is UrlValidationResult.Valid
    )
  }

  @Test
  fun videoUrlValidator_blocksUnsafeOrMismatchedUrls() {
    assertTrue(
      VideoUrlValidator.validateExternalUrl("http://www.pexels.com/video/1/")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://user:pass@www.pexels.com/video/1/")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://localhost/video")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://127.0.0.1/video")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://192.168.1.1/video")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://169.254.169.254/latest/meta-data/")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl(
        "https://pexels.com.evil.com/video/1/",
        VideoSourceType.PEXELS,
      ) is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl(
        "https://pixabay.com/videos/forest-1/",
        VideoSourceType.PEXELS,
      ) is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("https://10.0.0.5/internal")
        is UrlValidationResult.Invalid
    )
    assertTrue(
      VideoUrlValidator.validateExternalUrl("javascript:alert(1)")
        is UrlValidationResult.Invalid
    )
  }

  @Test
  fun arnabEarnUiState_goalProgressAndWithdrawEligibility() {
    val below = ArnabEarnUiState(totalPoints = 400)
    assertEquals(40.0, below.balanceBdt, 0.0001)
    assertEquals(0.4f, below.goalProgress, 0.0001f)
    assertEquals(600, below.remainingCoins)
    assertEquals(60.0, below.remainingBdt, 0.0001)
    assertFalse(below.canRequestWithdraw)

    val reached = ArnabEarnUiState(totalPoints = 1000)
    assertEquals(100.0, reached.balanceBdt, 0.0001)
    assertEquals(1.0f, reached.goalProgress, 0.0001f)
    assertEquals(0, reached.remainingCoins)
    assertEquals(0.0, reached.remainingBdt, 0.0001)
    assertTrue(reached.canRequestWithdraw)

    val over = ArnabEarnUiState(totalPoints = 1500)
    assertEquals(1.0f, over.goalProgress, 0.0001f)
    assertEquals(0, over.remainingCoins)
    assertEquals(0.0, over.remainingBdt, 0.0001)
    assertTrue(over.canRequestWithdraw)
  }

  @Test
  fun arnabEarnUiState_filteredRecords_filtersByType() {
    val records =
      listOf(
        ActivityRecord(
          id = "1",
          type = ActivityType.EARN,
          pointsDelta = 2,
          amountBdt = 0.2,
          title = "Earn 1",
        ),
        ActivityRecord(
          id = "2",
          type = ActivityType.WITHDRAW_DEMO,
          pointsDelta = 0,
          amountBdt = 100.0,
          paymentMethod = PaymentMethod.BKASH.displayNameBn,
          phoneNumber = "01700000000",
          title = "bKash Demo",
        ),
        ActivityRecord(
          id = "3",
          type = ActivityType.EARN,
          pointsDelta = 2,
          amountBdt = 0.2,
          title = "Earn 2",
        ),
      )

    assertEquals(3, ArnabEarnUiState(records = records, historyFilter = HistoryFilter.ALL).filteredRecords.size)
    assertEquals(2, ArnabEarnUiState(records = records, historyFilter = HistoryFilter.EARN).filteredRecords.size)
    assertEquals(1, ArnabEarnUiState(records = records, historyFilter = HistoryFilter.WITHDRAW).filteredRecords.size)
  }

  @Test
  fun domainLabels_paymentMethodsStatusesAndSupportCategories() {
    assertEquals("বিকাশ", PaymentMethod.BKASH.displayNameBn)
    assertEquals("নগদ", PaymentMethod.NAGAD.displayNameBn)

    assertEquals("অপেক্ষমাণ", WithdrawalStatus.labelBn(WithdrawalStatus.PENDING))
    assertEquals("অনুমোদিত", WithdrawalStatus.labelBn(WithdrawalStatus.APPROVED))
    assertEquals("প্রত্যাখ্যাত", WithdrawalStatus.labelBn(WithdrawalStatus.REJECTED))

    assertEquals(5, SupportCategory.ALL.size)
    assertEquals("ডেমো কয়েন", SupportCategory.labelBn(SupportCategory.DEMO_COINS))
    assertEquals("সমাধান হয়েছে", SupportStatus.labelBn(SupportStatus.RESOLVED))
  }
}
