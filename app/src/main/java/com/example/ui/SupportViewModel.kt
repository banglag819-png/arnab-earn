package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreSupportRepository
import com.example.data.SupportCategory
import com.example.data.SupportTicket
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

data class SupportUiState(
  val tickets: List<SupportTicket> = emptyList(),
  val selectedCategory: String = SupportCategory.GENERAL,
  val subjectInput: String = "",
  val messageInput: String = "",
  val subjectError: String? = null,
  val messageError: String? = null,
  val isSubmitting: Boolean = false,
  val submitSuccessMessage: String? = null,
  val submitErrorMessage: String? = null,
  val loadErrorMessage: String? = null,
  val expandedFaqIds: Set<Int> = setOf(0),
)

private data class SupportLocalState(
  val selectedCategory: String = SupportCategory.GENERAL,
  val subjectInput: String = "",
  val messageInput: String = "",
  val subjectError: String? = null,
  val messageError: String? = null,
  val isSubmitting: Boolean = false,
  val submitSuccessMessage: String? = null,
  val submitErrorMessage: String? = null,
  val loadErrorMessage: String? = null,
  val expandedFaqIds: Set<Int> = setOf(0),
)

class SupportViewModel(
  private val supportRepository: FirestoreSupportRepository,
) : ViewModel() {
  private val localState = MutableStateFlow(SupportLocalState())

  private val safeTicketsFlow =
    supportRepository.observeUserTickets().catch { error ->
      val cause = error.cause
      if (error is CancellationException && cause is FirebaseFirestoreException) {
        localState.update { it.copy(loadErrorMessage = "সাপোর্ট টিকিট লোড করা যায়নি।") }
        emit(emptyList())
      } else if (error is CancellationException) {
        throw error
      } else {
        localState.update { it.copy(loadErrorMessage = "সাপোর্ট টিকিট লোড করা যায়নি।") }
        emit(emptyList())
      }
    }

  val uiState: StateFlow<SupportUiState> =
    combine(safeTicketsFlow, localState) { tickets, local ->
      SupportUiState(
        tickets = tickets,
        selectedCategory = local.selectedCategory,
        subjectInput = local.subjectInput,
        messageInput = local.messageInput,
        subjectError = local.subjectError,
        messageError = local.messageError,
        isSubmitting = local.isSubmitting,
        submitSuccessMessage = local.submitSuccessMessage,
        submitErrorMessage = local.submitErrorMessage,
        loadErrorMessage = local.loadErrorMessage,
        expandedFaqIds = local.expandedFaqIds,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SupportUiState(),
    )

  fun toggleFaq(faqId: Int) {
    localState.update { state ->
      val updated =
        if (faqId in state.expandedFaqIds) state.expandedFaqIds - faqId
        else state.expandedFaqIds + faqId
      state.copy(expandedFaqIds = updated)
    }
  }

  fun selectCategory(category: String) {
    localState.update { it.copy(selectedCategory = category) }
  }

  fun onSubjectChanged(value: String) {
    localState.update {
      it.copy(
        subjectInput = value.take(120),
        subjectError = null,
        submitSuccessMessage = null,
        submitErrorMessage = null,
      )
    }
  }

  fun onMessageChanged(value: String) {
    localState.update {
      it.copy(
        messageInput = value.take(1500),
        messageError = null,
        submitSuccessMessage = null,
        submitErrorMessage = null,
      )
    }
  }

  fun submitTicket(userDisplayName: String, userEmail: String) {
    val current = localState.value
    if (current.isSubmitting) return

    val subject = current.subjectInput.trim()
    val message = current.messageInput.trim()

    val subjectErr = if (subject.length < 3) "কমপক্ষে ৩ অক্ষরের বিষয় লিখুন।" else null
    val messageErr = if (message.length < 10) "কমপক্ষে ১০ অক্ষরের বিস্তারিত লিখুন।" else null

    if (subjectErr != null || messageErr != null) {
      localState.update {
        it.copy(
          subjectError = subjectErr,
          messageError = messageErr,
          submitSuccessMessage = null,
          submitErrorMessage = null,
        )
      }
      return
    }

    localState.update {
      it.copy(
        isSubmitting = true,
        subjectError = null,
        messageError = null,
        submitSuccessMessage = null,
        submitErrorMessage = null,
      )
    }

    viewModelScope.launch {
      val result =
        supportRepository.submitTicket(
          userDisplayName = userDisplayName,
          userEmail = userEmail,
          category = current.selectedCategory,
          subject = subject,
          message = message,
        )
      localState.update {
        if (result.isSuccess) {
          it.copy(
            isSubmitting = false,
            subjectInput = "",
            messageInput = "",
            submitSuccessMessage = "তোমার সাপোর্ট বার্তাটি সফলভাবে সংরক্ষিত হয়েছে।",
            submitErrorMessage = null,
          )
        } else {
          it.copy(
            isSubmitting = false,
            submitErrorMessage = "বার্তা পাঠানো যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করো।",
            submitSuccessMessage = null,
          )
        }
      }
    }
  }

  fun clearFeedback() {
    localState.update {
      it.copy(submitSuccessMessage = null, submitErrorMessage = null)
    }
  }
}
