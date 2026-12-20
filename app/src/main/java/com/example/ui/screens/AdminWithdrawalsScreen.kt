package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WithdrawalRequest
import com.example.data.WithdrawalStatus
import com.example.ui.AdminWithdrawalFilter
import com.example.ui.FormatUtils
import com.example.ui.WithdrawalAdminUiState
import com.example.ui.WithdrawalReviewDialogState
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DemoOnlyBadge
import com.example.ui.components.WithdrawalStatusPill
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkTint
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeTint
import com.example.ui.theme.WarningAmber

@Composable
fun AdminWithdrawalsScreen(
  uiState: WithdrawalAdminUiState,
  onSelectFilter: (AdminWithdrawalFilter) -> Unit,
  onReviewAction: (WithdrawalRequest, String) -> Unit,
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
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
              modifier =
                Modifier.fillMaxWidth()
                  .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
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
                modifier = Modifier.testTag("dismiss_withdrawal_admin_status"),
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

      // DEMO ONLY Warning Banner
      item {
        DemoNoticeBanner(text = stringResource(R.string.admin_withdraw_demo_notice))
      }

      // Stats Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          WithdrawStatPill(
            label = stringResource(R.string.admin_stat_total),
            value = "${uiState.totalCount}",
            modifier = Modifier.weight(1f),
          )
          WithdrawStatPill(
            label = stringResource(R.string.status_pending),
            value = "${uiState.pendingCount}",
            highlightAmber = true,
            modifier = Modifier.weight(1f),
          )
          WithdrawStatPill(
            label = stringResource(R.string.status_approved),
            value = "${uiState.approvedCount}",
            modifier = Modifier.weight(1f),
          )
          WithdrawStatPill(
            label = stringResource(R.string.status_rejected),
            value = "${uiState.rejectedCount}",
            highlightError = true,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Filter Chips
      item {
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            WithdrawFilterChip(
              label = stringResource(R.string.filter_all),
              selected = uiState.filter == AdminWithdrawalFilter.ALL,
              onClick = { onSelectFilter(AdminWithdrawalFilter.ALL) },
              tag = "admin_withdraw_filter_all",
            )
          }
          item {
            WithdrawFilterChip(
              label = stringResource(R.string.status_pending),
              selected = uiState.filter == AdminWithdrawalFilter.PENDING,
              onClick = { onSelectFilter(AdminWithdrawalFilter.PENDING) },
              tag = "admin_withdraw_filter_pending",
            )
          }
          item {
            WithdrawFilterChip(
              label = stringResource(R.string.status_approved),
              selected = uiState.filter == AdminWithdrawalFilter.APPROVED,
              onClick = { onSelectFilter(AdminWithdrawalFilter.APPROVED) },
              tag = "admin_withdraw_filter_approved",
            )
          }
          item {
            WithdrawFilterChip(
              label = stringResource(R.string.status_rejected),
              selected = uiState.filter == AdminWithdrawalFilter.REJECTED,
              onClick = { onSelectFilter(AdminWithdrawalFilter.REJECTED) },
              tag = "admin_withdraw_filter_rejected",
            )
          }
        }
      }

      val requests = uiState.filteredRequests
      if (requests.isEmpty()) {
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
                imageVector = Icons.Filled.AccountBalanceWallet,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.admin_withdraw_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.admin_withdraw_empty_sub),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(requests, key = { it.id }) { request ->
          AdminWithdrawalCard(
            request = request,
            onApprove = { onReviewAction(request, WithdrawalStatus.APPROVED) },
            onReject = { onReviewAction(request, WithdrawalStatus.REJECTED) },
            onMarkPending = { onReviewAction(request, WithdrawalStatus.PENDING) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }
}

@Composable
private fun WithdrawStatPill(
  label: String,
  value: String,
  highlightAmber: Boolean = false,
  highlightError: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    when {
      highlightAmber -> CoinGoldContainer
      highlightError -> MaterialTheme.colorScheme.errorContainer
      else -> MaterialTheme.colorScheme.surface
    }
  val textColor =
    when {
      highlightAmber -> WarningAmber
      highlightError -> MaterialTheme.colorScheme.error
      else -> MaterialTheme.colorScheme.onSurface
    }
  val borderColor =
    when {
      highlightAmber -> CoinGold.copy(alpha = 0.45f)
      highlightError -> MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
      else -> MaterialTheme.colorScheme.outlineVariant
    }

  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = bgColor),
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = textColor,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (highlightAmber || highlightError) textColor else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun WithdrawFilterChip(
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
private fun AdminWithdrawalCard(
  request: WithdrawalRequest,
  onApprove: () -> Unit,
  onReject: () -> Unit,
  onMarkPending: () -> Unit,
) {
  val isBkash = request.paymentMethod == "বিকাশ"
  val methodColor = if (isBkash) BkashPink else NagadOrange
  val methodTint = if (isBkash) BkashPinkTint else NagadOrangeTint

  Card(
    modifier = Modifier.fillMaxWidth().testTag("admin_withdrawal_card_${request.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          WithdrawalStatusPill(status = request.status)
          DemoOnlyBadge()
          Surface(
            shape = RoundedCornerShape(50),
            color = methodTint,
          ) {
            Text(
              text = request.paymentMethod,
              style = MaterialTheme.typography.labelSmall,
              color = methodColor,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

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
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = request.userDisplayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = request.userEmail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "৳${FormatUtils.formatBdt(request.amountBdt)}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${request.coinsRequested} Coins",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
              text =
                stringResource(
                  R.string.withdraw_demo_number_format,
                  request.demoNumber,
                ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Medium,
            )
            Text(
              text = FormatUtils.formatTimestamp(request.createdAtMillis),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (request.adminNote.isNotBlank()) {
          Text(
            text = stringResource(R.string.admin_note_prefix, request.adminNote),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (request.status != WithdrawalStatus.APPROVED) {
          Button(
            onClick = onApprove,
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("admin_approve_withdraw_${request.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.admin_action_approve),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }

        if (request.status != WithdrawalStatus.REJECTED) {
          OutlinedButton(
            onClick = onReject,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
            colors =
              ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("admin_reject_withdraw_${request.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Cancel,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.admin_action_reject),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }

        if (request.status != WithdrawalStatus.PENDING) {
          TextButton(
            onClick = onMarkPending,
            modifier =
              Modifier.heightIn(min = 48.dp)
                .testTag("admin_pending_withdraw_${request.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.status_pending),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun WithdrawalReviewDialog(
  dialogState: WithdrawalReviewDialogState,
  onNoteChanged: (String) -> Unit,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val statusLabel = WithdrawalStatus.labelBn(dialogState.targetStatus)
  val isReject = dialogState.targetStatus == WithdrawalStatus.REJECTED

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        text = stringResource(R.string.admin_review_dialog_title, statusLabel),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text =
            stringResource(
              R.string.admin_review_dialog_body,
              dialogState.request.userDisplayName,
              dialogState.request.paymentMethod,
              dialogState.request.demoNumber,
              FormatUtils.formatBdt(dialogState.request.amountBdt),
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = dialogState.adminNote,
          onValueChange = onNoteChanged,
          label = { Text(stringResource(R.string.admin_review_note_label)) },
          placeholder = { Text(stringResource(R.string.admin_review_note_hint)) },
          minLines = 2,
          maxLines = 3,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("admin_review_note_input"),
        )
        DemoNoticeBanner(text = stringResource(R.string.admin_withdraw_demo_notice))
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        enabled = !dialogState.isSaving,
        colors =
          ButtonDefaults.buttonColors(
            containerColor =
              if (isReject) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary
          ),
        modifier = Modifier.heightIn(min = 48.dp).testTag("admin_review_confirm_button"),
      ) {
        Text(text = stringResource(R.string.admin_review_confirm_btn))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.btn_cancel))
      }
    },
  )
}
