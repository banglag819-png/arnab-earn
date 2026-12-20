package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.ArnabEarnUiState
import com.example.ui.FormatUtils
import com.example.ui.PaymentMethod
import com.example.data.WithdrawalRequest
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.DemoOnlyBadge
import com.example.ui.components.GoalProgressCard
import com.example.ui.components.WithdrawalStatusPill
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkTint
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeTint
import com.example.ui.theme.PureWhite

@Composable
fun WalletScreen(
  uiState: ArnabEarnUiState,
  onSelectMethod: (PaymentMethod) -> Unit,
  onPhoneChanged: (String) -> Unit,
  onSubmitWithdraw: () -> Unit,
  onFillDemoNumber: () -> Unit = {},
  onSignOutClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Premium Emerald Wallet Balance Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("wallet_balance_card"),
          shape = RoundedCornerShape(24.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(192.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_wallet_banner_1797674669394),
              contentDescription = stringResource(R.string.cd_wallet_banner),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.horizontalGradient(
                      colors =
                        listOf(
                          EmeraldDeep.copy(alpha = 0.85f),
                          EmeraldDeep.copy(alpha = 0.45f),
                          Color.Transparent,
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(20.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = CoinGoldContainer,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = stringResource(R.string.wallet_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(50),
                  color = PureWhite.copy(alpha = 0.2f),
                ) {
                  Text(
                    text = stringResource(R.string.demo_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                  )
                }
              }

              Column {
                Text(
                  text = stringResource(R.string.demo_balance_label),
                  style = MaterialTheme.typography.labelLarge,
                  color = PureWhite.copy(alpha = 0.82f),
                )
                Text(
                  text = "৳${FormatUtils.formatBdt(uiState.balanceBdt)}",
                  style = MaterialTheme.typography.displayMedium,
                  color = PureWhite,
                  modifier = Modifier.testTag("wallet_balance_text"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text =
                    "${uiState.totalPoints} Coins  •  ${stringResource(R.string.wallet_threshold_info)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = PureWhite.copy(alpha = 0.9f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Goal progress toward 1000 Coins / 100 BDT
      item {
        GoalProgressCard(
          currentCoins = uiState.totalPoints,
          balanceBdt = uiState.balanceBdt,
          goalProgress = uiState.goalProgress,
          remainingCoins = uiState.remainingCoins,
          remainingBdt = uiState.remainingBdt,
        )
      }

      // Exact conversion rate reference card
      item {
        ConversionRateCard()
      }

      // Mini stats strip
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          WalletMiniStat(
            label = stringResource(R.string.wallet_stats_earned),
            value = "${uiState.totalPoints}",
            modifier = Modifier.weight(1f),
          )
          WalletMiniStat(
            label = stringResource(R.string.wallet_stats_requests),
            value = "${uiState.withdrawRequestCount}",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Signed-in Account Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("wallet_account_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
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
                text = uiState.accountName.ifBlank { stringResource(R.string.account_card_title) },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (uiState.accountEmail.isNotBlank()) {
                Text(
                  text = uiState.accountEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            TextButton(
              onClick = onSignOutClick,
              modifier = Modifier.testTag("wallet_sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.btn_sign_out),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      // Withdraw Request Form Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.payment_method_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              DemoOnlyBadge()
            }
            Spacer(modifier = Modifier.height(10.dp))
            DemoNoticeBanner(text = stringResource(R.string.withdraw_demo_input_warning))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              PaymentMethodPill(
                label = stringResource(R.string.method_bkash),
                isSelected = uiState.selectedPaymentMethod == PaymentMethod.BKASH,
                accentColor = BkashPink,
                tintColor = BkashPinkTint,
                onClick = { onSelectMethod(PaymentMethod.BKASH) },
                modifier = Modifier.weight(1f).testTag("method_bkash_chip"),
              )
              PaymentMethodPill(
                label = stringResource(R.string.method_nagad),
                isSelected = uiState.selectedPaymentMethod == PaymentMethod.NAGAD,
                accentColor = NagadOrange,
                tintColor = NagadOrangeTint,
                onClick = { onSelectMethod(PaymentMethod.NAGAD) },
                modifier = Modifier.weight(1f).testTag("method_nagad_chip"),
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
              value = uiState.phoneNumberInput,
              onValueChange = onPhoneChanged,
              label = { Text(stringResource(R.string.phone_input_label)) },
              placeholder = { Text(stringResource(R.string.phone_input_placeholder)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.PhoneAndroid,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              isError = uiState.phoneError != null,
              supportingText = {
                if (uiState.phoneError != null) {
                  Text(text = uiState.phoneError)
                }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.primary,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
              modifier = Modifier.fillMaxWidth().testTag("phone_number_input"),
            )

            TextButton(
              onClick = onFillDemoNumber,
              modifier = Modifier.testTag("fill_demo_number_button"),
            ) {
              Text(
                text = stringResource(R.string.btn_use_demo_number),
                style = MaterialTheme.typography.labelMedium,
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
              onClick = onSubmitWithdraw,
              enabled = !uiState.isSubmittingWithdraw,
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("withdraw_request_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
              if (uiState.isSubmittingWithdraw) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Icon(
                  imageVector = Icons.Filled.Send,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_withdraw_request),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }

            AnimatedVisibility(visible = uiState.withdrawResultMessage != null) {
              Column {
                Spacer(modifier = Modifier.height(12.dp))
                DemoNoticeBanner(
                  text =
                    uiState.withdrawResultMessage
                      ?: stringResource(R.string.msg_withdraw_demo_notice),
                  modifier = Modifier.testTag("withdraw_result_banner"),
                )
              }
            }
          }
        }
      }

      // User's Own Withdrawal Request History (DEMO ONLY)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.withdraw_history_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          DemoOnlyBadge()
        }
      }

      if (uiState.withdrawalRequests.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("withdraw_history_empty_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = stringResource(R.string.withdraw_history_empty),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth().padding(18.dp),
            )
          }
        }
      } else {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            uiState.withdrawalRequests.forEach { request ->
              UserWithdrawalHistoryCard(request = request)
            }
          }
        }
      }

      // Transparency Disclaimer Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp).padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(R.string.wallet_disclaimer_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.wallet_disclaimer_body),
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
private fun WalletMiniStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun PaymentMethodPill(
  label: String,
  isSelected: Boolean,
  accentColor: Color,
  tintColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.height(52.dp),
    shape = RoundedCornerShape(14.dp),
    color = if (isSelected) tintColor else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier.size(12.dp).clip(CircleShape).background(accentColor),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      if (isSelected) {
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun ConversionRateCard() {
  val tiers =
    listOf(
      "2 Coins" to "৳0.20",
      "20 Coins" to "৳2.00",
      "100 Coins" to "৳10.00",
      "500 Coins" to "৳50.00",
      "1000 Coins" to "৳100.00",
    )
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.conversion_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.rate_info),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        tiers.forEach { (coins, bdt) ->
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = coins.removeSuffix(" Coins"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
              Text(
                text = bdt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      Text(
        text = stringResource(R.string.video_goal_info),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun UserWithdrawalHistoryCard(request: WithdrawalRequest) {
  val isBkash = request.paymentMethod == "বিকাশ"
  val methodColor = if (isBkash) BkashPink else NagadOrange
  val methodTint = if (isBkash) BkashPinkTint else NagadOrangeTint

  Card(
    modifier = Modifier.fillMaxWidth().testTag("user_withdrawal_card_${request.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        WithdrawalStatusPill(status = request.status)
        Surface(shape = RoundedCornerShape(50), color = methodTint) {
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.withdraw_demo_number_format, request.demoNumber),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = FormatUtils.formatTimestamp(request.createdAtMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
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

      if (request.adminNote.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.admin_note_prefix, request.adminNote),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          )
        }
      }
    }
  }
}

