package com.brainwallet.ui.screens.home
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brainwallet.constants.BWConstants
import com.brainwallet.constants.BWConstants.EXPAND_DURATION
import com.brainwallet.constants.BWConstants.FADE_IN_DURATION
import com.brainwallet.constants.BWConstants.FADE_OUT_DURATION
import com.brainwallet.constants.balanceGameBentoHt
import com.brainwallet.constants.bentoSpacer
import com.brainwallet.constants.gameHubHt
import com.brainwallet.constants.topNavButtonSize
import com.brainwallet.constants.topNavStartEndPadding
import com.brainwallet.constants.transactionRowHt
import com.brainwallet.data.model.AppSetting
import com.brainwallet.gameinterface.LocalGameSlot
import com.brainwallet.navigation.OnNavigate
import com.brainwallet.navigation.Route
import com.brainwallet.navigation.UiEffect
import com.brainwallet.tools.animation.BRAnimator
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.manager.GitHubUpdateManager
import com.brainwallet.tools.manager.GitHubUpdateState
import com.brainwallet.tools.util.withTheme
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoEvent
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoScreen
import com.brainwallet.ui.bentosections.balancebento.BalanceBentoViewModel
import com.brainwallet.ui.bentosections.buyreceivebento.receive.ReceiveDialog
import com.brainwallet.ui.bentosections.gamehubbento.GameHubBentoScreen
import com.brainwallet.ui.bentosections.ltcpickerbento.LTCPickerBentoScreen
import com.brainwallet.ui.bentosections.shopbento.ShopBentoEvent
import com.brainwallet.ui.bentosections.shopbento.ShopBentoScreen
import com.brainwallet.ui.bentosections.shopbento.ShopBentoViewModel
import com.brainwallet.ui.bentosections.transactionbento.TransactionsBentoScreen
import com.brainwallet.ui.bentosections.transactionbento.subscreens.TransactionDetail
import com.brainwallet.ui.bentosections.tutorials.TutorialsBentoScreen
import com.brainwallet.ui.bentosections.tutorials.send.TutorialSendPagerScreen
import com.brainwallet.ui.bentosections.tutorials.walkthrough.TutorialWalkthroughPagerScreen
import com.brainwallet.ui.composable.BentoBottomNavBar
import com.brainwallet.gameinterface.GameSplash
import com.brainwallet.presenter.entities.TxItem
import com.brainwallet.tools.manager.BRClipboardManager
import com.brainwallet.ui.screens.gamehub.GameHubViewModel
import com.brainwallet.ui.screens.main.MainScreenEvent
import com.brainwallet.ui.screens.main.MainViewModel
import com.brainwallet.ui.screens.main.SettingsButton
import com.brainwallet.ui.screens.main.ThemeButton
import com.brainwallet.ui.screens.main.WebModalScreen
import com.brainwallet.ui.screens.emojis.EmojiPagerScreen
import com.brainwallet.ui.screens.send.SendScreen
import com.brainwallet.ui.screens.settings.SettingsEvent
import com.brainwallet.ui.screens.settings.SettingsViewModel
import com.brainwallet.ui.screens.settings.settingsrows.HomeSettingDrawerSheet
import com.brainwallet.ui.screens.ww3.Wwc3HistoryScreen
import com.brainwallet.ui.screens.ww3.Wwc3HomeDashboard
import com.brainwallet.ui.screens.ww3.Wwc3MarketScreen
import com.brainwallet.ui.screens.ww3.Wwc3SettingsScreen
import com.brainwallet.ui.screens.ww3.Wwc3SpvTerminalModal
import com.brainwallet.ui.screens.ww3.Wwc3StakeScreen
import com.brainwallet.ui.screens.ww3.Wwc3Tab
import com.brainwallet.ui.theme.BrainwalletAppTheme
import com.brainwallet.ui.theme.bentoClearGradient
import com.brainwallet.ui.theme.bentoModalDarkGradient
import com.brainwallet.ui.theme.bentoSemiWhiteGradient
import com.brainwallet.ui.theme.blurAnimatedWith
import com.brainwallet.ui.theme.mainScreenDarkSurfaceGradient
import com.brainwallet.ui.theme.mainScreenLightSurfaceGradient
import com.brainwallet.ui.theme.ww3BgDark
import com.brainwallet.ui.theme.ww3BgLight
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3SurfaceDark
import com.brainwallet.util.EventBus
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigate: OnNavigate,
    modifier: Modifier = Modifier,
    // Address from a scanned litecoin: QR code, carried here via Route.Main once the PIN is
    // verified and the wallet is fully synced (see BrainwalletActivity.onUnlock). Opens the
    // Send modal on load - the same modalContentRoute/isSheetOpen state BentoBottomNavBar's
    // onItemClick sets when the user taps the Send tab themselves - rather than navigating
    // to Route.Send as a disconnected top-level destination outside this screen entirely.
    pendingSendAddress: String? = null,
    viewModel: MainViewModel = koinViewModel(),
    shopBentoViewModel: ShopBentoViewModel = koinViewModel(),
    gameHubViewModel: GameHubViewModel = koinViewModel(),
    balanceViewModel: BalanceBentoViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(Wwc3Tab.HOME) }
    var selectedTxForDetail by remember { mutableStateOf<TxItem?>(null) }
    var showSpvTerminal by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isSheetOpen by remember { mutableStateOf(false) }
    var modalContentRoute by remember { mutableStateOf<Route?>(null) }
    val shopBentoState by shopBentoViewModel.state.collectAsStateWithLifecycle()
    val appSetting by viewModel.appSetting.collectAsStateWithLifecycle()
    val isDarkMode = appSetting.isDarkMode
    val state by viewModel.state.collectAsStateWithLifecycle()
    val balanceState by balanceViewModel.state.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
    val updateState by GitHubUpdateManager.state.collectAsStateWithLifecycle()
    val dismissedUpdateCode by GitHubUpdateManager.dismissedVersionCode.collectAsStateWithLifecycle()
    val address = BRSharedPrefs.getReceiveAddress(context)

    // / Splash setup vars
    var splashAlpha by remember { mutableStateOf(0f) }
    val animatedSplashAlpha by animateFloatAsState(
        targetValue = splashAlpha,
        animationSpec = tween(durationMillis = 400),
        label = "splashAlpha"
    )

    var gameVisible by remember { mutableStateOf(false) }
    var isFirstComposition by remember { mutableStateOf(true) }

    val blurRadiusWhen by animateFloatAsState(
        targetValue = when {
            !isSheetOpen -> 0f
            modalContentRoute == Route.TutorialSend ||
                modalContentRoute == Route.TutorialWalkthrough -> 0f
            else -> 24f
        },
        animationSpec = tween(durationMillis = 400),
        label = "blurRadius"
    )

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(MainScreenEvent.OnLoad(context))
        viewModel.onResume()
        balanceViewModel.onEvent(BalanceBentoEvent.OnLoad)
        balanceViewModel.onResume()
        settingsViewModel.onEvent(SettingsEvent.OnLoad())
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onPause()
        balanceViewModel.onPause()
    }

    LaunchedEffect(Unit) {
        GitHubUpdateManager.checkForUpdatesIfDue(context)
    }

    LaunchedEffect(Unit) {
        EventBus.events
            .filter { it is EventBus.Event.Message }
            .map { it as EventBus.Event.Message }
            .collect {
                drawerState.close()
            }
    }

    LaunchedEffect(pendingSendAddress) {
        if (!pendingSendAddress.isNullOrBlank()) {
            val route = Route.Send(pendingSendAddress)
            modalContentRoute = route
            isSheetOpen = true
        }
    }

    // / Splash setup animation
    // / sequence the open/close whenever isGameHubOpen flips
    LaunchedEffect(state.isGameHubOpen) {
        if (isFirstComposition) {
            isFirstComposition = false
            gameVisible = state.isGameHubOpen
            return@LaunchedEffect
        }
        if (state.isGameHubOpen) {
            splashAlpha = 0.6f
            delay(50)
            gameVisible = true
            delay(600)
            splashAlpha = 0f
        } else {
            splashAlpha = 0.6f
            delay(550)
            gameVisible = false
            delay(50)
            splashAlpha = 0f
            Timber.d(
                "timber splashAlpha=$splashAlpha"
            )
        }
    }

    LaunchedEffect(state.isDrawerOpen) {
        if (state.isDrawerOpen) {
            if (drawerState.isClosed) drawerState.open()
        } else {
            if (drawerState.isOpen) drawerState.close()
        }
    }

    LaunchedEffect(drawerState) {
        snapshotFlow { drawerState.currentValue }
            .collect { value ->
                val isOpen = value == DrawerValue.Open
                if (isOpen != state.isDrawerOpen) {
                    viewModel.onEvent(MainScreenEvent.OnDrawerVisibilityChanged(isOpen))
                }
            }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            HomeSettingDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .padding(
                        end = topNavStartEndPadding +
                            topNavStartEndPadding +
                            topNavButtonSize
                    ),
                isDrawerOpen = drawerState.isOpen
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                modifier = modifier
                    .background(
                        if (isDarkMode) {
                            mainScreenDarkSurfaceGradient
                        } else {
                            mainScreenLightSurfaceGradient
                        }
                    )
                    .blurAnimatedWith(blurRadiusWhen),
                containerColor = Color.Transparent,
                bottomBar = {
                    BentoBottomNavBar(
                        isDarkMode = appSetting.isDarkMode,
                        selectedTab = selectedTab,
                        onTabSelected = { tab ->
                            selectedTab = tab
                            if (isSheetOpen) {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        isSheetOpen = false
                                    }
                                }
                            }
                        }
                    )
                }

            ) { padding ->
                val latestHeight = maxOf(balanceState.currentBlockHeight, state.ltcStats.currentBlockHeight)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    when (selectedTab) {
                        Wwc3Tab.HOME -> Wwc3HomeDashboard(
                            mainState = state,
                            balanceState = balanceState,
                            isDarkMode = isDarkMode,
                            receiveAddress = address,
                            onMenuClick = { viewModel.onEvent(MainScreenEvent.OnToggleDrawer) },
                            onSendClick = {
                                modalContentRoute = Route.Send("")
                                isSheetOpen = true
                            },
                            onReceiveClick = {
                                modalContentRoute = Route.BuyReceive
                                isSheetOpen = true
                            },
                            onBuyClick = { selectedTab = Wwc3Tab.MARKET },
                            onSwapClick = { selectedTab = Wwc3Tab.MARKET },
                            onViewAllHistoryClick = { selectedTab = Wwc3Tab.WALLET },
                            onOpenNodesClick = { showSpvTerminal = true },
                            onOpenTerminalClick = { showSpvTerminal = true },
                            onOpenStakeClick = { selectedTab = Wwc3Tab.STAKE },
                            onTxClick = { tx -> selectedTxForDetail = tx }
                        )

                        Wwc3Tab.WALLET -> Wwc3HistoryScreen(
                            mainState = state,
                            currentBlockHeight = latestHeight,
                            isDarkMode = isDarkMode,
                            onBack = { selectedTab = Wwc3Tab.HOME },
                            onExportClick = { viewModel.onEvent(MainScreenEvent.OnExportTransactions) }
                        )

                        Wwc3Tab.STAKE -> Wwc3StakeScreen(
                            mainState = state,
                            balanceState = balanceState,
                            receiveAddress = address,
                            isDarkMode = isDarkMode,
                            onBack = { selectedTab = Wwc3Tab.HOME },
                            onRefreshWallet = { viewModel.onEvent(MainScreenEvent.OnLoad(context)) }
                        )

                        Wwc3Tab.MARKET -> Wwc3MarketScreen(
                            mainState = state,
                            balanceState = balanceState,
                            receiveAddress = address,
                            isDarkMode = isDarkMode,
                            onBack = { selectedTab = Wwc3Tab.HOME },
                            onCopyAddress = {
                                if (address.isNotBlank()) {
                                    BRClipboardManager.putClipboard(context, address)
                                    android.widget.Toast.makeText(
                                        context,
                                        com.brainwallet.R.string.Receive_copied,
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )

                        Wwc3Tab.SETTINGS -> Wwc3SettingsScreen(
                            settingsState = settingsState,
                            balanceState = balanceState,
                            receiveAddress = address,
                            onEvent = settingsViewModel::onEvent,
                            onOpenTerminalClick = { showSpvTerminal = true },
                            onBack = { selectedTab = Wwc3Tab.HOME }
                        )
                    }
                }
            }

            val openGameSlot = LocalGameSlot.current
            openGameSlot?.Render(
                modifier = Modifier.fillMaxSize(),
                visible = gameVisible,
                launchParams = viewModel.produceLaunchParams(),
                onExit = { _, _ ->
                    modalContentRoute = null
                }
            )

            // splash overlay — fades in/out OVER the surface,
            // masking the snap & first frame
            if (animatedSplashAlpha > 0f) {
                GameSplash(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = animatedSplashAlpha }
                )
            }
        }

        if (isSheetOpen) {
            ModalBottomSheet(
                modifier = Modifier
                    .imePadding(),
                onDismissRequest = { isSheetOpen = false },
                sheetState = sheetState,
                dragHandle = { BottomSheetDefaults.DragHandle() },
                containerColor = Color.Transparent,
                contentWindowInsets = { WindowInsets(0) },
                scrimColor = if (isDarkMode) {
                    Color.White.copy(0.1f)
                } else {
                    Color.Black.copy(0.1f)
                },
                shape = RoundedCornerShape(24.dp),
                sheetGesturesEnabled = modalContentRoute != Route.EmojiPickerPager,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth()
                        .fillMaxHeight(
                            if (modalContentRoute == Route.TutorialSend ||
                                modalContentRoute == Route.TutorialWalkthrough ||
                                modalContentRoute == Route.BitrefillWeb ||
                                modalContentRoute == Route.LinktreeWeb ||
                                modalContentRoute == Route.EmojiPickerPager
                            ) {
                                1f
                            } else if (modalContentRoute is Route.Send) {
                                0.93f
                            } else {
                                0.85f
                            }
                        )
                        .background(
                            color = when {
                                modalContentRoute == Route.BuyReceive ||
                                    modalContentRoute == Route.EmojiPickerPager -> Color.Transparent
                                modalContentRoute is Route.Send -> if (isDarkMode) ww3BgDark else ww3BgLight
                                isDarkMode -> ww3SurfaceDark
                                else -> ww3BgLight
                            },
                            shape = RoundedCornerShape(24.dp)
                        )

                ) {
                    when (modalContentRoute) {
                        is Route.Send -> SendScreen(
                            address = (modalContentRoute as Route.Send).address,
                            onNavigate = onNavigate,
                            onOpenScanner = {
                                val activity = context as? FragmentActivity
                                activity?.let {
                                    BRAnimator.openScanner(
                                        it,
                                        BWConstants.SCANNER_REQUEST
                                    )
                                }
                            },
                            onDimissSendModal = { isSheetOpen = false }
                        )

                        Route.BuyReceive -> ReceiveDialog(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .align(Alignment.Center),
                            onDismissRequest = { isSheetOpen = false }
                        )

                        Route.TutorialSend -> TutorialSendPagerScreen(
                            onNavigate = onNavigate,
                            onDismissTutorialSendModal = { isSheetOpen = false }
                        )

                        Route.TutorialWalkthrough -> TutorialWalkthroughPagerScreen(
                            onNavigate = onNavigate,
                            onDismissTutorialWalkthroughModal = { isSheetOpen = false }
                        )

                        Route.LinktreeWeb -> WebModalScreen(
                            modifier = Modifier
                                .fillMaxSize(),
                            onNavigate = onNavigate,
                            url = BWConstants.LINKTREE_URL
                        )
                        is Route.BitrefillWeb -> WebModalScreen(
                            modifier = Modifier.fillMaxSize(),
                            onNavigate = onNavigate,
                            url = (modalContentRoute as Route.BitrefillWeb).url.withTheme(
                                if (isDarkMode) "dark" else "light"
                            ),
                            invoiceCreated = { _, _ ->
                                shopBentoViewModel.onEvent(ShopBentoEvent.InvoiceCreated)
                            }
                        )
                        is Route.EmojiPickerPager -> EmojiPagerScreen(
                            modifier = Modifier.fillMaxSize(),
                            onNavigate = onNavigate,
                            onDismissPickEmojis = {
                                isSheetOpen = false
                                viewModel.onEvent(MainScreenEvent.OnToggleGameHub)
                            },
                            onDismiss = {
                                isSheetOpen = false
                            }
                        )
                        else
                        -> {}
                    }
                }
            }
        }

        selectedTxForDetail?.let { tx ->
            ModalBottomSheet(
                onDismissRequest = { selectedTxForDetail = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = if (isDarkMode) ww3SurfaceDark else ww3BgLight
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TransactionDetail(
                        isDarkMode = isDarkMode,
                        currentTransaction = tx
                    )
                }
            }
        }

        if (showSpvTerminal) {
            Wwc3SpvTerminalModal(
                balanceState = balanceState,
                explorerHeight = maxOf(balanceState.currentBlockHeight, state.ltcStats.currentBlockHeight),
                onRefreshExplorer = { viewModel.onEvent(MainScreenEvent.OnLoad(context)) },
                onDismiss = { showSpvTerminal = false }
            )
        }

        val pendingUpdateRelease = when (val st = updateState) {
            is GitHubUpdateState.ReadyToInstall -> st.release
            is GitHubUpdateState.UpdateAvailable -> st.release
            else -> null
        }
        if (pendingUpdateRelease != null &&
            dismissedUpdateCode != pendingUpdateRelease.versionCode &&
            !GitHubUpdateManager.isUpdateDismissed(context, pendingUpdateRelease.versionCode)
        ) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = {
                    GitHubUpdateManager.dismissUpdateBanner(context, pendingUpdateRelease.versionCode)
                },
                containerColor = if (isDarkMode) ww3SurfaceDark else ww3BgLight,
                title = {
                    androidx.compose.material3.Text(
                        text = if (updateState is GitHubUpdateState.ReadyToInstall) {
                            "Actualizare gata de instalare"
                        } else {
                            "Actualizare WW3 disponibilă"
                        },
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                },
                text = {
                    androidx.compose.material3.Text(
                        text = buildString {
                            append("Versiune nouă pe GitHub: ${pendingUpdateRelease.versionName}")
                            if (pendingUpdateRelease.releaseNotes.isNotBlank()) {
                                append("\n\n")
                                append(pendingUpdateRelease.releaseNotes.take(260))
                            }
                        }
                    )
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            when (val st = updateState) {
                                is GitHubUpdateState.ReadyToInstall -> {
                                    GitHubUpdateManager.launchApkInstaller(context, st.apkFile)
                                }
                                is GitHubUpdateState.UpdateAvailable -> {
                                    scope.launch {
                                        GitHubUpdateManager.downloadUpdate(context, st.release)
                                    }
                                }
                                else -> Unit
                            }
                        }
                    ) {
                        androidx.compose.material3.Text(
                            if (updateState is GitHubUpdateState.ReadyToInstall) "Instalează" else "Descarcă"
                        )
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            GitHubUpdateManager.dismissUpdateBanner(context, pendingUpdateRelease.versionCode)
                        }
                    ) {
                        androidx.compose.material3.Text("Mai târziu")
                    }
                }
            )
        }
    }
}

@Composable
@PreviewLightDark
fun MainScreenPreview() {
    BrainwalletAppTheme(appSetting = AppSetting(isDarkMode = isSystemInDarkTheme())) {
        MainScreen(onNavigate = {})
    }
}
