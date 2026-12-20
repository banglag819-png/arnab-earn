package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.FirestoreUserRepository
import com.example.data.FirestoreWithdrawalRepository
import com.example.data.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

const val DEMO_COINS_PER_VIDEO = 2

enum class AppTab {
  EARN,
  WALLET,
  HISTORY,
  PROFILE,
  ADMIN,
}

enum class HistoryFilter {
  ALL,
  EARN,
  WITHDRAW,
}

enum class PaymentMethod(val displayNameBn: String, val code: String) {
  BKASH("বিকাশ", "bKash"),
  NAGAD("নগদ", "Nagad"),
}

data class DemoVideoTask(
  val id: Int,
  val title: String,
  val category: String,
  val durationSeconds: Int,
  val rewardPoints: Int,
)

data class WithdrawDialogInfo(
  val method: PaymentMethod,
  val phoneNumber: String,
  val balanceBdt: Double,
)

data class ArnabEarnUiState(
  val accountName: String = "",
  val accountEmail: String = "",
  val accountBio: String = "",
  val accountPhotoUrl: String = "",
  val accountCreatedAtMillis: Long = 0L,
  val googleDisplayName: String = "",
  val isSavingProfile: Boolean = false,
  val profileFeedbackMessage: String? = null,
  val profileErrorMessage: String? = null,
  val totalPoints: Int = 0,
  val videoCount: Int = 0,
  val withdrawRequestCount: Int = 0,
  val records: List<ActivityRecord> = emptyList(),
  val withdrawalRequests: List<WithdrawalRequest> = emptyList(),
  val earnMessage: String = "ডেমো কয়েন সিস্টেম",
  val lastEarnedPulseId: Int = 0,
  val isWatchingVideo: Boolean = false,
  val isClaimingReward: Boolean = false,
  val isSyncingProfile: Boolean = true,
  val syncErrorMessage: String? = null,
  val activeVideoTitle: String? = null,
  val watchSecondsRemaining: Int = 0,
  val watchTotalSeconds: Int = 3,
  val selectedPaymentMethod: PaymentMethod = PaymentMethod.BKASH,
  val phoneNumberInput: String = "",
  val phoneError: String? = null,
  val isSubmittingWithdraw: Boolean = false,
  val withdrawResultMessage: String? = null,
  val withdrawDialogInfo: WithdrawDialogInfo? = null,
  val historyFilter: HistoryFilter = HistoryFilter.ALL,
  val showResetDialog: Boolean = false,
  val demoVideoTasks: List<DemoVideoTask> = defaultVideoTasks,
) {
  val balanceBdt: Double
    get() = FormatUtils.coinsToBdt(totalPoints)

  val goalCoins: Int
    get() = FormatUtils.MIN_WITHDRAW_COINS

  val goalBdt: Double
    get() = FormatUtils.MIN_WITHDRAW_BDT

  val goalProgress: Float
    get() = (totalPoints.toFloat() / goalCoins.toFloat()).coerceIn(0f, 1f)

  val remainingCoins: Int
    get() = (goalCoins - totalPoints).coerceAtLeast(0)

  val remainingBdt: Double
    get() = (goalBdt - balanceBdt).coerceAtLeast(0.0)

  val canRequestWithdraw: Boolean
    get() = totalPoints >= goalCoins

  val watchProgress: Float
    get() =
      if (!isWatchingVideo || watchTotalSeconds <= 0) 0f
      else ((watchTotalSeconds - watchSecondsRemaining).toFloat() / watchTotalSeconds.toFloat())
        .coerceIn(0f, 1f)

  val filteredRecords: List<ActivityRecord>
    get() =
      when (historyFilter) {
        HistoryFilter.ALL -> records
        HistoryFilter.EARN -> records.filter { it.type == ActivityType.EARN }
        HistoryFilter.WITHDRAW -> records.filter { it.type == ActivityType.WITHDRAW_DEMO }
      }
}

private val defaultVideoTasks =
  listOf(
    DemoVideoTask(
      id = 1,
      title = "সকালের ছোট ক্লিপ",
      category = "ডেমো ভিডিও",
      durationSeconds = 3,
      rewardPoints = DEMO_COINS_PER_VIDEO,
    ),
    DemoVideoTask(
      id = 2,
      title = "টেক টিপস রিল",
      category = "তথ্য ও টিপস",
      durationSeconds = 4,
      rewardPoints = DEMO_COINS_PER_VIDEO,
    ),
    DemoVideoTask(
      id = 3,
      title = "প্রকৃতি ও ভ্রমণ",
      category = "বিনোদন",
      durationSeconds = 3,
      rewardPoints = DEMO_COINS_PER_VIDEO,
    ),
    DemoVideoTask(
      id = 4,
      title = "দৈনিক বোনাস ক্লিপ",
      category = "বোনাস ডেমো",
      durationSeconds = 5,
      rewardPoints = DEMO_COINS_PER_VIDEO,
    ),
  )

private data class LocalInteractionState(
  val earnMessage: String = "ডেমো কয়েন সিস্টেম",
  val lastEarnedPulseId: Int = 0,
  val isWatchingVideo: Boolean = false,
  val isClaimingReward: Boolean = false,
  val isSyncingProfile: Boolean = true,
  val syncErrorMessage: String? = null,
  val activeVideoTitle: String? = null,
  val watchSecondsRemaining: Int = 0,
  val watchTotalSeconds: Int = 3,
  val selectedPaymentMethod: PaymentMethod = PaymentMethod.BKASH,
  val phoneNumberInput: String = "",
  val phoneError: String? = null,
  val isSubmittingWithdraw: Boolean = false,
  val withdrawResultMessage: String? = null,
  val withdrawDialogInfo: WithdrawDialogInfo? = null,
  val historyFilter: HistoryFilter = HistoryFilter.ALL,
  val showResetDialog: Boolean = false,
  val isSavingProfile: Boolean = false,
  val profileFeedbackMessage: String? = null,
  val profileErrorMessage: String? = null,
)

class ArnabEarnViewModel(
  private val userRepository: FirestoreUserRepository,
  private val withdrawalRepository: FirestoreWithdrawalRepository,
  private val displayName: String,
  private val email: String,
  private val photoUrl: String?,
) : ViewModel() {
  private val interactionState = MutableStateFlow(LocalInteractionState())
  private val rewardMutex = Mutex()
  private var watchJob: Job? = null
  private var nextSessionId: Long = 1L
  private var activeVideoSessionId: Long? = null
  private val rewardedSessionIds = mutableSetOf<Long>()

  init {
    viewModelScope.launch {
      val result =
        userRepository.ensureUserProfile(
          displayName = displayName,
          email = email,
          photoUrl = photoUrl,
        )
      interactionState.update {
        it.copy(
          isSyncingProfile = false,
          syncErrorMessage =
            if (result.isFailure) "ক্লাউড ওয়ালেট সিঙ্ক করতে সমস্যা হয়েছে। ইন্টারনেট সংযোগ পরীক্ষা করো।"
            else null,
        )
      }
    }
  }

  private val safeProfileFlow =
    userRepository.userProfile.catch { error ->
      val cause = error.cause
      if (error is CancellationException && cause is FirebaseFirestoreException) {
        interactionState.update { it.copy(syncErrorMessage = "ক্লাউড প্রোফাইল লোড করা যায়নি।") }
        emit(null)
      } else if (error is CancellationException) {
        throw error
      } else {
        interactionState.update { it.copy(syncErrorMessage = "ক্লাউড প্রোফাইল লোড করা যায়নি।") }
        emit(null)
      }
    }

  private val safeRecordsFlow =
    userRepository.allRecords.catch { error ->
      val cause = error.cause
      if (error is CancellationException && cause is FirebaseFirestoreException) {
        interactionState.update { it.copy(syncErrorMessage = "লেনদেন ইতিহাস লোড করা যায়নি।") }
        emit(emptyList())
      } else if (error is CancellationException) {
        throw error
      } else {
        interactionState.update { it.copy(syncErrorMessage = "লেনদেন ইতিহাস লোড করা যায়নি।") }
        emit(emptyList())
      }
    }

  private val safeWithdrawalsFlow =
    withdrawalRepository.observeUserWithdrawals().catch { error ->
      val cause = error.cause
      if (error is CancellationException && cause is FirebaseFirestoreException) {
        emit(emptyList())
      } else if (error is CancellationException) {
        throw error
      } else {
        emit(emptyList())
      }
    }

  val uiState: StateFlow<ArnabEarnUiState> =
    combine(
        safeProfileFlow,
        safeRecordsFlow,
        safeWithdrawalsFlow,
        interactionState,
      ) { profile, records, withdrawals, local ->
        val coins = profile?.demoCoins?.toInt() ?: 0
        val videos = profile?.videosCompleted?.toInt() ?: 0
        val withdrawCount = maxOf(profile?.withdrawRequestCount?.toInt() ?: 0, withdrawals.size)
        ArnabEarnUiState(
          accountName = profile?.displayName?.ifBlank { displayName } ?: displayName,
          accountEmail = profile?.email?.ifBlank { email } ?: email,
          accountBio = profile?.bio.orEmpty(),
          accountPhotoUrl = profile?.photoUrl?.ifBlank { photoUrl.orEmpty() } ?: photoUrl.orEmpty(),
          accountCreatedAtMillis = profile?.createdAt?.toDate()?.time ?: 0L,
          googleDisplayName = displayName,
          isSavingProfile = local.isSavingProfile,
          profileFeedbackMessage = local.profileFeedbackMessage,
          profileErrorMessage = local.profileErrorMessage,
          totalPoints = coins,
          videoCount = videos,
          withdrawRequestCount = withdrawCount,
          records = records,
          withdrawalRequests = withdrawals,
          earnMessage = local.earnMessage,
          lastEarnedPulseId = local.lastEarnedPulseId,
          isWatchingVideo = local.isWatchingVideo,
          isClaimingReward = local.isClaimingReward,
          isSyncingProfile = local.isSyncingProfile,
          syncErrorMessage = local.syncErrorMessage,
          activeVideoTitle = local.activeVideoTitle,
          watchSecondsRemaining = local.watchSecondsRemaining,
          watchTotalSeconds = local.watchTotalSeconds,
          selectedPaymentMethod = local.selectedPaymentMethod,
          phoneNumberInput = local.phoneNumberInput,
          phoneError = local.phoneError,
          isSubmittingWithdraw = local.isSubmittingWithdraw,
          withdrawResultMessage = local.withdrawResultMessage,
          withdrawDialogInfo = local.withdrawDialogInfo,
          historyFilter = local.historyFilter,
          showResetDialog = local.showResetDialog,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArnabEarnUiState(accountName = displayName, accountEmail = email),
      )

  fun claimVideoPoints(title: String = "ভিডিও দেখা সম্পন্ন") {
    if (interactionState.value.isClaimingReward) return

    val sessionToComplete = activeVideoSessionId ?: nextSessionId++
    val effectiveTitle = interactionState.value.activeVideoTitle ?: title
    watchJob?.cancel()
    interactionState.update { it.copy(isClaimingReward = true) }

    viewModelScope.launch {
      try {
        awardOnceForSession(
          sessionId = sessionToComplete,
          title = effectiveTitle,
        )
      } finally {
        interactionState.update { it.copy(isClaimingReward = false) }
      }
    }
  }

  fun startDemoVideo(task: DemoVideoTask) {
    watchJob?.cancel()
    val sessionId = nextSessionId++
    activeVideoSessionId = sessionId

    interactionState.update {
      it.copy(
        isWatchingVideo = true,
        activeVideoTitle = task.title,
        watchTotalSeconds = task.durationSeconds,
        watchSecondsRemaining = task.durationSeconds,
        earnMessage = "ডেমো ভিডিও চলছে...",
      )
    }

    watchJob =
      viewModelScope.launch {
        for (remaining in task.durationSeconds downTo 1) {
          interactionState.update { it.copy(watchSecondsRemaining = remaining) }
          delay(1000L)
        }
        awardOnceForSession(
          sessionId = sessionId,
          title = task.title,
        )
      }
  }

  private suspend fun awardOnceForSession(
    sessionId: Long,
    title: String,
  ) {
    rewardMutex.withLock {
      if (!rewardedSessionIds.add(sessionId)) return
      if (activeVideoSessionId == sessionId) {
        activeVideoSessionId = null
      }
      val result = userRepository.recordVideoEarned(title = title)
      interactionState.update { current ->
        if (result.isSuccess) {
          current.copy(
            isWatchingVideo = false,
            activeVideoTitle = null,
            watchSecondsRemaining = 0,
            earnMessage = "২ ডেমো কয়েন যোগ হয়েছে!",
            lastEarnedPulseId = current.lastEarnedPulseId + 1,
            syncErrorMessage = null,
          )
        } else {
          rewardedSessionIds.remove(sessionId)
          current.copy(
            isWatchingVideo = false,
            activeVideoTitle = null,
            watchSecondsRemaining = 0,
            earnMessage = "কয়েন সেভ করা যায়নি। আবার চেষ্টা করো।",
          )
        }
      }
    }
  }

  fun cancelDemoVideo() {
    watchJob?.cancel()
    activeVideoSessionId = null
    interactionState.update {
      it.copy(
        isWatchingVideo = false,
        activeVideoTitle = null,
        watchSecondsRemaining = 0,
        earnMessage = "ডেমো কয়েন সিস্টেম",
      )
    }
  }

  fun selectPaymentMethod(method: PaymentMethod) {
    interactionState.update {
      it.copy(selectedPaymentMethod = method, phoneError = null)
    }
  }

  fun onPhoneNumberChanged(value: String) {
    val filtered = value.filter { it.isDigit() }.take(11)
    interactionState.update {
      it.copy(phoneNumberInput = filtered, phoneError = null)
    }
  }

  fun fillSampleDemoNumber() {
    interactionState.update {
      it.copy(phoneNumberInput = "01700000000", phoneError = null)
    }
  }

  fun submitDemoWithdrawRequest() {
    if (interactionState.value.isSubmittingWithdraw) return
    val current = uiState.value
    val rawPhone = current.phoneNumberInput.trim()

    if (rawPhone.isEmpty()) {
      interactionState.update {
        it.copy(
          phoneError = "একটি ডেমো ১১ সংখ্যার নম্বর দাও (আসল নম্বর নয়, যেমন: 01700000000)",
          withdrawResultMessage = null,
        )
      }
      return
    }

    if (!FormatUtils.isValidBdPhone(rawPhone)) {
      interactionState.update {
        it.copy(
          phoneError = "সঠিক ১১ সংখ্যার ডেমো নম্বর দাও (01 দিয়ে শুরু)",
          withdrawResultMessage = null,
        )
      }
      return
    }

    if (!current.canRequestWithdraw) {
      interactionState.update {
        it.copy(
          phoneError = null,
          withdrawResultMessage =
            "সর্বনিম্ন ১০০০ demo Coins (৳১০০.০০) হলে DEMO ONLY উত্তোলনের আবেদন করা যাবে। আরও ${current.remainingCoins} Coins (৳${FormatUtils.formatBdt(current.remainingBdt)}) বাকি আছে।",
        )
      }
      return
    }

    val demoMessage = "DEMO ONLY: তোমার ডেমো আবেদনটি 'Pending' হিসেবে সংরক্ষিত হয়েছে। আসল টাকা পাঠানো হবে না।"
    interactionState.update {
      it.copy(isSubmittingWithdraw = true, phoneError = null, withdrawResultMessage = null)
    }

    viewModelScope.launch {
      try {
        val result =
          userRepository.recordDemoWithdrawRequest(
            method = current.selectedPaymentMethod.displayNameBn,
            demoNumber = rawPhone,
            userDisplayName = current.accountName,
            userEmail = current.accountEmail,
          )
        interactionState.update {
          if (result.getOrDefault(false)) {
            it.copy(
              isSubmittingWithdraw = false,
              phoneError = null,
              phoneNumberInput = "",
              withdrawResultMessage = demoMessage,
              withdrawDialogInfo =
                WithdrawDialogInfo(
                  method = current.selectedPaymentMethod,
                  phoneNumber = rawPhone,
                  balanceBdt = current.balanceBdt,
                ),
            )
          } else {
            it.copy(
              isSubmittingWithdraw = false,
              phoneError = null,
              withdrawResultMessage = "ডেমো উত্তোলনের আবেদন সংরক্ষণ করা যায়নি। আবার চেষ্টা করো।",
            )
          }
        }
      } finally {
        interactionState.update { it.copy(isSubmittingWithdraw = false) }
      }
    }
  }

  fun dismissWithdrawDialog() {
    interactionState.update { it.copy(withdrawDialogInfo = null) }
  }

  fun setHistoryFilter(filter: HistoryFilter) {
    interactionState.update { it.copy(historyFilter = filter) }
  }

  fun showResetConfirmation() {
    interactionState.update { it.copy(showResetDialog = true) }
  }

  fun dismissResetConfirmation() {
    interactionState.update { it.copy(showResetDialog = false) }
  }

  fun confirmResetDemoData() {
    watchJob?.cancel()
    activeVideoSessionId = null
    viewModelScope.launch {
      rewardMutex.withLock {
        val result = userRepository.resetDemoData()
        if (result.isSuccess) {
          rewardedSessionIds.clear()
          interactionState.update {
            LocalInteractionState(
              earnMessage = "ডেমো কয়েন সিস্টেম",
              isSyncingProfile = false,
            )
          }
        } else {
          interactionState.update {
            it.copy(
              showResetDialog = false,
              syncErrorMessage = "ডেমো ডেটা রিসেট করা যায়নি।",
            )
          }
        }
      }
    }
  }

  fun updateProfile(newName: String, newBio: String) {
    val trimmedName = newName.trim()
    val trimmedBio = newBio.trim()
    if (trimmedName.isEmpty()) {
      interactionState.update {
        it.copy(
          profileErrorMessage = "প্রোফাইল নাম খালি রাখা যাবে না।",
          profileFeedbackMessage = null,
        )
      }
      return
    }
    if (trimmedName.length > 120) {
      interactionState.update {
        it.copy(
          profileErrorMessage = "নাম সর্বোচ্চ ১২০ অক্ষরের হতে পারে।",
          profileFeedbackMessage = null,
        )
      }
      return
    }
    if (trimmedBio.length > 160) {
      interactionState.update {
        it.copy(
          profileErrorMessage = "পরিচিতি সর্বোচ্চ ১৬০ অক্ষরের হতে পারে।",
          profileFeedbackMessage = null,
        )
      }
      return
    }
    if (interactionState.value.isSavingProfile) return

    interactionState.update {
      it.copy(
        isSavingProfile = true,
        profileErrorMessage = null,
        profileFeedbackMessage = null,
      )
    }

    viewModelScope.launch {
      val result = userRepository.updateProfile(displayName = trimmedName, bio = trimmedBio)
      interactionState.update {
        if (result.isSuccess) {
          it.copy(
            isSavingProfile = false,
            profileFeedbackMessage = "প্রোফাইল তথ্য সফলভাবে আপডেট হয়েছে।",
            profileErrorMessage = null,
          )
        } else {
          it.copy(
            isSavingProfile = false,
            profileErrorMessage = "প্রোফাইল আপডেট করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করো।",
            profileFeedbackMessage = null,
          )
        }
      }
    }
  }

  fun clearProfileFeedback() {
    interactionState.update {
      it.copy(profileFeedbackMessage = null, profileErrorMessage = null)
    }
  }

  override fun onCleared() {
    watchJob?.cancel()
    super.onCleared()
  }
}
