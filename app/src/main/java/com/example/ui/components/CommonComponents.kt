package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.ui.FormatUtils
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkTint
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeTint
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainerLight

@Composable
fun ArnabTopBar(
  title: String,
  showResetButton: Boolean,
  onResetClick: () -> Unit,
  onSignOutClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          modifier =
            Modifier.size(42.dp)
              .testTag("home_app_logo"),
          shape = CircleShape,
          color = colorResource(id = R.color.splash_emerald),
          border = BorderStroke(1.2.dp, CoinGoldContainer.copy(alpha = 0.85f)),
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_ae_logo_mark),
            contentDescription = stringResource(R.string.cd_app_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().clip(CircleShape),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
            ) {
              Text(
                text = stringResource(R.string.demo_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Text(
            text = stringResource(R.string.demo_mode_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (showResetButton) {
          IconButton(
            onClick = onResetClick,
            modifier = Modifier.testTag("reset_demo_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = stringResource(R.string.cd_reset_button),
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        if (onSignOutClick != null) {
          IconButton(
            onClick = onSignOutClick,
            modifier = Modifier.testTag("top_bar_sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = stringResource(R.string.cd_sign_out),
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun GoalProgressCard(
  currentCoins: Int,
  balanceBdt: Double,
  goalProgress: Float,
  remainingCoins: Int,
  remainingBdt: Double,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = goalProgress,
      animationSpec = spring(dampingRatio = 0.8f, stiffness = 240f),
      label = "goal_progress",
    )

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.goal_section_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.goal_progress_format, FormatUtils.formatBdt(balanceBdt)),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.primaryContainer,
        strokeCap = StrokeCap.Round,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            if (remainingCoins <= 0) {
              stringResource(R.string.goal_reached)
            } else {
              stringResource(
                R.string.goal_remaining_format,
                remainingCoins,
                FormatUtils.formatBdt(remainingBdt),
              )
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.goal_coins_format, currentCoins),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
fun DemoNoticeBanner(
  text: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = WarningContainerLight,
    border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = WarningAmber,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = WarningAmber,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
fun ActivityRowItem(
  record: ActivityRecord,
  modifier: Modifier = Modifier,
) {
  val isEarn = record.type == ActivityType.EARN
  val isBkash = record.paymentMethod == "বিকাশ"

  val iconBg =
    when {
      isEarn -> MaterialTheme.colorScheme.primaryContainer
      isBkash -> BkashPinkTint
      else -> NagadOrangeTint
    }
  val iconTint =
    when {
      isEarn -> MaterialTheme.colorScheme.primary
      isBkash -> BkashPink
      else -> NagadOrange
    }

  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (isEarn) Icons.Filled.PlayCircle else Icons.Filled.AccountBalanceWallet,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = record.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val subtitle =
        if (isEarn) {
          "${stringResource(R.string.record_video_subtitle)} • ${FormatUtils.formatTimestamp(record.timestampMillis)}"
        } else {
          "${record.phoneNumber} • ${FormatUtils.formatTimestamp(record.timestampMillis)}"
        }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.width(8.dp))

    Column(horizontalAlignment = Alignment.End) {
      if (isEarn) {
        Text(
          text = "+${record.pointsDelta} Coins",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "৳${FormatUtils.formatBdt(FormatUtils.coinsToBdt(record.pointsDelta))}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Text(
          text = "৳${FormatUtils.formatBdt(record.amountBdt)}",
          style = MaterialTheme.typography.titleSmall,
          color = iconTint,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = stringResource(R.string.record_withdraw_status),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
