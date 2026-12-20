package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ManagedVideo
import com.example.data.VideoCategories
import com.example.data.VideoSourceType
import com.example.ui.AdminVideoFilter
import com.example.ui.UrlValidationResult
import com.example.ui.VideoEditorState
import com.example.ui.VideoManagementUiState
import com.example.ui.VideoUrlValidator
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.SourceBadgePill
import com.example.ui.components.SponsoredBadgePill
import com.example.ui.components.VideoThumbnailBox
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.WarningAmber

@Composable
fun AdminVideosScreen(
  uiState: VideoManagementUiState,
  onSearchQueryChanged: (String) -> Unit,
  onSelectFilter: (AdminVideoFilter) -> Unit,
  onAddVideoClick: (Boolean) -> Unit,
  onEditVideo: (ManagedVideo) -> Unit,
  onTogglePublished: (ManagedVideo) -> Unit,
  onDeleteVideo: (ManagedVideo) -> Unit,
  onPreviewVideo: (ManagedVideo) -> Unit,
  onDismissStatus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!uiState.isAdmin) {
    Box(
      modifier = modifier.fillMaxSize().padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Card(
        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(44.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = stringResource(R.string.admin_restricted_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.admin_restricted_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
    return
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Status Feedback Banner
      item {
        AnimatedVisibility(visible = uiState.statusMessage != null) {
          Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = uiState.statusMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = onDismissStatus,
                modifier = Modifier.testTag("dismiss_admin_status_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.btn_cancel),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // Admin Stats Grid
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AdminStatPill(
            label = stringResource(R.string.admin_stat_total),
            value = "${uiState.totalCount}",
            modifier = Modifier.weight(1f),
          )
          AdminStatPill(
            label = stringResource(R.string.admin_stat_published),
            value = "${uiState.publishedCount}",
            modifier = Modifier.weight(1f),
          )
          AdminStatPill(
            label = stringResource(R.string.admin_stat_draft),
            value = "${uiState.draftCount}",
            modifier = Modifier.weight(1f),
          )
          AdminStatPill(
            label = stringResource(R.string.admin_stat_sponsored),
            value = "${uiState.sponsoredCount}",
            highlightAmber = true,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Primary Add Actions
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onAddVideoClick(false) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("admin_add_video_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.admin_add_video),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }

          OutlinedButton(
            onClick = { onAddVideoClick(true) },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningAmber),
            modifier = Modifier.weight(1f).height(50.dp).testTag("admin_add_sponsored_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Campaign,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.admin_add_sponsored),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }

      // Search Input
      item {
        OutlinedTextField(
          value = uiState.adminSearchQuery,
          onValueChange = onSearchQueryChanged,
          placeholder = { Text(stringResource(R.string.admin_search_placeholder)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (uiState.adminSearchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChanged("") },
                modifier = Modifier.testTag("admin_clear_search_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.btn_clear_search),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("admin_video_search_input"),
        )
      }

      // Filter Chips
      item {
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            AdminFilterChip(
              label = stringResource(R.string.admin_filter_all),
              selected = uiState.adminFilter == AdminVideoFilter.ALL,
              onClick = { onSelectFilter(AdminVideoFilter.ALL) },
              tag = "admin_filter_all",
            )
          }
          item {
            AdminFilterChip(
              label = stringResource(R.string.admin_filter_published),
              selected = uiState.adminFilter == AdminVideoFilter.PUBLISHED,
              onClick = { onSelectFilter(AdminVideoFilter.PUBLISHED) },
              tag = "admin_filter_published",
            )
          }
          item {
            AdminFilterChip(
              label = stringResource(R.string.admin_filter_draft),
              selected = uiState.adminFilter == AdminVideoFilter.DRAFT,
              onClick = { onSelectFilter(AdminVideoFilter.DRAFT) },
              tag = "admin_filter_draft",
            )
          }
          item {
            AdminFilterChip(
              label = stringResource(R.string.admin_filter_sponsored),
              selected = uiState.adminFilter == AdminVideoFilter.SPONSORED,
              onClick = { onSelectFilter(AdminVideoFilter.SPONSORED) },
              tag = "admin_filter_sponsored",
            )
          }
        }
      }

      // Video List or Empty State
      val list = uiState.filteredAdminVideos
      if (list.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Filled.VideoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.admin_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.admin_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(list, key = { it.id }) { video ->
          AdminVideoCard(
            video = video,
            onTogglePublished = { onTogglePublished(video) },
            onPreview = { onPreviewVideo(video) },
            onEdit = { onEditVideo(video) },
            onDelete = { onDeleteVideo(video) },
          )
        }
      }

      // Policy & Rights Compliance Notice
      item {
        Card(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp).padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.admin_policy_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.admin_policy_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun AdminStatPill(
  label: String,
  value: String,
  highlightAmber: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (highlightAmber) CoinGoldContainer else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        1.dp,
        if (highlightAmber) CoinGold.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = if (highlightAmber) WarningAmber else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlightAmber) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AdminFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
    shape = RoundedCornerShape(50),
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.primary,
      ),
    modifier = Modifier.testTag(tag),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminVideoCard(
  video: ManagedVideo,
  onTogglePublished: () -> Unit,
  onPreview: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("admin_video_card_${video.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        1.dp,
        if (video.isSponsored) CoinGold.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        VideoThumbnailBox(
          thumbnailUrl = video.thumbnailUrl,
          isSponsored = video.isSponsored,
          modifier = Modifier.size(width = 92.dp, height = 68.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SourceBadgePill(sourceType = video.sourceType)
            CategoryBadgePill(category = video.category)
            if (video.isSponsored) {
              SponsoredBadgePill()
            }
            Surface(
              shape = RoundedCornerShape(50),
              color =
                if (video.isPublished) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text =
                  if (video.isPublished) stringResource(R.string.admin_status_published)
                  else stringResource(R.string.admin_status_draft),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (video.isPublished) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = video.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (video.description.isNotBlank()) {
            Text(
              text = video.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Public,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = VideoUrlValidator.safeHostLabel(video.videoUrl),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TextButton(
          onClick = onTogglePublished,
          modifier = Modifier.heightIn(min = 48.dp).testTag("admin_toggle_publish_${video.id}"),
        ) {
          Text(
            text =
              if (video.isPublished) stringResource(R.string.admin_action_unpublish)
              else stringResource(R.string.admin_action_publish),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onPreview,
            modifier = Modifier.testTag("admin_preview_${video.id}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = stringResource(R.string.cd_open_video),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("admin_edit_${video.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = stringResource(R.string.cd_edit_video),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("admin_delete_${video.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = stringResource(R.string.cd_delete_video),
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoEditorDialog(
  editor: VideoEditorState,
  onUpdate: ((VideoEditorState) -> VideoEditorState) -> Unit,
  onSave: () -> Unit,
  onDismiss: () -> Unit,
) {
  val urlHint =
    when (editor.sourceType) {
      VideoSourceType.PEXELS -> stringResource(R.string.admin_field_video_url_hint_pexels)
      VideoSourceType.PIXABAY -> stringResource(R.string.admin_field_video_url_hint_pixabay)
      else -> stringResource(R.string.admin_field_video_url_hint_creator)
    }

  val previewThumbUrl =
    (VideoUrlValidator.validateExternalUrl(editor.thumbnailUrl, allowBlank = true)
        as? UrlValidationResult.Valid)
      ?.normalizedUrl
      .orEmpty()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(16.dp).widthIn(max = 560.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 4.dp,
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text =
              if (editor.isEditMode) stringResource(R.string.admin_editor_edit_title)
              else stringResource(R.string.admin_editor_add_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.btn_cancel),
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Scrollable form body
        Column(
          modifier =
            Modifier.weight(1f, fill = false)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Source Selector
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.admin_field_source),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(
                  VideoSourceType.PEXELS to R.string.admin_source_pexels,
                  VideoSourceType.PIXABAY to R.string.admin_source_pixabay,
                  VideoSourceType.CREATOR to R.string.admin_source_creator,
                )
                .forEach { (code, labelRes) ->
                  FilterChip(
                    selected = editor.sourceType == code,
                    onClick = {
                      onUpdate { it.copy(sourceType = code, videoUrlError = null) }
                    },
                    label = { Text(stringResource(labelRes)) },
                    shape = RoundedCornerShape(50),
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                      ),
                    modifier = Modifier.testTag("source_chip_${code.lowercase()}"),
                  )
                }
            }
          }

          // Category Selector
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.admin_field_category),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VideoCategories.list) { category ->
                FilterChip(
                  selected = editor.category == category,
                  onClick = { onUpdate { it.copy(category = category) } },
                  label = { Text(category) },
                  shape = RoundedCornerShape(50),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                  modifier = Modifier.testTag("editor_category_chip_$category"),
                )
              }
            }
          }

          OutlinedTextField(
            value = editor.title,
            onValueChange = { value ->
              onUpdate { it.copy(title = value, titleError = null) }
            },
            label = { Text(stringResource(R.string.admin_field_title)) },
            placeholder = { Text(stringResource(R.string.admin_field_title_hint)) },
            isError = editor.titleError != null,
            supportingText = { editor.titleError?.let { Text(it) } },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
          )

          OutlinedTextField(
            value = editor.videoUrl,
            onValueChange = { value ->
              onUpdate { it.copy(videoUrl = value, videoUrlError = null) }
            },
            label = { Text(stringResource(R.string.admin_field_video_url)) },
            placeholder = { Text(urlHint) },
            isError = editor.videoUrlError != null,
            supportingText = { editor.videoUrlError?.let { Text(it) } },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("editor_video_url_input"),
          )

          OutlinedTextField(
            value = editor.thumbnailUrl,
            onValueChange = { value ->
              onUpdate { it.copy(thumbnailUrl = value, thumbnailUrlError = null) }
            },
            label = { Text(stringResource(R.string.admin_field_thumbnail_url)) },
            placeholder = { Text("https://...") },
            isError = editor.thumbnailUrlError != null,
            supportingText = { editor.thumbnailUrlError?.let { Text(it) } },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("editor_thumbnail_url_input"),
          )

          if (previewThumbUrl.isNotBlank()) {
            VideoThumbnailBox(
              thumbnailUrl = previewThumbUrl,
              isSponsored = editor.isSponsored,
              modifier = Modifier.fillMaxWidth().height(124.dp),
            )
          }

          OutlinedTextField(
            value = editor.creatorName,
            onValueChange = { value -> onUpdate { it.copy(creatorName = value) } },
            label = { Text(stringResource(R.string.admin_field_creator)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("editor_creator_input"),
          )

          OutlinedTextField(
            value = editor.description,
            onValueChange = { value -> onUpdate { it.copy(description = value) } },
            label = { Text(stringResource(R.string.admin_field_description)) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("editor_description_input"),
          )

          // Sponsored toggle
          Surface(
            shape = RoundedCornerShape(14.dp),
            color =
              if (editor.isSponsored) CoinGoldContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.admin_toggle_sponsored),
                  style = MaterialTheme.typography.titleSmall,
                  color =
                    if (editor.isSponsored) WarningAmber
                    else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.admin_toggle_sponsored_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color =
                    if (editor.isSponsored) WarningAmber.copy(alpha = 0.9f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Switch(
                checked = editor.isSponsored,
                onCheckedChange = { checked -> onUpdate { it.copy(isSponsored = checked) } },
                modifier = Modifier.testTag("editor_sponsored_switch"),
              )
            }
          }

          // Publish toggle
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.admin_toggle_publish),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.admin_toggle_publish_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Switch(
                checked = editor.isPublished,
                onCheckedChange = { checked -> onUpdate { it.copy(isPublished = checked) } },
                modifier = Modifier.testTag("editor_publish_switch"),
              )
            }
          }

          // Rights confirmation checkbox
          Column {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    onUpdate {
                      it.copy(rightsConfirmed = !it.rightsConfirmed, rightsError = null)
                    }
                  }
                  .padding(vertical = 4.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Checkbox(
                checked = editor.rightsConfirmed,
                onCheckedChange = { checked ->
                  onUpdate { it.copy(rightsConfirmed = checked, rightsError = null) }
                },
                modifier = Modifier.testTag("editor_rights_checkbox"),
              )
              Text(
                text = stringResource(R.string.admin_rights_checkbox),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 10.dp),
              )
            }
            editor.rightsError?.let { errorText ->
              Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp),
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Footer actions
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.btn_cancel))
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onSave,
            enabled = !editor.isSaving,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.heightIn(min = 48.dp).testTag("editor_save_button"),
          ) {
            Text(
              text =
                if (editor.isEditMode) stringResource(R.string.admin_btn_update)
                else stringResource(R.string.admin_btn_save)
            )
          }
        }
      }
    }
  }
}
