package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.ui.ArnabEarnUiState
import com.example.ui.FormatUtils
import com.example.ui.UrlValidationResult
import com.example.ui.VideoUrlValidator
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.WarningAmber

@Composable
fun ProfileScreen(
  uiState: ArnabEarnUiState,
  isAdmin: Boolean,
  onSaveProfile: (name: String, bio: String) -> Unit,
  onClearFeedback: () -> Unit,
  onOpenSupport: () -> Unit,
  onSignOutClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditDialog by rememberSaveable { mutableStateOf(false) }
  var pendingSaveClose by rememberSaveable { mutableStateOf(false) }
  var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(
    uiState.isSavingProfile,
    uiState.profileFeedbackMessage,
    uiState.profileErrorMessage,
  ) {
    if (pendingSaveClose && !uiState.isSavingProfile) {
      if (uiState.profileFeedbackMessage != null) {
        pendingSaveClose = false
        showEditDialog = false
      } else if (uiState.profileErrorMessage != null) {
        pendingSaveClose = false
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Profile Card
      item {
        ProfileHeroCard(
          name = uiState.accountName,
          email = uiState.accountEmail,
          bio = uiState.accountBio,
          photoUrl = uiState.accountPhotoUrl,
          createdAtMillis = uiState.accountCreatedAtMillis,
          isAdmin = isAdmin,
          onEditClick = {
            onClearFeedback()
            showEditDialog = true
          },
        )
      }

      // Feedback banner after saving profile
      uiState.profileFeedbackMessage?.let { message ->
        item {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("profile_success_banner"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
              )
              TextButton(onClick = onClearFeedback) {
                Text(text = stringResource(R.string.btn_ok))
              }
            }
          }
        }
      }

      // Error banner if saving profile fails
      uiState.profileErrorMessage?.let { errorText ->
        item {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("profile_error_banner"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
              )
              TextButton(onClick = onClearFeedback) {
                Text(text = stringResource(R.string.btn_ok))
              }
            }
          }
        }
      }

      // Demo Stats Summary
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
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
                text = stringResource(R.string.profile_stats_demo_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
              )
              Surface(shape = RoundedCornerShape(50), color = CoinGoldContainer) {
                Text(
                  text = stringResource(R.string.demo_only_badge),
                  style = MaterialTheme.typography.labelSmall,
                  color = WarningAmber,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ProfileStatChip(
                icon = Icons.Filled.MonetizationOn,
                value = "${uiState.totalPoints}",
                label = stringResource(R.string.profile_stat_coins),
                modifier = Modifier.weight(1f),
              )
              ProfileStatChip(
                icon = Icons.Filled.PlayCircle,
                value = "${uiState.videoCount}",
                label = stringResource(R.string.profile_stat_videos),
                modifier = Modifier.weight(1f),
              )
              ProfileStatChip(
                icon = Icons.Filled.ReceiptLong,
                value = "${uiState.withdrawRequestCount}",
                label = stringResource(R.string.profile_stat_withdraws),
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Account Info Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.profile_details_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
              )
              TextButton(
                onClick = {
                  onClearFeedback()
                  showEditDialog = true
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("profile_inline_edit_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Edit,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.profile_edit_btn))
              }
            }

            ProfileInfoRow(
              icon = Icons.Filled.Person,
              label = stringResource(R.string.profile_field_name),
              value = uiState.accountName.ifBlank { "—" },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ProfileInfoRow(
              icon = Icons.Filled.Email,
              label = stringResource(R.string.profile_field_email),
              value = uiState.accountEmail.ifBlank { "—" },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ProfileInfoRow(
              icon = Icons.Filled.CalendarMonth,
              label = stringResource(R.string.profile_member_since, "").trim().removeSuffix(":"),
              value = FormatUtils.formatDate(uiState.accountCreatedAtMillis),
            )
          }
        }
      }

      // Support & Legal Navigation Rows
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            ProfileMenuRow(
              icon = Icons.AutoMirrored.Filled.HelpOutline,
              title = stringResource(R.string.profile_menu_support_title),
              subtitle = stringResource(R.string.profile_menu_support_sub),
              onClick = onOpenSupport,
              tag = "profile_open_support_row",
            )
            HorizontalDivider(
              modifier = Modifier.padding(horizontal = 16.dp),
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            )
            ProfileMenuRow(
              icon = Icons.Filled.Policy,
              title = stringResource(R.string.profile_menu_privacy_title),
              subtitle = stringResource(R.string.profile_menu_privacy_sub),
              onClick = { showPrivacyDialog = true },
              tag = "profile_open_privacy_row",
            )
          }
        }
      }

      // App Info Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.profile_app_info_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text =
                  stringResource(
                    R.string.profile_app_version_format,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = stringResource(R.string.profile_app_platform),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      // Demo disclaimer banner
      item {
        DemoNoticeBanner(text = stringResource(R.string.profile_demo_notice))
      }

      // Sign Out action
      item {
        OutlinedButton(
          onClick = onSignOutClick,
          modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("profile_sign_out_button"),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.btn_sign_out),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      item { Spacer(modifier = Modifier.height(8.dp)) }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      currentName = uiState.accountName,
      currentBio = uiState.accountBio,
      email = uiState.accountEmail,
      googleDisplayName = uiState.googleDisplayName,
      isSaving = uiState.isSavingProfile,
      errorMessage = uiState.profileErrorMessage,
      onSave = { name, bio ->
        pendingSaveClose = true
        onSaveProfile(name, bio)
      },
      onDismiss = {
        pendingSaveClose = false
        onClearFeedback()
        showEditDialog = false
      },
    )
  }

  if (showPrivacyDialog) {
    PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
  }
}

@Composable
private fun ProfileHeroCard(
  name: String,
  email: String,
  bio: String,
  photoUrl: String,
  createdAtMillis: Long,
  isAdmin: Boolean,
  onEditClick: () -> Unit,
) {
  val initials =
    name
      .trim()
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .map { it.first().uppercaseChar() }
      .joinToString("")
      .ifBlank { "A" }

  val gradient =
    Brush.linearGradient(colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(gradient)
          .drawBehind {
            drawCircle(
              color = Color.White.copy(alpha = 0.08f),
              radius = size.minDimension * 0.55f,
              center = Offset(size.width * 0.92f, size.height * 0.1f),
            )
            drawCircle(
              color = CoinGoldContainer.copy(alpha = 0.09f),
              radius = size.minDimension * 0.35f,
              center = Offset(size.width * 0.1f, size.height * 0.95f),
            )
          }
          .padding(20.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Avatar
          Box(
            modifier =
              Modifier.size(72.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            val safeAvatarUrl =
              remember(photoUrl) {
                if (
                  photoUrl.startsWith("https://") &&
                    VideoUrlValidator.validateExternalUrl(photoUrl, allowBlank = false)
                      is UrlValidationResult.Valid
                ) {
                  photoUrl
                } else {
                  ""
                }
              }
            if (safeAvatarUrl.isNotEmpty()) {
              AsyncImage(
                model = safeAvatarUrl,
                contentDescription = stringResource(R.string.cd_profile_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            } else {
              Text(
                text = initials,
                style = MaterialTheme.typography.headlineSmall,
                color = CoinGoldContainer,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = name.ifBlank { "Arnab User" },
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = email.ifBlank { "—" },
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.88f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.2f),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector =
                      if (isAdmin) Icons.Filled.AdminPanelSettings else Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = CoinGoldContainer,
                    modifier = Modifier.size(13.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text =
                      stringResource(
                        if (isAdmin) R.string.profile_admin_badge
                        else R.string.profile_verified_badge
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = bio.ifBlank { stringResource(R.string.profile_bio_empty) },
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = if (bio.isBlank()) 0.72f else 0.94f),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.CalendarMonth,
              contentDescription = null,
              tint = CoinGoldContainer,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text =
                stringResource(
                  R.string.profile_member_since,
                  FormatUtils.formatDate(createdAtMillis),
                ),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.92f),
            )
          }

          Surface(
            onClick = onEditClick,
            modifier = Modifier.heightIn(min = 48.dp).testTag("profile_hero_edit_button"),
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = stringResource(R.string.cd_edit_profile),
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.profile_edit_btn),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatChip(
  icon: ImageVector,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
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
private fun ProfileInfoRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(19.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag(tag),
    color = Color.Transparent,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EditProfileDialog(
  currentName: String,
  currentBio: String,
  email: String,
  googleDisplayName: String,
  isSaving: Boolean,
  errorMessage: String?,
  onSave: (name: String, bio: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var nameInput by rememberSaveable(currentName) { mutableStateOf(currentName) }
  var bioInput by rememberSaveable(currentBio) { mutableStateOf(currentBio) }
  var localError by rememberSaveable { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.profile_edit_dialog_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )

        OutlinedTextField(
          value = nameInput,
          onValueChange = {
            nameInput = it.take(120)
            localError = null
          },
          label = { Text(stringResource(R.string.profile_field_name)) },
          placeholder = { Text(stringResource(R.string.profile_field_name_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
          supportingText = { Text("${nameInput.length} / 120") },
        )

        if (googleDisplayName.isNotBlank() && nameInput.trim() != googleDisplayName.trim()) {
          TextButton(
            onClick = {
              nameInput = googleDisplayName.trim()
              localError = null
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("restore_google_name_button"),
          ) {
            Text(text = stringResource(R.string.profile_btn_restore_google_name))
          }
        }

        OutlinedTextField(
          value = bioInput,
          onValueChange = {
            bioInput = it.take(160)
            localError = null
          },
          label = { Text(stringResource(R.string.profile_field_bio)) },
          placeholder = { Text(stringResource(R.string.profile_field_bio_hint)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input"),
          supportingText = { Text("${bioInput.length} / 160") },
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = stringResource(R.string.profile_email_protected_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        val shownError = localError ?: errorMessage
        if (!shownError.isNullOrBlank()) {
          Text(
            text = shownError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onDismiss,
            enabled = !isSaving,
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Text(text = stringResource(R.string.btn_cancel))
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val trimmedName = nameInput.trim()
              if (trimmedName.isEmpty()) {
                localError = "প্রোফাইল নাম খালি রাখা যাবে না।"
              } else {
                onSave(trimmedName, bioInput.trim())
              }
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.heightIn(min = 48.dp).testTag("edit_profile_save_button"),
          ) {
            if (isSaving) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.profile_saving))
            } else {
              Text(stringResource(R.string.profile_btn_save))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Filled.Policy,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = { Text(text = stringResource(R.string.privacy_title)) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PrivacyPolicySection(
          title = stringResource(R.string.privacy_section_demo_title),
          body = stringResource(R.string.privacy_section_demo_body),
        )
        PrivacyPolicySection(
          title = stringResource(R.string.privacy_section_data_title),
          body = stringResource(R.string.privacy_section_data_body),
        )
        PrivacyPolicySection(
          title = stringResource(R.string.privacy_section_video_title),
          body = stringResource(R.string.privacy_section_video_body),
        )
        PrivacyPolicySection(
          title = stringResource(R.string.privacy_section_support_title),
          body = stringResource(R.string.privacy_section_support_body),
        )
        Text(
          text =
            stringResource(
              R.string.privacy_version_note,
              BuildConfig.VERSION_NAME,
              BuildConfig.VERSION_CODE,
            ),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("privacy_dialog_close_button"),
      ) {
        Text(text = stringResource(R.string.privacy_close))
      }
    },
    shape = RoundedCornerShape(24.dp),
  )
}

@Composable
private fun PrivacyPolicySection(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
