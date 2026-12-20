package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAnalyticsSnapshot
import com.example.data.AdminUserSummary
import com.example.data.FirestoreAdminRepository
import com.example.data.FirestoreVideoRepository
import com.example.data.FirestoreWithdrawalRepository
import com.example.data.ManagedVideo
import com.example.data.PeriodActivityStat
import com.example.data.WithdrawalStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DashboardPeriod {
  DAILY,
  MONTHLY,
}

data class VideoPerformanceStat(
  val videoId: String,
  val title: String,
  val category: String,
  val sourceType: String,
  val isSponsored: Boolean,
  val isPublished: Boolean,
  val uniqueWatches: Int,
  val demoCoinsDistributed: Long,
)

data class AdminDashboardUiState(
  val isAdmin: Boolean = false,
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val totalUsers: Int = 0,
  val totalVideosWatched: Long = 0L,
  val totalDemoCoinsDistributed: Long = 0L,
  val pendingWithdrawals: Int = 0,
  val selectedPeriod: DashboardPeriod = DashboardPeriod.DAILY,
  val dailyStats: List<PeriodActivityStat> = emptyList(),
  val monthlyStats: List<PeriodActivityStat> = emptyList(),
  val users: List<AdminUserSummary> = emptyList(),
  val userSearchQuery: String = "",
  val videoPerformance: List<VideoPerformanceStat> = emptyList(),
  val lastUpdatedMillis: Long? = null,
) {
  val activePeriodStats: List<PeriodActivityStat>
    get() = if (selectedPeriod == DashboardPeriod.DAILY) dailyStats else monthlyStats

  val periodVideosTotal: Int
    get() = activePeriodStats.sumOf { it.videosEarned }

  val periodCoinsTotal: Long
    get() = activePeriodStats.sumOf { it.demoCoinsDistributed }

  val periodWithdrawTotal: Int
    get() = activePeriodStats.sumOf { it.withdrawRequests }

  val filteredUsers: List<AdminUserSummary>
    get() {
      val query = userSearchQuery.trim().lowercase()
      if (query.isEmpty()) return users
      return users.filter { user ->
        user.displayName.lowercase().contains(query) ||
          user.email.lowercase().contains(query)
      }
    }
}

private data class LocalDashboardState(
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val selectedPeriod: DashboardPeriod = DashboardPeriod.DAILY,
  val userSearchQuery: String = "",
  val snapshot: AdminAnalyticsSnapshot = AdminAnalyticsSnapshot(),
)

class AdminDashboardViewModel(
  private val adminRepository: FirestoreAdminRepository,
  videoRepository: FirestoreVideoRepository,
  withdrawalRepository: FirestoreWithdrawalRepository,
  private val isAdmin: Boolean,
) : ViewModel() {
  private val localState = MutableStateFlow(LocalDashboardState(isLoading = isAdmin))

  private val videosFlow =
    (if (isAdmin) videoRepository.observeAllVideosForAdmin() else flowOf(emptyList<ManagedVideo>()))
      .catch { error ->
        val cause = error.cause
        if (error is CancellationException && cause is FirebaseFirestoreException) {
          emit(emptyList())
        } else if (error is CancellationException) {
          throw error
        } else {
          emit(emptyList())
        }
      }

  private val pendingWithdrawalsFlow =
    (if (isAdmin) withdrawalRepository.observeAllWithdrawalsForAdmin() else flowOf(emptyList()))
      .catch { error ->
        val cause = error.cause
        if (error is CancellationException && cause is FirebaseFirestoreException) {
          emit(emptyList())
        } else if (error is CancellationException) {
          throw error
        } else {
          emit(emptyList())
        }
      }

  init {
    if (isAdmin) {
      refresh()
    }
  }

  val uiState: StateFlow<AdminDashboardUiState> =
    combine(
        localState,
        videosFlow,
        pendingWithdrawalsFlow,
      ) { local, videos, withdrawals ->
        val pendingCount = withdrawals.count { it.status == WithdrawalStatus.PENDING }
        val perfList =
          videos
            .map { video ->
              val claimPair = local.snapshot.videoClaimsById[video.id] ?: (0 to 0L)
              VideoPerformanceStat(
                videoId = video.id,
                title = video.title,
                category = video.category,
                sourceType = video.sourceType,
                isSponsored = video.isSponsored,
                isPublished = video.isPublished,
                uniqueWatches = claimPair.first,
                demoCoinsDistributed = if (video.isSponsored) 0L else claimPair.second,
              )
            }
            .sortedWith(
              compareByDescending<VideoPerformanceStat> { it.uniqueWatches }
                .thenByDescending { it.isPublished }
                .thenBy { it.title }
            )

        AdminDashboardUiState(
          isAdmin = isAdmin,
          isLoading = local.isLoading,
          errorMessage = local.errorMessage,
          totalUsers = local.snapshot.users.size,
          totalVideosWatched = local.snapshot.totalVideosWatched,
          totalDemoCoinsDistributed = local.snapshot.totalDemoCoinsDistributed,
          pendingWithdrawals = pendingCount,
          selectedPeriod = local.selectedPeriod,
          dailyStats = local.snapshot.dailyStats,
          monthlyStats = local.snapshot.monthlyStats,
          users = local.snapshot.users,
          userSearchQuery = local.userSearchQuery,
          videoPerformance = perfList,
          lastUpdatedMillis = local.snapshot.fetchedAtMillis,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdminDashboardUiState(isAdmin = isAdmin, isLoading = isAdmin),
      )

  fun refresh() {
    if (!isAdmin) return
    localState.update { it.copy(isLoading = true, errorMessage = null) }
    viewModelScope.launch {
      val result = adminRepository.loadAdminAnalytics()
      localState.update { current ->
        result.fold(
          onSuccess = { snap ->
            current.copy(isLoading = false, errorMessage = null, snapshot = snap)
          },
          onFailure = {
            current.copy(
              isLoading = false,
              errorMessage = "ড্যাশবোর্ড তথ্য লোড করা যায়নি। আবার চেষ্টা করো।",
            )
          },
        )
      }
    }
  }

  fun selectPeriod(period: DashboardPeriod) {
    localState.update { it.copy(selectedPeriod = period) }
  }

  fun onUserSearchQueryChanged(query: String) {
    localState.update { it.copy(userSearchQuery = query) }
  }
}
