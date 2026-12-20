package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SupportCategory
import com.example.data.SupportStatus
import com.example.data.SupportTicket
import com.example.ui.FormatUtils
import com.example.ui.SupportUiState
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.WarningAmber

private data class FaqItem(
  val id: Int,
  val question: String,
  val answer: String,
)

private val defaultFaqs =
  listOf(
    FaqItem(
      id = 0,
      question = "Arnab Earn-এর ডেমো কয়েনের হিসাব কীভাবে কাজ করে?",
      answer =
        "এখানে ১০০০ ডেমো কয়েন = ১০০.০০ টাকা (DEMO ONLY)। প্রতিটি প্রকাশিত ভিডিও সম্পূর্ণ করে একবার +2 ডেমো কয়েন (৳0.20) সংগ্রহ করা যায়। এটি শুধু প্রদর্শনের জন্য, আসল টাকা নয়।",
    ),
    FaqItem(
      id = 1,
      question = "আমি কি আসল টাকা বিকাশ বা নগদে উত্তোলন করতে পারবো?",
      answer =
        "না। এই অ্যাপের সব ব্যালেন্স, কয়েন এবং উত্তোলনের আবেদন শুধুমাত্র DEMO ONLY। আসল টাকা পাঠানো বা গ্রহণ করা হয় না। ওয়ালেট পেজে কখনো আসল পেমেন্ট নম্বর দেবেন না।",
    ),
    FaqItem(
      id = 2,
      question = "একই ভিডিও থেকে বারবার কয়েন নেওয়া যাবে কি?",
      answer =
        "না। প্রতিটি প্রকাশিত ভিডিওর জন্য শুধুমাত্র একবার +2 ডেমো কয়েন সংগ্রহ করা যায়। ডুপ্লিকেট রিওয়ার্ড প্রতিরোধে প্রতিটি ক্লেইম নিরাপদে সংরক্ষিত থাকে।",
    ),
    FaqItem(
      id = 3,
      question = "স্পনসরড কনটেন্ট দেখলে কি কয়েন পাওয়া যায়?",
      answer =
        "না। স্পনসরড কনটেন্ট বা বিজ্ঞাপন দেখার জন্য কোনো ডেমো কয়েন দেওয়া হয় না। স্পনসরড অংশটি আলাদাভাবে চিহ্নিত করা থাকে।",
    ),
    FaqItem(
      id = 4,
      question = "আমার অ্যাকাউন্ট ও ওয়ালেট কি নিরাপদ?",
      answer =
        "হ্যাঁ। প্রতিটি অ্যাকাউন্ট Google Sign-In দিয়ে সুরক্ষিত এবং প্রত্যেকের ডেমো ওয়ালেট, ইতিহাস, উত্তোলনের আবেদন ও সাপোর্ট বার্তা আলাদাভাবে সংরক্ষিত থাকে — অন্য কোনো ব্যবহারকারী তা দেখতে পারে না।",
    ),
    FaqItem(
      id = 5,
      question = "আমার প্রোফাইল নাম কীভাবে পরিবর্তন করবো?",
      answer =
        "প্রোফাইল পেজে গিয়ে 'প্রোফাইল সম্পাদনা' বাটনে ট্যাপ করে তোমার নাম এবং ছোট পরিচিতি আপডেট করতে পারো। নিরাপত্তার জন্য ইমেইল ঠিকানা পরিবর্তনযোগ্য নয়।",
    ),
  )

@Composable
fun SupportScreen(
  uiState: SupportUiState,
  userDisplayName: String,
  userEmail: String,
  onBack: () -> Unit,
  onToggleFaq: (Int) -> Unit,
  onSelectCategory: (String) -> Unit,
  onSubjectChanged: (String) -> Unit,
  onMessageChanged: (String) -> Unit,
  onSubmitTicket: (userDisplayName: String, userEmail: String) -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  Box(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Back button row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("support_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.support_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Hero banner
      item {
        val gradient =
          Brush.linearGradient(colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldBright))
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().background(gradient).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(52.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.SupportAgent,
                contentDescription = null,
                tint = CoinGoldContainer,
                modifier = Modifier.size(28.dp),
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.support_hero_title),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.support_hero_sub),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }
      }

      // Demo privacy banner
      item {
        DemoNoticeBanner(text = stringResource(R.string.support_demo_notice))
      }

      // FAQ Header
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Quiz,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.support_faq_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // FAQ Accordion Items
      items(defaultFaqs, key = { it.id }) { faq ->
        val expanded = faq.id in uiState.expandedFaqIds
        FaqAccordionCard(
          faq = faq,
          expanded = expanded,
          onToggle = { onToggleFaq(faq.id) },
        )
      }

      // Contact Support Form
      item {
        ContactSupportCard(
          uiState = uiState,
          onSelectCategory = onSelectCategory,
          onSubjectChanged = onSubjectChanged,
          onMessageChanged = onMessageChanged,
          onSubmit = { onSubmitTicket(userDisplayName, userEmail) },
          onClearFeedback = onClearFeedback,
        )
      }

      // My Submitted Tickets
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Forum,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.support_tickets_title, uiState.tickets.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      if (uiState.loadErrorMessage != null) {
        item {
          Text(
            text = uiState.loadErrorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }

      if (uiState.tickets.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Text(
              text = stringResource(R.string.support_tickets_empty),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(uiState.tickets, key = { it.id }) { ticket ->
          SupportTicketCard(ticket = ticket)
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }
}

@Composable
private fun FaqAccordionCard(
  faq: FaqItem,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "faq_arrow")

  Card(
    onClick = onToggle,
    modifier = Modifier.fillMaxWidth().testTag("faq_item_${faq.id}"),
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (expanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = faq.question,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Filled.ExpandMore,
          contentDescription = stringResource(R.string.cd_expand_faq),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp).rotate(rotation),
        )
      }
      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(),
        exit = shrinkVertically(),
      ) {
        Column {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = faq.answer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ContactSupportCard(
  uiState: SupportUiState,
  onSelectCategory: (String) -> Unit,
  onSubjectChanged: (String) -> Unit,
  onMessageChanged: (String) -> Unit,
  onSubmit: () -> Unit,
  onClearFeedback: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.support_form_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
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

      Text(
        text = stringResource(R.string.support_category_label),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SupportCategory.ALL.forEach { category ->
          val selected = uiState.selectedCategory == category
          FilterChip(
            selected = selected,
            onClick = { onSelectCategory(category) },
            label = { Text(text = SupportCategory.labelBn(category)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("support_cat_${category.lowercase()}"),
          )
        }
      }

      OutlinedTextField(
        value = uiState.subjectInput,
        onValueChange = onSubjectChanged,
        label = { Text(stringResource(R.string.support_subject_label)) },
        placeholder = { Text(stringResource(R.string.support_subject_hint)) },
        singleLine = true,
        isError = uiState.subjectError != null,
        supportingText = {
          Text(uiState.subjectError ?: "${uiState.subjectInput.length} / 120")
        },
        modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
      )

      OutlinedTextField(
        value = uiState.messageInput,
        onValueChange = onMessageChanged,
        label = { Text(stringResource(R.string.support_message_label)) },
        placeholder = { Text(stringResource(R.string.support_message_hint)) },
        minLines = 3,
        maxLines = 6,
        isError = uiState.messageError != null,
        supportingText = {
          Text(uiState.messageError ?: "${uiState.messageInput.length} / 1500")
        },
        modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
      )

      uiState.submitSuccessMessage?.let { success ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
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
              text = success,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onClearFeedback) {
              Text(stringResource(R.string.btn_ok))
            }
          }
        }
      }

      uiState.submitErrorMessage?.let { err ->
        Text(
          text = err,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Button(
        onClick = onSubmit,
        enabled = !uiState.isSubmitting,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("support_submit_button"),
      ) {
        if (uiState.isSubmitting) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.support_submitting))
        } else {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.support_btn_submit),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun SupportTicketCard(ticket: SupportTicket) {
  val statusBg =
    when (ticket.status) {
      SupportStatus.RESOLVED -> MaterialTheme.colorScheme.primaryContainer
      SupportStatus.IN_PROGRESS -> CoinGoldContainer
      else -> MaterialTheme.colorScheme.surfaceVariant
    }
  val statusText =
    when (ticket.status) {
      SupportStatus.RESOLVED -> MaterialTheme.colorScheme.primary
      SupportStatus.IN_PROGRESS -> WarningAmber
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = SupportCategory.labelBn(ticket.category),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
        Surface(shape = RoundedCornerShape(50), color = statusBg) {
          Text(
            text = SupportStatus.labelBn(ticket.status),
            style = MaterialTheme.typography.labelSmall,
            color = statusText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }

      Text(
        text = ticket.subject,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = ticket.message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = FormatUtils.formatTimestamp(ticket.createdAtMillis),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
      )

      if (ticket.adminReply.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ) {
          Text(
            text = stringResource(R.string.support_admin_reply_prefix, ticket.adminReply),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth().padding(10.dp),
          )
        }
      }
    }
  }
}
