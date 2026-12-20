package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ManagedVideo
import com.example.data.VideoCategories
import com.example.ui.ArnabEarnUiState
import com.example.ui.DemoVideoTask
import com.example.ui.FormatUtils
import com.example.ui.components.ActivityRowItem
import com.example.ui.components.DemoOnlyBadge
import com.example.ui.components.ExternalVideoItemCard
import com.example.ui.components.GoalProgressCard
import com.example.ui.components.SponsoredBadgePill
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarningAmber

@Composable
fun EarnScreen(
  uiState: ArnabEarnUiState,
  publishedVideos: List<ManagedVideo>,
  totalPublishedCount: Int,
  sponsoredVideos: List<ManagedVideo>,
  claimedVideoIds: Set<String>,
  isAdmin: Boolean = false,
  searchQuery: String,
  selectedCategory: String,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCategory: (String) -> Unit,
  onClaimInstant: () -> Unit,
  onStartVideo: (DemoVideoTask) -> Unit,
  onCancelVideo: () -> Unit,
  onOpenExternalVideo: (ManagedVideo) -> Unit,
  onOpenAdmin: () -> Unit,
  onOpenWallet: () -> Unit,
  onOpenHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animatedPoints by
    animateIntAsState(
      targetValue = uiState.totalPoints,
      animationSpec = spring(dampingRatio = 0.75f, stiffness = 300f),
      label = "points_counter",
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("earn_hero_card"),
          shape = RoundedCornerShape(24.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(212.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_earn_hero_1797674669228),
              contentDescription = stringResource(R.string.cd_earn_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            // Directional emerald gradient scrim for sharp text contrast
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          EmeraldDeep.copy(alpha = 0.94f),
                          EmeraldDeep.copy(alpha = 0.80f),
                          EmeraldPrimary.copy(alpha = 0.28f),
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(20.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = stringResource(R.string.welcome_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = CoinGoldContainer,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.welcome_subtitle),
                  style = MaterialTheme.typography.bodyMedium,
                  color = PureWhite.copy(alpha = 0.9f),
                )
              }

              Column {
                Text(
                  text = stringResource(R.string.your_points_label),
                  style = MaterialTheme.typography.labelLarge,
                  color = PureWhite.copy(alpha = 0.8f),
                )
                Row(
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "$animatedPoints",
                    style = MaterialTheme.typography.displayMedium,
                    color = PureWhite,
                    modifier = Modifier.testTag("total_points_text"),
                  )
                  Text(
                    text = "Coins",
                    style = MaterialTheme.typography.titleMedium,
                    color = CoinGoldBright,
                    modifier = Modifier.padding(bottom = 6.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  shape = RoundedCornerShape(50),
                  color = PureWhite.copy(alpha = 0.16f),
                ) {
                  Text(
                    text =
                      "${stringResource(R.string.demo_balance_label)}: ৳${FormatUtils.formatBdt(uiState.balanceBdt)}  •  ${stringResource(R.string.rate_info)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Quick Stats Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          QuickStatCard(
            label = stringResource(R.string.videos_watched_label),
            value = "${uiState.videoCount} / ${FormatUtils.TARGET_VIDEOS_FOR_WITHDRAW}",
            icon = Icons.Filled.VideoLibrary,
            onClick = onOpenHistory,
            modifier = Modifier.weight(1f).testTag("stat_videos_card"),
          )
          QuickStatCard(
            label = stringResource(R.string.demo_balance_label),
            value = "৳${FormatUtils.formatBdt(uiState.balanceBdt)}",
            icon = Icons.Filled.AccountBalanceWallet,
            onClick = onOpenWallet,
            modifier = Modifier.weight(1f).testTag("stat_balance_card"),
          )
        }
      }

      // Primary Action / Active Video Progress Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.earn_demo_action_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              DemoOnlyBadge()
            }
            AnimatedVisibility(visible = uiState.isWatchingVideo) {
              val animatedWatchProgress by
                animateFloatAsState(
                  targetValue = uiState.watchProgress,
                  animationSpec = spring(dampingRatio = 0.9f, stiffness = 200f),
                  label = "watch_progress",
                )
              Column(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(38.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primaryContainer),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Filled.PlayCircleFilled,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = uiState.activeVideoTitle ?: stringResource(R.string.watching_video_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text =
                          stringResource(
                            R.string.watching_video_hint,
                            uiState.watchSecondsRemaining,
                          ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  IconButton(
                    onClick = onCancelVideo,
                    modifier = Modifier.testTag("cancel_video_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Close,
                      contentDescription = stringResource(R.string.btn_cancel),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                  progress = { animatedWatchProgress },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.primaryContainer,
                  strokeCap = StrokeCap.Round,
                )
              }
            }

            // Primary instant claim button matching the user's HTML prototype
            Button(
              onClick = onClaimInstant,
              enabled = !uiState.isClaimingReward,
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("claim_points_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_video_complete),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated status message
            AnimatedContent(
              targetState = Pair(uiState.earnMessage, uiState.lastEarnedPulseId),
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "earn_message_anim",
            ) { (message, pulseId) ->
              val isSuccess = pulseId > 0 && !uiState.isWatchingVideo
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color =
                  if (isSuccess) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector =
                      if (isSuccess) Icons.Filled.MonetizationOn else Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isSuccess) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.testTag("earn_status_message"),
                  )
                }
              }
            }
          }
        }
      }

      // Goal progress toward 100 BDT
      item {
        GoalProgressCard(
          currentCoins = uiState.totalPoints,
          balanceBdt = uiState.balanceBdt,
          goalProgress = uiState.goalProgress,
          remainingCoins = uiState.remainingCoins,
          remainingBdt = uiState.remainingBdt,
        )
      }

      // Video Library Search + Categories + Published Videos
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.published_videos_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.published_videos_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (isAdmin) {
            TextButton(
              onClick = onOpenAdmin,
              modifier = Modifier.testTag("open_admin_from_earn_button"),
            ) {
              Text(
                text = stringResource(R.string.btn_open_admin),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      if (totalPublishedCount > 0) {
        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text(stringResource(R.string.video_search_placeholder)) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChanged("") },
                  modifier = Modifier.testTag("home_clear_search_button"),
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
            modifier = Modifier.fillMaxWidth().testTag("home_video_search_input"),
          )
        }

        item {
          val categories = listOf(VideoCategories.ALL) + VideoCategories.list
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(categories) { category ->
              FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = { Text(text = category, style = MaterialTheme.typography.labelLarge) },
                shape = RoundedCornerShape(50),
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.testTag("home_category_chip_$category"),
              )
            }
          }
        }
      }

      if (totalPublishedCount == 0) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Text(
                text = stringResource(R.string.published_empty_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.published_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else if (publishedVideos.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Text(
                text = stringResource(R.string.search_empty_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.search_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(8.dp))
              TextButton(
                onClick = {
                  onSearchQueryChanged("")
                  onSelectCategory(VideoCategories.ALL)
                },
                modifier = Modifier.testTag("home_reset_search_filters_button"),
              ) {
                Text(text = stringResource(R.string.btn_clear_search))
              }
            }
          }
        }
      } else {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            publishedVideos.forEach { video ->
              ExternalVideoItemCard(
                video = video,
                isRewardClaimed = video.id in claimedVideoIds,
                onClick = { onOpenExternalVideo(video) },
              )
            }
          }
        }
      }

      // Separate Sponsored Content Section (zero coin rewards for ads / views)
      if (sponsoredVideos.isNotEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CoinGoldContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.55f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SponsoredBadgePill()
                Text(
                  text = stringResource(R.string.sponsored_section_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = WarningAmber,
                )
              }
              Text(
                text = stringResource(R.string.sponsored_no_reward_note),
                style = MaterialTheme.typography.bodySmall,
                color = WarningAmber,
              )
              sponsoredVideos.forEach { video ->
                ExternalVideoItemCard(
                  video = video,
                  onClick = { onOpenExternalVideo(video) },
                )
              }
            }
          }
        }
      }

      // Short Demo Video Tasks Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.quick_videos_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
          )
          DemoOnlyBadge()
        }
      }

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            uiState.demoVideoTasks.forEachIndexed { index, task ->
              val isActive = uiState.isWatchingVideo && uiState.activeVideoTitle == task.title
              DemoVideoRow(
                task = task,
                isActive = isActive,
                onClick = { onStartVideo(task) },
              )
              if (index < uiState.demoVideoTasks.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )
              }
            }
          }
        }
      }

      // Recent Activity Preview
      if (uiState.records.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.recent_activity_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            TextButton(
              onClick = onOpenHistory,
              modifier = Modifier.testTag("see_all_history_button"),
            ) {
              Text(
                text = stringResource(R.string.see_all),
                style = MaterialTheme.typography.labelLarge,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }

        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            val recent = uiState.records.take(3)
            Column {
              recent.forEachIndexed { index, record ->
                ActivityRowItem(record = record)
                if (index < recent.lastIndex) {
                  HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                  )
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun QuickStatCard(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun DemoVideoRow(
  task: DemoVideoTask,
  isActive: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag("demo_video_task_${task.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(44.dp)
          .clip(RoundedCornerShape(13.dp))
          .background(
            if (isActive) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.primaryContainer
          ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = null,
        tint =
          if (isActive) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = task.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${task.category} • ${task.durationSeconds} সেকেন্ড",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Surface(
      shape = RoundedCornerShape(50),
      color = CoinGoldContainer,
    ) {
      Text(
        text = "+${task.rewardPoints} Coins",
        style = MaterialTheme.typography.labelMedium,
        color = WarningAmber,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      )
    }
  }
}
