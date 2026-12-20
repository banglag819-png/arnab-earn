package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WithdrawalStatus
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.WarningAmber

@Composable
fun WithdrawalStatusPill(
  status: String,
  modifier: Modifier = Modifier,
) {
  val (bgColor, contentColor, icon) =
    when (status) {
      WithdrawalStatus.APPROVED ->
        Triple(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.primary,
          Icons.Filled.CheckCircle,
        )
      WithdrawalStatus.REJECTED ->
        Triple(
          MaterialTheme.colorScheme.errorContainer,
          MaterialTheme.colorScheme.error,
          Icons.Filled.Cancel,
        )
      else ->
        Triple(
          CoinGoldContainer,
          WarningAmber,
          Icons.Filled.Schedule,
        )
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = bgColor,
    border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(13.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "${WithdrawalStatus.labelBn(status)} (${WithdrawalStatus.labelEn(status)})",
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun DemoOnlyBadge(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = CoinGoldContainer,
    border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f)),
  ) {
    Text(
      text = stringResource(R.string.demo_only_badge),
      style = MaterialTheme.typography.labelSmall,
      color = WarningAmber,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}
