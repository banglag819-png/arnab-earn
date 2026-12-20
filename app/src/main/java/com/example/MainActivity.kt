package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FirestoreAdminRepository
import com.example.data.FirestoreSupportRepository
import com.example.data.FirestoreUserRepository
import com.example.data.FirestoreVideoRepository
import com.example.data.FirestoreWithdrawalRepository
import com.example.ui.AdminDashboardUiState
import com.example.ui.AdminDashboardViewModel
import com.example.ui.AppTab
import com.example.ui.ArnabEarnUiState
import com.example.ui.ArnabEarnViewModel
import com.example.ui.FormatUtils
import com.example.ui.SupportUiState
import com.example.ui.SupportViewModel
import com.example.ui.VideoManagementUiState
import com.example.ui.VideoManagementViewModel
import com.example.ui.VideoUrlValidator
import com.example.ui.WithdrawalAdminUiState
import com.example.ui.WithdrawalManagementViewModel
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.isBootstrappedAdmin
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutUser
import com.example.ui.components.ArnabTopBar
import com.example.ui.components.VideoPreviewDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminVideosScreen
import com.example.ui.screens.AdminWithdrawalsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.VideoEditorDialog
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawalReviewDialog
import com.example.ui.theme.ArnabEarnTheme
import com.example.ui.theme.CoinGoldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.WarningAmber
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AdminSubTab {
  DASHBOARD,
  VIDEOS,
  WITHDRAWALS,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(EmeraldPrimary.toArgb()),
      navigationBarStyle =
        SystemBarStyle.auto(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
    )
    setContent {
      ArnabEarnTheme {
        AuthGateRoot()
      }
    }
  }
}

@Composable
private fun AuthGateRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val auth = remember { Firebase.auth }

  var showSplash by rememberSaveable { mutableStateOf(true) }
  var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
  var isAuthLoading by remember { mutableStateOf(false) }
  var authError by remember { mutableStateOf<String?>(null) }

  DisposableEffect(auth) {
    val listener =
      FirebaseAuth.AuthStateListener { firebaseAuth ->
        currentUser = firebaseAuth.currentUser
      }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (auth.currentUser == null) {
      attemptAutoSignIn(context)
    }
  }

  LaunchedEffect(Unit) {
    if (showSplash) {
      delay(1400L)
      showSplash = false
    }
  }

  val gateKey =
    when {
      showSplash -> "splash"
      currentUser == null -> "auth"
      else -> "app_${currentUser?.uid}"
    }

  Crossfade(targetState = gateKey, label = "root_gate") { stage ->
    if (stage == "splash") {
      SplashScreen()
      return@Crossfade
    }
    val signedInUser = currentUser
    if (signedInUser == null) {
      val genericError = stringResource(R.string.auth_error_generic)
      val cancelError = stringResource(R.string.auth_error_cancelled)
      AuthScreen(
        isLoading = isAuthLoading,
        errorMessage = authError,
        onGoogleSignInClick = {
          if (isAuthLoading) return@AuthScreen
          isAuthLoading = true
          authError = null
          scope.launch {
            val result = onGoogleSignInClicked(context)
            isAuthLoading = false
            result.onFailure { throwable ->
              authError =
                if (throwable is GetCredentialCancellationException) cancelError
                else genericError
            }
          }
        },
      )
    } else {
    val uid = signedInUser.uid
    val databaseId = remember(context) { context.getString(R.string.firestore_database_id) }
    val firestore = remember(databaseId) { FirebaseFirestore.getInstance(databaseId) }

    key(uid) {
      val userRepository = remember(uid, firestore) { FirestoreUserRepository(firestore, uid) }
      val videoRepository = remember(uid, firestore) { FirestoreVideoRepository(firestore, uid) }
      val withdrawalRepository =
        remember(uid, firestore) { FirestoreWithdrawalRepository(firestore, uid) }
      val supportRepository =
        remember(uid, firestore) { FirestoreSupportRepository(firestore, uid) }
      val adminRepository = remember(firestore) { FirestoreAdminRepository(firestore) }
      var isDbAdmin by remember(uid) { mutableStateOf(false) }

      LaunchedEffect(uid) {
        isDbAdmin = userRepository.isAdminInDatabase()
      }

      val isAdmin = isBootstrappedAdmin(signedInUser) || isDbAdmin

      val earnViewModel: ArnabEarnViewModel =
        viewModel(
          key = "earn_$uid",
          factory =
            viewModelFactory {
              initializer {
                ArnabEarnViewModel(
                  userRepository = userRepository,
                  withdrawalRepository = withdrawalRepository,
                  displayName = signedInUser.displayName.orEmpty(),
                  email = signedInUser.email.orEmpty(),
                  photoUrl = signedInUser.photoUrl?.toString(),
                )
              }
            },
        )

      val videoViewModel: VideoManagementViewModel =
        viewModel(
          key = "video_${uid}_$isAdmin",
          factory =
            viewModelFactory {
              initializer {
                VideoManagementViewModel(
                  videoRepository = videoRepository,
                  userRepository = userRepository,
                  isAdmin = isAdmin,
                )
              }
            },
        )

      val withdrawalViewModel: WithdrawalManagementViewModel =
        viewModel(
          key = "withdraw_${uid}_$isAdmin",
          factory =
            viewModelFactory {
              initializer {
                WithdrawalManagementViewModel(
                  withdrawalRepository = withdrawalRepository,
                  isAdmin = isAdmin,
                )
              }
            },
        )

      val dashboardViewModel: AdminDashboardViewModel =
        viewModel(
          key = "dashboard_${uid}_$isAdmin",
          factory =
            viewModelFactory {
              initializer {
                AdminDashboardViewModel(
                  adminRepository = adminRepository,
                  videoRepository = videoRepository,
                  withdrawalRepository = withdrawalRepository,
                  isAdmin = isAdmin,
                )
              }
            },
        )

      val supportViewModel: SupportViewModel =
        viewModel(
          key = "support_$uid",
          factory =
            viewModelFactory {
              initializer {
                SupportViewModel(supportRepository = supportRepository)
              }
            },
        )

      ArnabEarnApp(
        earnViewModel = earnViewModel,
        videoViewModel = videoViewModel,
        withdrawalViewModel = withdrawalViewModel,
        dashboardViewModel = dashboardViewModel,
        supportViewModel = supportViewModel,
        isAdmin = isAdmin,
        onSignOutConfirmed = {
          scope.launch {
            signOutUser(context)
          }
        },
      )
    }
  }
  }
}

@Composable
private fun ArnabEarnApp(
  earnViewModel: ArnabEarnViewModel,
  videoViewModel: VideoManagementViewModel,
  withdrawalViewModel: WithdrawalManagementViewModel,
  dashboardViewModel: AdminDashboardViewModel,
  supportViewModel: SupportViewModel,
  isAdmin: Boolean,
  onSignOutConfirmed: () -> Unit,
) {
  val context = LocalContext.current
  val uiState by earnViewModel.uiState.collectAsStateWithLifecycle()
  val videoState by videoViewModel.uiState.collectAsStateWithLifecycle()
  val withdrawalAdminState by withdrawalViewModel.uiState.collectAsStateWithLifecycle()
  val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
  val supportState by supportViewModel.uiState.collectAsStateWithLifecycle()
  var currentTab by rememberSaveable { mutableStateOf(AppTab.EARN) }
  var adminSubTab by rememberSaveable { mutableStateOf(AdminSubTab.DASHBOARD) }
  var showSupportSubScreen by rememberSaveable { mutableStateOf(false) }
  var showSignOutDialog by rememberSaveable { mutableStateOf(false) }

  val visibleTabs =
    remember(isAdmin) {
      if (isAdmin) AppTab.entries else AppTab.entries.filter { it != AppTab.ADMIN }
    }

  LaunchedEffect(isAdmin) {
    if (!isAdmin && currentTab == AppTab.ADMIN) {
      currentTab = AppTab.EARN
    }
  }

  BackHandler(enabled = currentTab != AppTab.EARN) {
    currentTab = AppTab.EARN
  }

  val topBarTitle =
    when (currentTab) {
      AppTab.EARN -> stringResource(R.string.app_name)
      AppTab.WALLET -> stringResource(R.string.wallet_title)
      AppTab.HISTORY -> stringResource(R.string.history_title)
      AppTab.PROFILE ->
        if (showSupportSubScreen) stringResource(R.string.support_title)
        else stringResource(R.string.profile_title)
      AppTab.ADMIN ->
        when (adminSubTab) {
          AdminSubTab.DASHBOARD -> stringResource(R.string.dashboard_overview_title)
          AdminSubTab.VIDEOS -> stringResource(R.string.admin_title)
          AdminSubTab.WITHDRAWALS -> stringResource(R.string.admin_tab_withdrawals)
        }
    }

  val showResetButton =
    currentTab != AppTab.ADMIN && currentTab != AppTab.PROFILE && uiState.records.isNotEmpty()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    if (useNavRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding(),
        ) {
          visibleTabs.forEach { tab ->
            val selected = currentTab == tab
            NavigationRailItem(
              selected = selected,
              onClick = {
                currentTab = tab
                showSupportSubScreen = false
              },
              icon = { TabIcon(tab = tab, selected = selected) },
              label = { Text(tabLabel(tab), maxLines = 1, overflow = TextOverflow.Ellipsis) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
              modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
            )
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          ArnabTopBar(
            title = topBarTitle,
            showResetButton = showResetButton,
            onResetClick = { earnViewModel.showResetConfirmation() },
            onSignOutClick = { showSignOutDialog = true },
            modifier = Modifier.statusBarsPadding(),
          )
          Box(modifier = Modifier.weight(1f).navigationBarsPadding()) {
            TabContent(
              currentTab = currentTab,
              adminSubTab = adminSubTab,
              onSelectAdminSubTab = { adminSubTab = it },
              showSupportSubScreen = showSupportSubScreen,
              onToggleSupportSubScreen = { showSupportSubScreen = it },
              uiState = uiState,
              videoState = videoState,
              withdrawalAdminState = withdrawalAdminState,
              dashboardState = dashboardState,
              supportState = supportState,
              earnViewModel = earnViewModel,
              videoViewModel = videoViewModel,
              withdrawalViewModel = withdrawalViewModel,
              dashboardViewModel = dashboardViewModel,
              supportViewModel = supportViewModel,
              isAdmin = isAdmin,
              onSwitchTab = {
                currentTab = it
                showSupportSubScreen = false
              },
              onSignOutClick = { showSignOutDialog = true },
            )
          }
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          ArnabTopBar(
            title = topBarTitle,
            showResetButton = showResetButton,
            onResetClick = { earnViewModel.showResetConfirmation() },
            onSignOutClick = { showSignOutDialog = true },
          )
        },
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
          ) {
            visibleTabs.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = {
                  currentTab = tab
                  showSupportSubScreen = false
                },
                icon = { TabIcon(tab = tab, selected = selected) },
                label = { Text(tabLabel(tab), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag("nav_bar_${tab.name.lowercase()}"),
              )
            }
          }
        },
      ) { innerPadding ->
        TabContent(
          currentTab = currentTab,
          adminSubTab = adminSubTab,
          onSelectAdminSubTab = { adminSubTab = it },
          showSupportSubScreen = showSupportSubScreen,
          onToggleSupportSubScreen = { showSupportSubScreen = it },
          uiState = uiState,
          videoState = videoState,
          withdrawalAdminState = withdrawalAdminState,
          dashboardState = dashboardState,
          supportState = supportState,
          earnViewModel = earnViewModel,
          videoViewModel = videoViewModel,
          withdrawalViewModel = withdrawalViewModel,
          dashboardViewModel = dashboardViewModel,
          supportViewModel = supportViewModel,
          isAdmin = isAdmin,
          onSwitchTab = {
            currentTab = it
            showSupportSubScreen = false
          },
          onSignOutClick = { showSignOutDialog = true },
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }

  // Honest Demo Withdraw Confirmation Dialog
  uiState.withdrawDialogInfo?.let { info ->
    AlertDialog(
      onDismissRequest = { earnViewModel.dismissWithdrawDialog() },
      icon = {
        Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      title = { Text(text = stringResource(R.string.withdraw_dialog_title)) },
      text = {
        Text(
          text =
            stringResource(
              R.string.withdraw_dialog_body,
              info.method.displayNameBn,
              info.phoneNumber,
              FormatUtils.formatBdt(info.balanceBdt),
            )
        )
      },
      confirmButton = {
        TextButton(
          onClick = { earnViewModel.dismissWithdrawDialog() },
          modifier = Modifier.testTag("withdraw_dialog_ok_button"),
        ) {
          Text(text = stringResource(R.string.btn_ok))
        }
      },
      shape = RoundedCornerShape(24.dp),
    )
  }

  // Reset Demo Data Confirmation Dialog
  if (uiState.showResetDialog) {
    AlertDialog(
      onDismissRequest = { earnViewModel.dismissResetConfirmation() },
      title = { Text(text = stringResource(R.string.reset_dialog_title)) },
      text = { Text(text = stringResource(R.string.reset_dialog_body)) },
      confirmButton = {
        TextButton(
          onClick = { earnViewModel.confirmResetDemoData() },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text(
            text = stringResource(R.string.btn_confirm_reset),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { earnViewModel.dismissResetConfirmation() }) {
          Text(text = stringResource(R.string.btn_cancel))
        }
      },
      shape = RoundedCornerShape(24.dp),
    )
  }

  // Sign Out Confirmation Dialog
  if (showSignOutDialog) {
    AlertDialog(
      onDismissRequest = { showSignOutDialog = false },
      title = { Text(text = stringResource(R.string.sign_out_dialog_title)) },
      text = { Text(text = stringResource(R.string.sign_out_dialog_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutDialog = false
            onSignOutConfirmed()
          },
          modifier = Modifier.testTag("confirm_sign_out_button"),
        ) {
          Text(
            text = stringResource(R.string.btn_sign_out),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutDialog = false }) {
          Text(text = stringResource(R.string.btn_cancel))
        }
      },
      shape = RoundedCornerShape(24.dp),
    )
  }

  // Admin Video Add / Edit Form Dialog
  videoState.editorState?.let { editor ->
    VideoEditorDialog(
      editor = editor,
      onUpdate = { transform -> videoViewModel.updateEditor(transform) },
      onSave = { videoViewModel.saveEditorVideo() },
      onDismiss = { videoViewModel.dismissEditor() },
    )
  }

  // Admin Withdrawal Review Dialog
  withdrawalAdminState.reviewDialog?.let { reviewDialog ->
    WithdrawalReviewDialog(
      dialogState = reviewDialog,
      onNoteChanged = { withdrawalViewModel.updateReviewNote(it) },
      onConfirm = { withdrawalViewModel.confirmReview() },
      onDismiss = { withdrawalViewModel.dismissReviewDialog() },
    )
  }

  // Admin Delete Video Confirmation Dialog
  videoState.pendingDeleteVideo?.let { video ->
    AlertDialog(
      onDismissRequest = { videoViewModel.dismissDeleteDialog() },
      title = { Text(text = stringResource(R.string.admin_delete_title)) },
      text = { Text(text = stringResource(R.string.admin_delete_body, video.title)) },
      confirmButton = {
        TextButton(
          onClick = { videoViewModel.confirmDeleteVideo() },
          modifier = Modifier.testTag("admin_confirm_delete_button"),
        ) {
          Text(
            text = stringResource(R.string.admin_btn_delete),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { videoViewModel.dismissDeleteDialog() }) {
          Text(text = stringResource(R.string.btn_cancel))
        }
      },
      shape = RoundedCornerShape(24.dp),
    )
  }

  // Authorized External Video Preview & Safe Launcher Dialog
  videoState.previewVideo?.let { video ->
    VideoPreviewDialog(
      video = video,
      isRewardClaimed = video.id in videoState.claimedVideoIds,
      isClaimingReward = videoState.isClaimingLibraryReward,
      rewardFeedbackMessage = videoState.rewardFeedbackMessage,
      onOpenExternal = {
        val opened = VideoUrlValidator.openAuthorizedExternalUrl(context, video.videoUrl)
        videoViewModel.dismissPreview()
        if (!opened) {
          videoViewModel.showLaunchError()
        }
      },
      onClaimDemoReward = { videoViewModel.claimLibraryVideoDemoReward(video) },
      onDismiss = { videoViewModel.dismissPreview() },
    )
  }
}

@Composable
private fun TabContent(
  currentTab: AppTab,
  adminSubTab: AdminSubTab,
  onSelectAdminSubTab: (AdminSubTab) -> Unit,
  showSupportSubScreen: Boolean,
  onToggleSupportSubScreen: (Boolean) -> Unit,
  uiState: ArnabEarnUiState,
  videoState: VideoManagementUiState,
  withdrawalAdminState: WithdrawalAdminUiState,
  dashboardState: AdminDashboardUiState,
  supportState: SupportUiState,
  earnViewModel: ArnabEarnViewModel,
  videoViewModel: VideoManagementViewModel,
  withdrawalViewModel: WithdrawalManagementViewModel,
  dashboardViewModel: AdminDashboardViewModel,
  supportViewModel: SupportViewModel,
  isAdmin: Boolean,
  onSwitchTab: (AppTab) -> Unit,
  onSignOutClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Crossfade(
    targetState = currentTab,
    modifier = modifier.fillMaxSize(),
    label = "tab_crossfade",
  ) { tab ->
    when (tab) {
      AppTab.EARN ->
        EarnScreen(
          uiState = uiState,
          publishedVideos = videoState.filteredHomeVideos,
          totalPublishedCount = videoState.publishedRegularVideos.size,
          sponsoredVideos = videoState.publishedSponsoredVideos,
          claimedVideoIds = videoState.claimedVideoIds,
          isAdmin = isAdmin,
          searchQuery = videoState.homeSearchQuery,
          selectedCategory = videoState.selectedHomeCategory,
          onSearchQueryChanged = { videoViewModel.onHomeSearchQueryChanged(it) },
          onSelectCategory = { videoViewModel.selectHomeCategory(it) },
          onClaimInstant = { earnViewModel.claimVideoPoints() },
          onStartVideo = { earnViewModel.startDemoVideo(it) },
          onCancelVideo = { earnViewModel.cancelDemoVideo() },
          onOpenExternalVideo = { videoViewModel.openPreview(it) },
          onOpenAdmin = { onSwitchTab(AppTab.ADMIN) },
          onOpenWallet = { onSwitchTab(AppTab.WALLET) },
          onOpenHistory = { onSwitchTab(AppTab.HISTORY) },
        )
      AppTab.WALLET ->
        WalletScreen(
          uiState = uiState,
          onSelectMethod = { earnViewModel.selectPaymentMethod(it) },
          onPhoneChanged = { earnViewModel.onPhoneNumberChanged(it) },
          onSubmitWithdraw = { earnViewModel.submitDemoWithdrawRequest() },
          onFillDemoNumber = { earnViewModel.fillSampleDemoNumber() },
          onSignOutClick = onSignOutClick,
        )
      AppTab.HISTORY ->
        HistoryScreen(
          uiState = uiState,
          onSelectFilter = { earnViewModel.setHistoryFilter(it) },
          onGoToEarn = { onSwitchTab(AppTab.EARN) },
        )
      AppTab.PROFILE ->
        if (showSupportSubScreen) {
          SupportScreen(
            uiState = supportState,
            userDisplayName = uiState.accountName,
            userEmail = uiState.accountEmail,
            onBack = { onToggleSupportSubScreen(false) },
            onToggleFaq = { supportViewModel.toggleFaq(it) },
            onSelectCategory = { supportViewModel.selectCategory(it) },
            onSubjectChanged = { supportViewModel.onSubjectChanged(it) },
            onMessageChanged = { supportViewModel.onMessageChanged(it) },
            onSubmitTicket = { name, email -> supportViewModel.submitTicket(name, email) },
            onClearFeedback = { supportViewModel.clearFeedback() },
          )
        } else {
          ProfileScreen(
            uiState = uiState,
            isAdmin = isAdmin,
            onSaveProfile = { name, bio -> earnViewModel.updateProfile(name, bio) },
            onClearFeedback = { earnViewModel.clearProfileFeedback() },
            onOpenSupport = { onToggleSupportSubScreen(true) },
            onSignOutClick = onSignOutClick,
          )
        }
      AppTab.ADMIN ->
        Column(modifier = Modifier.fillMaxSize()) {
          if (isAdmin) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                AdminSubTabPill(
                  label = stringResource(R.string.admin_tab_dashboard),
                  selected = adminSubTab == AdminSubTab.DASHBOARD,
                  icon = Icons.Filled.Dashboard,
                  badgeCount = 0,
                  onClick = {
                    onSelectAdminSubTab(AdminSubTab.DASHBOARD)
                    dashboardViewModel.refresh()
                  },
                  tag = "admin_subtab_dashboard",
                  modifier = Modifier.weight(1f),
                )
                AdminSubTabPill(
                  label = stringResource(R.string.admin_tab_videos),
                  selected = adminSubTab == AdminSubTab.VIDEOS,
                  icon = Icons.Filled.VideoLibrary,
                  badgeCount = 0,
                  onClick = { onSelectAdminSubTab(AdminSubTab.VIDEOS) },
                  tag = "admin_subtab_videos",
                  modifier = Modifier.weight(1f),
                )
                AdminSubTabPill(
                  label = stringResource(R.string.admin_tab_withdrawals),
                  selected = adminSubTab == AdminSubTab.WITHDRAWALS,
                  icon = Icons.Filled.AccountBalanceWallet,
                  badgeCount = withdrawalAdminState.pendingCount,
                  onClick = { onSelectAdminSubTab(AdminSubTab.WITHDRAWALS) },
                  tag = "admin_subtab_withdrawals",
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
          Crossfade(
            targetState = adminSubTab,
            modifier = Modifier.weight(1f),
            label = "admin_subtab_crossfade",
          ) { subTab ->
            when (subTab) {
              AdminSubTab.DASHBOARD ->
                AdminDashboardScreen(
                  uiState = dashboardState,
                  onSelectPeriod = { dashboardViewModel.selectPeriod(it) },
                  onUserSearchChanged = { dashboardViewModel.onUserSearchQueryChanged(it) },
                  onRefresh = { dashboardViewModel.refresh() },
                  onOpenPendingWithdrawals = { onSelectAdminSubTab(AdminSubTab.WITHDRAWALS) },
                )
              AdminSubTab.VIDEOS ->
                AdminVideosScreen(
                  uiState = videoState,
                  onSearchQueryChanged = { videoViewModel.onAdminSearchQueryChanged(it) },
                  onSelectFilter = { videoViewModel.setAdminFilter(it) },
                  onAddVideoClick = { isSponsored -> videoViewModel.openAddEditor(isSponsored) },
                  onEditVideo = { videoViewModel.openEditEditor(it) },
                  onTogglePublished = { videoViewModel.togglePublished(it) },
                  onDeleteVideo = { videoViewModel.requestDeleteVideo(it) },
                  onPreviewVideo = { videoViewModel.openPreview(it) },
                  onDismissStatus = { videoViewModel.clearStatusMessage() },
                )
              AdminSubTab.WITHDRAWALS ->
                AdminWithdrawalsScreen(
                  uiState = withdrawalAdminState,
                  onSelectFilter = { withdrawalViewModel.setFilter(it) },
                  onReviewAction = { request, targetStatus ->
                    withdrawalViewModel.openReviewDialog(request, targetStatus)
                  },
                  onDismissStatus = { withdrawalViewModel.clearStatusMessage() },
                )
            }
          }
        }
    }
  }
}

@Composable
private fun AdminSubTabPill(
  label: String,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  badgeCount: Int,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 48.dp).testTag(tag),
    shape = RoundedCornerShape(14.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurface,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (badgeCount > 0) {
        Spacer(modifier = Modifier.width(4.dp))
        Surface(shape = RoundedCornerShape(50), color = CoinGoldContainer) {
          Text(
            text = "$badgeCount",
            style = MaterialTheme.typography.labelSmall,
            color = WarningAmber,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
  val icon =
    when (tab) {
      AppTab.EARN -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
      AppTab.WALLET ->
        if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
      AppTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
      AppTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
      AppTab.ADMIN ->
        if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    }
  Icon(imageVector = icon, contentDescription = null)
}

@Composable
private fun tabLabel(tab: AppTab): String =
  when (tab) {
    AppTab.EARN -> stringResource(R.string.nav_earn)
    AppTab.WALLET -> stringResource(R.string.nav_wallet)
    AppTab.HISTORY -> stringResource(R.string.nav_history)
    AppTab.PROFILE -> stringResource(R.string.nav_profile)
    AppTab.ADMIN -> stringResource(R.string.nav_admin)
  }
