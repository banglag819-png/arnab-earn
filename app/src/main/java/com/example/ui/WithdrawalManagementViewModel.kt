package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreWithdrawalRepository
import com.example.data.WithdrawalRequest
import com.example.data.WithdrawalStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AdminWithdrawalFilter {
  ALL,
  PENDING,
  APPROVED,
  REJECTED,
}

data class WithdrawalReviewDialogState(
  val request: WithdrawalRequest,
  val targetStatus: String,
  val adminNote: String = request.adminNote,
  val isSaving: Boolean = false,
)

data class WithdrawalAdminUiState(
  val isAdmin: Boolean = false,
  val allRequests: List<WithdrawalRequest> = emptyList(),
  val filter: AdminWithdrawalFilter = AdminWithdrawalFilter.ALL,
  val reviewDialog: WithdrawalReviewDialogState? = null,
  val statusMessage: String? = null,
) {
  val totalCount: Int
    get() = allRequests.size

  val pendingCount: Int
    get() = allRequests.count { it.status == WithdrawalStatus.PENDING }

  val approvedCount: Int
    get() = allRequests.count { it.status == WithdrawalStatus.APPROVED }

  val rejectedCount: Int
    get() = allRequests.count { it.status == WithdrawalStatus.REJECTED }

  val filteredRequests: List<WithdrawalRequest>
    get() =
      when (filter) {
        AdminWithdrawalFilter.ALL -> allRequests
        AdminWithdrawalFilter.PENDING -> allRequests.filter { it.status == WithdrawalStatus.PENDING }
        AdminWithdrawalFilter.APPROVED -> allRequests.filter { it.status == WithdrawalStatus.APPROVED }
        AdminWithdrawalFilter.REJECTED -> allRequests.filter { it.status == WithdrawalStatus.REJECTED }
      }
}

private data class LocalWithdrawalAdminState(
  val filter: AdminWithdrawalFilter = AdminWithdrawalFilter.ALL,
  val reviewDialog: WithdrawalReviewDialogState? = null,
  val statusMessage: String? = null,
)

class WithdrawalManagementViewModel(
  private val withdrawalRepository: FirestoreWithdrawalRepository,
  private val isAdmin: Boolean,
) : ViewModel() {
  private val localState = MutableStateFlow(LocalWithdrawalAdminState())

  private val adminRequestsFlow =
    (if (isAdmin) withdrawalRepository.observeAllWithdrawalsForAdmin()
      else withdrawalRepository.observeUserWithdrawals())
      .catch { error ->
        val cause = error.cause
        if (error is CancellationException && cause is FirebaseFirestoreException) {
          localState.update { it.copy(statusMessage = "উত্তোলনের আবেদন তালিকা লোড করা যায়নি।") }
          emit(emptyList())
        } else if (error is CancellationException) {
          throw error
        } else {
          localState.update { it.copy(statusMessage = "উত্তোলনের আবেদন তালিকা লোড করা যায়নি।") }
          emit(emptyList())
        }
      }

  val uiState: StateFlow<WithdrawalAdminUiState> =
    combine(adminRequestsFlow, localState) { list, local ->
        WithdrawalAdminUiState(
          isAdmin = isAdmin,
          allRequests = list,
          filter = local.filter,
          reviewDialog = local.reviewDialog,
          statusMessage = local.statusMessage,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WithdrawalAdminUiState(isAdmin = isAdmin),
      )

  fun setFilter(filter: AdminWithdrawalFilter) {
    localState.update { it.copy(filter = filter) }
  }

  fun openReviewDialog(request: WithdrawalRequest, targetStatus: String) {
    if (!isAdmin) return
    localState.update {
      it.copy(
        reviewDialog =
          WithdrawalReviewDialogState(
            request = request,
            targetStatus = targetStatus,
            adminNote = request.adminNote,
          ),
        statusMessage = null,
      )
    }
  }

  fun updateReviewNote(note: String) {
    localState.update { current ->
      val dialog = current.reviewDialog ?: return@update current
      current.copy(reviewDialog = dialog.copy(adminNote = note.take(300)))
    }
  }

  fun dismissReviewDialog() {
    localState.update { it.copy(reviewDialog = null) }
  }

  fun confirmReview() {
    if (!isAdmin) return
    val dialog = localState.value.reviewDialog ?: return
    if (dialog.isSaving) return

    localState.update { it.copy(reviewDialog = dialog.copy(isSaving = true)) }

    viewModelScope.launch {
      val result =
        withdrawalRepository.reviewWithdrawal(
          requestId = dialog.request.id,
          newStatus = dialog.targetStatus,
          adminNote = dialog.adminNote,
        )
      localState.update {
        if (result.isSuccess) {
          it.copy(
            reviewDialog = null,
            statusMessage =
              "ডেমো আবেদনটি \"${WithdrawalStatus.labelBn(dialog.targetStatus)}\" হিসেবে আপডেট হয়েছে।",
          )
        } else {
          it.copy(
            reviewDialog = dialog.copy(isSaving = false),
            statusMessage = "আবেদনের অবস্থা আপডেট করা যায়নি। আবার চেষ্টা করো।",
          )
        }
      }
    }
  }

  fun clearStatusMessage() {
    localState.update { it.copy(statusMessage = null) }
  }
}
