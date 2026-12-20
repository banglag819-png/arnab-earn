package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminUserSummary
import com.example.data.PeriodActivityStat
import com.example.ui.AdminDashboardUiState
import com.example.ui.DashboardPeriod
import com.example.ui.FormatUtils
import com.example.ui.VideoPerformanceStat
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DemoOnlyBadge
import com.example.ui.components.SourceBadgePill
import com.example.ui.components.SponsoredBadgePill
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.WarningAmber

@Composable
fun AdminDashboardScreen(
  uiState: AdminDashboardUiState,
  onSelectPeriod: (DashboardPeriod) -> Unit,
  onUserSearchChanged: (String) -> Unit,
  onRefresh: () -> Unit,
  onOpenPendingWithdrawals: () -> Unit,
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
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header Row with DEMO ONLY pill & Refresh action
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text(
              text = stringResource(R.string.dashboard_overview_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            DemoOnlyBadge()
          }
          IconButton(
            onClick = onRefresh,
            enabled = !uiState.isLoading,
            modifier = Modifier.testTag("dashboard_refresh_button"),
          ) {
            if (uiState.isLoading) {
              CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
              )
            } else {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.cd_dashboard_refresh),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      if (uiState.errorMessage != null) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Text(
              text = uiState.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      // 2x2 KPI Summary Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            DashboardKpiCard(
              label = stringResource(R.string.kpi_total_users),
              value = "${uiState.totalUsers}",
              subtext = stringResource(R.string.kpi_registered_accounts),
              icon = Icons.Filled.Group,
              modifier = Modifier.weight(1f).testTag("kpi_total_users"),
            )
            DashboardKpiCard(
              label = stringResource(R.string.kpi_total_videos_watched),
              value = "${uiState.totalVideosWatched}",
              subtext = stringResource(R.string.kpi_completed_clips),
              icon = Icons.Filled.PlayCircle,
              modifier = Modifier.weight(1f).testTag("kpi_total_videos"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            DashboardKpiCard(
              label = stringResource(R.string.kpi_total_demo_coins),
              value = "${uiState.totalDemoCoinsDistributed}",
              subtext =
                "৳${FormatUtils.formatBdt(FormatUtils.coinsToBdt(uiState.totalDemoCoinsDistributed))} • DEMO ONLY",
              icon = Icons.Filled.MonetizationOn,
              highlightGold = true,
              modifier = Modifier.weight(1f).testTag("kpi_total_coins"),
            )
            DashboardKpiCard(
              label = stringResource(R.string.kpi_pending_withdrawals),
              value = "${uiState.pendingWithdrawals}",
              subtext = stringResource(R.string.kpi_tap_to_review),
              icon = Icons.Filled.Schedule,
              highlightAmber = uiState.pendingWithdrawals > 0,
              onClick = onOpenPendingWithdrawals,
              modifier = Modifier.weight(1f).testTag("kpi_pending_withdrawals"),
            )
          }
        }
      }

      // Daily & Monthly Activity Statistics Chart Card
      item {
        ActivityStatsCard(
          selectedPeriod = uiState.selectedPeriod,
          stats = uiState.activePeriodStats,
          totalVideos = uiState.periodVideosTotal,
          totalCoins = uiState.periodCoinsTotal,
          totalWithdrawals = uiState.periodWithdrawTotal,
          onSelectPeriod = onSelectPeriod,
        )
      }

      // DEMO ONLY financial transparency banner
      item {
        DemoNoticeBanner(text = stringResource(R.string.dashboard_demo_notice))
      }

      // User Search Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.dashboard_users_title, uiState.filteredUsers.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          DemoOnlyBadge()
        }
      }

      item {
        OutlinedTextField(
          value = uiState.userSearchQuery,
          onValueChange = onUserSearchChanged,
          placeholder = { Text(stringResource(R.string.dashboard_user_search_hint)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (uiState.userSearchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onUserSearchChanged("") },
                modifier = Modifier.testTag("dashboard_clear_user_search"),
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
          modifier = Modifier.fillMaxWidth().testTag("dashboard_user_search_input"),
        )
      }

      if (uiState.filteredUsers.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = stringResource(R.string.dashboard_users_empty),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(uiState.filteredUsers.take(25), key = { "user_${it.uid}" }) { user ->
          AdminUserRowCard(user = user)
        }
      }

      // Video Performance Statistics Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.dashboard_video_perf_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      if (uiState.videoPerformance.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = stringResource(R.string.dashboard_video_perf_empty),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        items(uiState.videoPerformance, key = { "perf_${it.videoId}" }) { stat ->
          VideoPerformanceCard(stat = stat)
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun DashboardKpiCard(
  label: String,
  value: String,
  subtext: String,
  icon: ImageVector,
  highlightGold: Boolean = false,
  highlightAmber: Boolean = false,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    when {
      highlightAmber -> CoinGoldContainer
      else -> MaterialTheme.colorScheme.surface
    }
  val borderColor =
    when {
      highlightAmber || highlightGold -> CoinGold.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.outlineVariant
    }
  val iconTint = if (highlightAmber || highlightGold) WarningAmber else MaterialTheme.colorScheme.primary
  val iconBg = if (highlightAmber || highlightGold) CoinGoldContainer else MaterialTheme.colorScheme.primaryContainer

  val cardContent: @Composable () -> Unit = {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = if (highlightAmber) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        color = if (highlightAmber) WarningAmber else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = subtext,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlightAmber) WarningAmber.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }

  if (onClick != null) {
    Card(
      onClick = onClick,
      modifier = modifier,
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = BorderStroke(1.dp, borderColor),
    ) {
      cardContent()
    }
  } else {
    Card(
      modifier = modifier,
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = containerColor),
      border = BorderStroke(1.dp, borderColor),
    ) {
      cardContent()
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityStatsCard(
  selectedPeriod: DashboardPeriod,
  stats: List<PeriodActivityStat>,
  totalVideos: Int,
  totalCoins: Long,
  totalWithdrawals: Int,
  onSelectPeriod: (DashboardPeriod) -> Unit,
) {
  val barColor = MaterialTheme.colorScheme.primary
  val trackColor = MaterialTheme.colorScheme.primaryContainer
  val withdrawColor = CoinGold
  val maxVideos = (stats.maxOfOrNull { it.videosEarned } ?: 0).coerceAtLeast(1)

  Card(
    modifier = Modifier.fillMaxWidth().testTag("dashboard_activity_chart_card"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.dashboard_activity_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FilterChip(
            selected = selectedPeriod == DashboardPeriod.DAILY,
            onClick = { onSelectPeriod(DashboardPeriod.DAILY) },
            label = { Text(stringResource(R.string.period_daily)) },
            shape = RoundedCornerShape(50),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.testTag("dashboard_period_daily"),
          )
          FilterChip(
            selected = selectedPeriod == DashboardPeriod.MONTHLY,
            onClick = { onSelectPeriod(DashboardPeriod.MONTHLY) },
            label = { Text(stringResource(R.string.period_monthly)) },
            shape = RoundedCornerShape(50),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.testTag("dashboard_period_monthly"),
          )
        }
      }

      // Period Totals Mini Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PeriodMiniSummary(
          label = stringResource(R.string.dashboard_videos_label),
          value = "$totalVideos",
          modifier = Modifier.weight(1f),
        )
        PeriodMiniSummary(
          label = stringResource(R.string.dashboard_coins_label),
          value = "$totalCoins",
          modifier = Modifier.weight(1f),
        )
        PeriodMiniSummary(
          label = stringResource(R.string.dashboard_withdrawals_label),
          value = "$totalWithdrawals",
          modifier = Modifier.weight(1f),
        )
      }

      // Canvas Bar Chart sized dynamically via DrawScope
      if (stats.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Canvas(modifier = Modifier.fillMaxWidth().height(128.dp)) {
            val count = stats.size
            val slotWidth = size.width / count.toFloat()
            val barWidth = (slotWidth * 0.56f).coerceAtMost(38.dp.toPx())
            val maxBarHeight = size.height - 10.dp.toPx()

            stats.forEachIndexed { index, item ->
              val centerX = slotWidth * index + slotWidth / 2f
              val left = centerX - barWidth / 2f
              // Background track bar
              drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, 6.dp.toPx()),
                size = Size(barWidth, maxBarHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )
              if (item.videosEarned > 0) {
                val ratio = item.videosEarned.toFloat() / maxVideos.toFloat()
                val filledHeight = (maxBarHeight * ratio).coerceAtLeast(8.dp.toPx())
                drawRoundRect(
                  color = barColor,
                  topLeft = Offset(left, 6.dp.toPx() + (maxBarHeight - filledHeight)),
                  size = Size(barWidth, filledHeight),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
              }
              if (item.withdrawRequests > 0) {
                drawCircle(
                  color = withdrawColor,
                  radius = 3.5.dp.toPx(),
                  center = Offset(centerX, 3.dp.toPx()),
                )
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth()) {
            stats.forEach { item ->
              Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = "${item.videosEarned}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
                Text(
                  text = item.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PeriodMiniSummary(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AdminUserRowCard(user: AdminUserSummary) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("dashboard_user_card_${user.uid}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Person,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = user.displayName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = user.email,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            stringResource(
              R.string.dashboard_user_stats_format,
              user.videosCompleted,
              user.withdrawRequestCount,
            ),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${user.demoCoins} Coins",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "৳${FormatUtils.formatBdt(FormatUtils.coinsToBdt(user.demoCoins))}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = stringResource(R.string.demo_only_badge),
          style = MaterialTheme.typography.labelSmall,
          color = WarningAmber,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoPerformanceCard(stat: VideoPerformanceStat) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("dashboard_video_perf_${stat.videoId}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          CategoryBadgePill(category = stat.category)
          SourceBadgePill(sourceType = stat.sourceType)
          if (stat.isSponsored) SponsoredBadgePill()
        }
        Text(
          text = stat.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (stat.isPublished) stringResource(R.string.admin_status_published)
            else stringResource(R.string.admin_status_draft),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${stat.uniqueWatches}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = stringResource(R.string.dashboard_perf_claims_label),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text =
            if (stat.isSponsored) "0 Coins"
            else "${stat.demoCoinsDistributed} DEMO",
          style = MaterialTheme.typography.labelSmall,
          color = if (stat.isSponsored) MaterialTheme.colorScheme.onSurfaceVariant else WarningAmber,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
