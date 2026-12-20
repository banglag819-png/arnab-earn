package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.ManagedVideo
import com.example.data.VideoSourceType
import com.example.ui.UrlValidationResult
import com.example.ui.VideoUrlValidator
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarningAmber

@Composable
fun VideoThumbnailBox(
  thumbnailUrl: String,
  isSponsored: Boolean,
  modifier: Modifier = Modifier,
  showPlayOverlay: Boolean = false,
) {
  val bgBrush =
    if (isSponsored) {
      Brush.linearGradient(colors = listOf(WarningAmber, CoinGold))
    } else {
      Brush.linearGradient(colors = listOf(EmeraldDeep, EmeraldPrimary))
    }

  Box(
    modifier = modifier.clip(RoundedCornerShape(14.dp)).background(bgBrush),
    contentAlignment = Alignment.Center,
  ) {
    val safeThumbUrl =
      remember(thumbnailUrl) {
        if (
          thumbnailUrl.startsWith("https://") &&
            VideoUrlValidator.validateExternalUrl(thumbnailUrl, allowBlank = false)
              is UrlValidationResult.Valid
        ) {
          thumbnailUrl
        } else {
          ""
        }
      }
    if (safeThumbUrl.isNotEmpty()) {
      SubcomposeAsyncImage(
        model = safeThumbUrl,
        contentDescription = stringResource(R.string.cd_video_thumbnail),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = {
          Icon(
            imageVector =
              if (isSponsored) Icons.Filled.Campaign else Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = PureWhite.copy(alpha = 0.7f),
            modifier = Modifier.size(28.dp),
          )
        },
        error = {
          Icon(
            imageVector =
              if (isSponsored) Icons.Filled.Campaign else Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = PureWhite.copy(alpha = 0.85f),
            modifier = Modifier.size(28.dp),
          )
        },
      )
    } else {
      Icon(
        imageVector = if (isSponsored) Icons.Filled.Campaign else Icons.Filled.VideoLibrary,
        contentDescription = null,
        tint = PureWhite.copy(alpha = 0.9f),
        modifier = Modifier.size(28.dp),
      )
    }

    if (showPlayOverlay) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(RoundedCornerShape(50))
            .background(PureWhite.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          tint = if (isSponsored) WarningAmber else EmeraldDeep,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun SourceBadgePill(
  sourceType: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.primaryContainer,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.VerifiedUser,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(12.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = VideoSourceType.labelBn(sourceType),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun CategoryBadgePill(
  category: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Text(
      text = category,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun SponsoredBadgePill(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = CoinGoldContainer,
    border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Campaign,
        contentDescription = null,
        tint = WarningAmber,
        modifier = Modifier.size(12.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = stringResource(R.string.sponsored_badge),
        style = MaterialTheme.typography.labelSmall,
        color = WarningAmber,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExternalVideoItemCard(
  video: ManagedVideo,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isRewardClaimed: Boolean = false,
) {
  val borderColor =
    if (video.isSponsored) CoinGold.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.outlineVariant

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag(
          if (video.isSponsored) "sponsored_video_card_${video.id}"
          else "published_video_card_${video.id}"
        ),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VideoThumbnailBox(
        thumbnailUrl = video.thumbnailUrl,
        isSponsored = video.isSponsored,
        showPlayOverlay = !video.isSponsored,
        modifier = Modifier.size(width = 104.dp, height = 78.dp),
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (video.isSponsored) {
            SponsoredBadgePill()
          }
          CategoryBadgePill(category = video.category)
          SourceBadgePill(sourceType = video.sourceType)
        }
        Spacer(modifier = Modifier.height(5.dp))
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
            maxLines = 1,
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
            text =
              if (video.creatorName.isNotBlank())
                "${video.creatorName} • ${VideoUrlValidator.safeHostLabel(video.videoUrl)}"
              else VideoUrlValidator.safeHostLabel(video.videoUrl),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (!video.isSponsored) {
            Surface(
              shape = RoundedCornerShape(50),
              color =
                if (isRewardClaimed) MaterialTheme.colorScheme.primaryContainer
                else CoinGoldContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (isRewardClaimed) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                  text =
                    if (isRewardClaimed) stringResource(R.string.library_reward_claimed)
                    else "+2 Coins",
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (isRewardClaimed) MaterialTheme.colorScheme.primary
                    else WarningAmber,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          } else {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = stringResource(R.string.cd_open_video),
              tint = WarningAmber,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoPreviewDialog(
  video: ManagedVideo,
  isRewardClaimed: Boolean,
  isClaimingReward: Boolean,
  rewardFeedbackMessage: String?,
  onOpenExternal: () -> Unit,
  onClaimDemoReward: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VideoThumbnailBox(
          thumbnailUrl = video.thumbnailUrl,
          isSponsored = video.isSponsored,
          showPlayOverlay = true,
          modifier = Modifier.fillMaxWidth().height(150.dp),
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (video.isSponsored) SponsoredBadgePill()
          CategoryBadgePill(category = video.category)
          SourceBadgePill(sourceType = video.sourceType)
        }
        Text(
          text = video.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (video.description.isNotBlank()) {
          Text(
            text = video.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        val attribution =
          if (video.creatorName.isNotBlank()) {
            "${video.creatorName} (${VideoUrlValidator.safeHostLabel(video.videoUrl)})"
          } else {
            VideoUrlValidator.safeHostLabel(video.videoUrl)
          }
        Text(
          text = stringResource(R.string.preview_dialog_creator_format, attribution),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        // One-time demo reward action strictly for published regular (non-sponsored) library videos
        if (!video.isSponsored && video.isPublished) {
          OutlinedButton(
            onClick = onClaimDemoReward,
            enabled = !isRewardClaimed && !isClaimingReward,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("library_claim_reward_button"),
          ) {
            Icon(
              imageVector =
                if (isRewardClaimed) Icons.Filled.CheckCircle else Icons.Filled.MonetizationOn,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text =
                if (isRewardClaimed) stringResource(R.string.library_reward_claimed)
                else stringResource(R.string.btn_claim_library_coin),
              fontWeight = FontWeight.Bold,
            )
          }
        }

        AnimatedVisibility(visible = rewardFeedbackMessage != null) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = rewardFeedbackMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp).padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                if (video.isSponsored) stringResource(R.string.preview_dialog_no_reward)
                else stringResource(R.string.preview_dialog_library_reward_hint),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onOpenExternal,
        colors =
          ButtonDefaults.buttonColors(
            containerColor =
              if (video.isSponsored) WarningAmber else MaterialTheme.colorScheme.primary,
            contentColor = PureWhite,
          ),
        modifier = Modifier.testTag("preview_open_external_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text =
            if (video.isSponsored) stringResource(R.string.btn_open_sponsored)
            else stringResource(R.string.btn_watch_external)
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.btn_cancel))
      }
    },
  )
}
