package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreUserRepository
import com.example.data.FirestoreVideoRepository
import com.example.data.ManagedVideo
import com.example.data.VideoCategories
import com.example.data.VideoSourceType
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

enum class AdminVideoFilter {
  ALL,
  PUBLISHED,
  DRAFT,
  SPONSORED,
}

data class VideoEditorState(
  val editingId: String? = null,
  val originalCreatedBy: String = "",
  val originalCreatedAtMillis: Long? = null,
  val title: String = "",
  val description: String = "",
  val videoUrl: String = "",
  val thumbnailUrl: String = "",
  val sourceType: String = VideoSourceType.PEXELS,
  val category: String = VideoCategories.DEFAULT,
  val creatorName: String = "",
  val isSponsored: Boolean = false,
  val isPublished: Boolean = true,
  val rightsConfirmed: Boolean = false,
  val titleError: String? = null,
  val videoUrlError: String? = null,
  val thumbnailUrlError: String? = null,
  val rightsError: String? = null,
  val isSaving: Boolean = false,
) {
  val isEditMode: Boolean
    get() = editingId != null
}

data class VideoManagementUiState(
  val isAdmin: Boolean = false,
  val allVideos: List<ManagedVideo> = emptyList(),
  val publishedRegularVideos: List<ManagedVideo> = emptyList(),
  val publishedSponsoredVideos: List<ManagedVideo> = emptyList(),
  val claimedVideoIds: Set<String> = emptySet(),
  val homeSearchQuery: String = "",
  val selectedHomeCategory: String = VideoCategories.ALL,
  val adminSearchQuery: String = "",
  val adminFilter: AdminVideoFilter = AdminVideoFilter.ALL,
  val editorState: VideoEditorState? = null,
  val pendingDeleteVideo: ManagedVideo? = null,
  val previewVideo: ManagedVideo? = null,
  val statusMessage: String? = null,
  val rewardFeedbackMessage: String? = null,
  val isClaimingLibraryReward: Boolean = false,
) {
  val totalCount: Int
    get() = allVideos.size

  val publishedCount: Int
    get() = allVideos.count { it.isPublished }

  val draftCount: Int
    get() = allVideos.count { !it.isPublished }

  val sponsoredCount: Int
    get() = allVideos.count { it.isSponsored }

  val filteredHomeVideos: List<ManagedVideo>
    get() {
      val query = homeSearchQuery.trim().lowercase()
      return publishedRegularVideos.filter { video ->
        val matchesCategory =
          selectedHomeCategory == VideoCategories.ALL || video.category == selectedHomeCategory
        val matchesQuery =
          query.isEmpty() ||
            video.title.lowercase().contains(query) ||
            video.description.lowercase().contains(query) ||
            video.creatorName.lowercase().contains(query) ||
            video.category.lowercase().contains(query)
        matchesCategory && matchesQuery
      }
    }

  val filteredAdminVideos: List<ManagedVideo>
    get() {
      val query = adminSearchQuery.trim().lowercase()
      return allVideos.filter { video ->
        val matchesFilter =
          when (adminFilter) {
            AdminVideoFilter.ALL -> true
            AdminVideoFilter.PUBLISHED -> video.isPublished
            AdminVideoFilter.DRAFT -> !video.isPublished
            AdminVideoFilter.SPONSORED -> video.isSponsored
          }
        val matchesQuery =
          query.isEmpty() ||
            video.title.lowercase().contains(query) ||
            video.description.lowercase().contains(query) ||
            video.creatorName.lowercase().contains(query) ||
            video.category.lowercase().contains(query)
        matchesFilter && matchesQuery
      }
    }
}

private data class LocalVideoUiState(
  val homeSearchQuery: String = "",
  val selectedHomeCategory: String = VideoCategories.ALL,
  val adminSearchQuery: String = "",
  val adminFilter: AdminVideoFilter = AdminVideoFilter.ALL,
  val editorState: VideoEditorState? = null,
  val pendingDeleteVideo: ManagedVideo? = null,
  val previewVideo: ManagedVideo? = null,
  val statusMessage: String? = null,
  val rewardFeedbackMessage: String? = null,
  val isClaimingLibraryReward: Boolean = false,
)

class VideoManagementViewModel(
  private val videoRepository: FirestoreVideoRepository,
  private val userRepository: FirestoreUserRepository,
  private val isAdmin: Boolean,
) : ViewModel() {
  private val localState = MutableStateFlow(LocalVideoUiState())

  private val videosSourceFlow =
    (if (isAdmin) videoRepository.observeAllVideosForAdmin()
      else videoRepository.observePublishedVideos())
      .catch { error ->
        val cause = error.cause
        if (error is CancellationException && cause is FirebaseFirestoreException) {
          localState.update { it.copy(statusMessage = "ভিডিও তালিকা লোড করা যায়নি।") }
          emit(emptyList())
        } else if (error is CancellationException) {
          throw error
        } else {
          localState.update { it.copy(statusMessage = "ভিডিও তালিকা লোড করা যায়নি।") }
          emit(emptyList())
        }
      }

  private val claimedIdsFlow =
    userRepository.claimedVideoIds.catch { error ->
      val cause = error.cause
      if (error is CancellationException && cause is FirebaseFirestoreException) {
        emit(emptySet())
      } else if (error is CancellationException) {
        throw error
      } else {
        emit(emptySet())
      }
    }

  val uiState: StateFlow<VideoManagementUiState> =
    combine(
        videosSourceFlow,
        claimedIdsFlow,
        localState,
      ) { videos, claimedIds, local ->
        val publishedRegular = videos.filter { it.isPublished && !it.isSponsored }
        val publishedSponsored = videos.filter { it.isPublished && it.isSponsored }
        VideoManagementUiState(
          isAdmin = isAdmin,
          allVideos = videos,
          publishedRegularVideos = publishedRegular,
          publishedSponsoredVideos = publishedSponsored,
          claimedVideoIds = claimedIds,
          homeSearchQuery = local.homeSearchQuery,
          selectedHomeCategory = local.selectedHomeCategory,
          adminSearchQuery = local.adminSearchQuery,
          adminFilter = local.adminFilter,
          editorState = local.editorState,
          pendingDeleteVideo = local.pendingDeleteVideo,
          previewVideo = local.previewVideo,
          statusMessage = local.statusMessage,
          rewardFeedbackMessage = local.rewardFeedbackMessage,
          isClaimingLibraryReward = local.isClaimingLibraryReward,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VideoManagementUiState(isAdmin = isAdmin),
      )

  fun onHomeSearchQueryChanged(query: String) {
    localState.update { it.copy(homeSearchQuery = query) }
  }

  fun selectHomeCategory(category: String) {
    localState.update { it.copy(selectedHomeCategory = category) }
  }

  fun onAdminSearchQueryChanged(query: String) {
    localState.update { it.copy(adminSearchQuery = query) }
  }

  fun setAdminFilter(filter: AdminVideoFilter) {
    localState.update { it.copy(adminFilter = filter) }
  }

  fun openAddEditor(defaultSponsored: Boolean = false) {
    if (!isAdmin) return
    localState.update {
      it.copy(
        editorState = VideoEditorState(isSponsored = defaultSponsored),
        statusMessage = null,
      )
    }
  }

  fun openEditEditor(video: ManagedVideo) {
    if (!isAdmin) return
    localState.update {
      it.copy(
        editorState =
          VideoEditorState(
            editingId = video.id,
            originalCreatedBy = video.createdBy,
            originalCreatedAtMillis = video.createdAtMillis,
            title = video.title,
            description = video.description,
            videoUrl = video.videoUrl,
            thumbnailUrl = video.thumbnailUrl,
            sourceType = video.sourceType,
            category = video.category,
            creatorName = video.creatorName,
            isSponsored = video.isSponsored,
            isPublished = video.isPublished,
            rightsConfirmed = video.rightsConfirmed,
          ),
        statusMessage = null,
      )
    }
  }

  fun dismissEditor() {
    localState.update { it.copy(editorState = null) }
  }

  fun updateEditor(transform: (VideoEditorState) -> VideoEditorState) {
    localState.update { current ->
      val editor = current.editorState ?: return@update current
      current.copy(editorState = transform(editor))
    }
  }

  fun saveEditorVideo() {
    if (!isAdmin) return
    val editor = localState.value.editorState ?: return
    if (editor.isSaving) return

    val title = editor.title.trim()
    val description = editor.description.trim()
    val creatorName = editor.creatorName.trim()
    val titleError = if (title.length < 3) "কমপক্ষে ৩ অক্ষরের একটি শিরোনাম দাও।" else null

    val videoUrlValidation =
      VideoUrlValidator.validateExternalUrl(
        rawUrl = editor.videoUrl,
        sourceType = editor.sourceType,
        allowBlank = false,
      )
    val videoUrlError = (videoUrlValidation as? UrlValidationResult.Invalid)?.errorBn

    val thumbValidation =
      VideoUrlValidator.validateExternalUrl(
        rawUrl = editor.thumbnailUrl,
        sourceType = null,
        allowBlank = true,
      )
    val thumbnailUrlError = (thumbValidation as? UrlValidationResult.Invalid)?.errorBn

    val rightsError =
      if (!editor.rightsConfirmed) {
        "ভিডিও লিঙ্কটি শেয়ার করার অনুমতি নিশ্চিত করো।"
      } else {
        null
      }

    if (
      titleError != null ||
        videoUrlError != null ||
        thumbnailUrlError != null ||
        rightsError != null
    ) {
      localState.update {
        it.copy(
          editorState =
            editor.copy(
              titleError = titleError,
              videoUrlError = videoUrlError,
              thumbnailUrlError = thumbnailUrlError,
              rightsError = rightsError,
            )
        )
      }
      return
    }

    val safeVideoUrl = (videoUrlValidation as UrlValidationResult.Valid).normalizedUrl
    val safeThumbnailUrl = (thumbValidation as UrlValidationResult.Valid).normalizedUrl

    localState.update { it.copy(editorState = editor.copy(isSaving = true)) }

    viewModelScope.launch {
      if (editor.editingId != null) {
        val result =
          videoRepository.updateVideo(
            ManagedVideo(
              id = editor.editingId,
              title = title,
              description = description,
              videoUrl = safeVideoUrl,
              thumbnailUrl = safeThumbnailUrl,
              sourceType = editor.sourceType,
              category = editor.category,
              creatorName = creatorName,
              isSponsored = editor.isSponsored,
              isPublished = editor.isPublished,
              rightsConfirmed = true,
              createdBy = editor.originalCreatedBy,
            )
          )
        localState.update {
          if (result.isSuccess) {
            it.copy(editorState = null, statusMessage = "ভিডিও সফলভাবে আপডেট হয়েছে।")
          } else {
            it.copy(
              editorState = editor.copy(isSaving = false),
              statusMessage = "ভিডিও আপডেট করা যায়নি। অনুমতি ও সংযোগ পরীক্ষা করো।",
            )
          }
        }
      } else {
        val result =
          videoRepository.createVideo(
            ManagedVideo(
              title = title,
              description = description,
              videoUrl = safeVideoUrl,
              thumbnailUrl = safeThumbnailUrl,
              sourceType = editor.sourceType,
              category = editor.category,
              creatorName = creatorName,
              isSponsored = editor.isSponsored,
              isPublished = editor.isPublished,
              rightsConfirmed = true,
            )
          )
        localState.update {
          if (result.isSuccess) {
            it.copy(
              editorState = null,
              statusMessage =
                if (editor.isPublished) "নতুন ভিডিও যোগ ও প্রকাশ করা হয়েছে।"
                else "নতুন ভিডিও ড্রাফট হিসেবে সংরক্ষিত হয়েছে।",
            )
          } else {
            it.copy(
              editorState = editor.copy(isSaving = false),
              statusMessage = "ভিডিও সংরক্ষণ করা যায়নি। অনুমতি ও সংযোগ পরীক্ষা করো।",
            )
          }
        }
      }
    }
  }

  fun togglePublished(video: ManagedVideo) {
    if (!isAdmin) return
    viewModelScope.launch {
      val nextPublished = !video.isPublished
      val result = videoRepository.setPublished(videoId = video.id, published = nextPublished)
      localState.update {
        if (result.isSuccess) {
          it.copy(
            statusMessage =
              if (nextPublished) "\"${video.title}\" প্রকাশিত হয়েছে।"
              else "\"${video.title}\" ড্রাফটে সরানো হয়েছে।"
          )
        } else {
          it.copy(statusMessage = "ভিডিওর অবস্থা পরিবর্তন করা যায়নি।")
        }
      }
    }
  }

  fun claimLibraryVideoDemoReward(video: ManagedVideo) {
    if (video.isSponsored || !video.isPublished || localState.value.isClaimingLibraryReward) return

    localState.update {
      it.copy(isClaimingLibraryReward = true, rewardFeedbackMessage = null)
    }

    viewModelScope.launch {
      try {
        val result = userRepository.claimLibraryVideoRewardOnce(video = video)
        val message =
          when {
            result.isFailure -> "কয়েন সংগ্রহ করা যায়নি। আবার চেষ্টা করো।"
            result.getOrDefault(false) -> "এই ভিডিওর জন্য +2 ডেমো Coins যোগ হয়েছে!"
            else -> "এই ভিডিওর ডেমো কয়েন ইতিমধ্যে সংগ্রহ করা হয়েছে।"
          }
        localState.update { it.copy(rewardFeedbackMessage = message) }
      } finally {
        localState.update { it.copy(isClaimingLibraryReward = false) }
      }
    }
  }

  fun requestDeleteVideo(video: ManagedVideo) {
    if (!isAdmin) return
    localState.update { it.copy(pendingDeleteVideo = video) }
  }

  fun dismissDeleteDialog() {
    localState.update { it.copy(pendingDeleteVideo = null) }
  }

  fun confirmDeleteVideo() {
    if (!isAdmin) return
    val target = localState.value.pendingDeleteVideo ?: return
    viewModelScope.launch {
      val result = videoRepository.deleteVideo(target.id)
      localState.update {
        if (result.isSuccess) {
          it.copy(
            pendingDeleteVideo = null,
            statusMessage = "\"${target.title}\" মুছে ফেলা হয়েছে।",
          )
        } else {
          it.copy(
            pendingDeleteVideo = null,
            statusMessage = "ভিডিও মুছে ফেলা যায়নি। আবার চেষ্টা করো।",
          )
        }
      }
    }
  }

  fun openPreview(video: ManagedVideo) {
    localState.update {
      it.copy(previewVideo = video, rewardFeedbackMessage = null)
    }
  }

  fun dismissPreview() {
    localState.update {
      it.copy(previewVideo = null, rewardFeedbackMessage = null)
    }
  }

  fun showLaunchError() {
    localState.update {
      it.copy(statusMessage = "বৈধ ভিডিও লিঙ্কটি খোলার জন্য কোনো অ্যাপ পাওয়া যায়নি।")
    }
  }

  fun clearStatusMessage() {
    localState.update { it.copy(statusMessage = null) }
  }
}
