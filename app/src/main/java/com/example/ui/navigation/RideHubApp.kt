package com.example.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.components.LottieStyleSuccessOverlay
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.SupportViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val MAP = "map"
    const val TICKETS = "tickets"
    const val QUEUE = "queue"
    const val ADMIN = "admin"
    const val DETAIL = "detail/{ticketId}"
    const val CHAT = "chat/{ticketId}"
    const val SUPPLIER_DESK = "supplier_desk"
    const val RATINGS = "ratings"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"

    fun detail(ticketId: String) = "detail/$ticketId"
    fun chat(ticketId: String) = "chat/$ticketId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun RideHubApp(viewModel: SupportViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearSnackbar()
        }
    }

    val currentStrings = stringsFor(uiState.settings.language)

    CompositionLocalProvider(LocalStrings provides currentStrings) {
        RideHubTheme(intensity = uiState.settings.themeIntensity) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val bottomTabs = listOf(
                BottomNavTab(Routes.HOME, currentStrings.navHome, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
                BottomNavTab(Routes.MAP, currentStrings.navMap, Icons.Rounded.Map, Icons.Outlined.Map),
                BottomNavTab(Routes.TICKETS, currentStrings.navTickets, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
                BottomNavTab(Routes.QUEUE, currentStrings.navQueue, Icons.Rounded.SupportAgent, Icons.Outlined.SupportAgent, uiState.data.queue.size),
                BottomNavTab(Routes.ADMIN, currentStrings.navAdmin, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
            )
            val showBottomBar = currentRoute in bottomTabs.map { it.route }

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = IceWhite,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 6.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (tab.badgeCount > 0) {
                                                        Badge(containerColor = StatusRed) {
                                                            Text("${tab.badgeCount}", color = Color.White)
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = SlateBlue,
                                            unselectedTextColor = SlateBlue
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        enterTransition = { fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 12 } },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = { fadeIn(tween(220)) },
                        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { it / 12 } }
                    ) {
                        composable(Routes.SPLASH) {
                            AnimatedSplashScreen(
                                onFinished = {
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.LOGIN) {
                            LoginScreen(
                                language = uiState.settings.language,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onLogin = { email ->
                                    viewModel.login(email) { success ->
                                        if (success) {
                                            navController.navigate(Routes.HOME) {
                                                popUpTo(Routes.LOGIN) { inclusive = true }
                                            }
                                        }
                                    }
                                },
                                onGoogleSignIn = {
                                    viewModel.signInWithGoogle(context) {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.HOME) {
                            HomeDashboardScreen(
                                uiState = uiState,
                                onStatusChange = { viewModel.setAgentStatus(it) },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onStartDemo = { viewModel.startGuidedDemo(context) },
                                onFireRandomRequest = { viewModel.fireRandomRequest(context, forceSos = false) },
                                onFireSosRequest = { viewModel.fireRandomRequest(context, forceSos = true) },
                                onOpenTicket = { id ->
                                    viewModel.openTicket(id)
                                    navController.navigate(Routes.detail(id))
                                },
                                onOpenSupplierDesk = { navController.navigate(Routes.SUPPLIER_DESK) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenRatings = { navController.navigate(Routes.RATINGS) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                            )
                        }

                        composable(Routes.MAP) {
                            LiveRiderMapScreen(
                                riders = uiState.data.riders,
                                onCallRider = { rider ->
                                    val ticketId = uiState.data.tickets.find { it.riderId == rider.id }?.id ?: "TKT-4001"
                                    viewModel.startDirectCall(ticketId, rider.name, "Rider")
                                },
                                onChatWithRider = { rider ->
                                    val ticketId = uiState.data.tickets.find { it.riderId == rider.id }?.id ?: "TKT-4001"
                                    navController.navigate(Routes.chat(ticketId))
                                }
                            )
                        }

                        composable(Routes.TICKETS) {
                            TicketListScreen(
                                tickets = uiState.data.tickets,
                                onOpenTicket = { id ->
                                    viewModel.openTicket(id)
                                    navController.navigate(Routes.detail(id))
                                },
                                onReopenTicket = { viewModel.reopenTicket(it) }
                            )
                        }

                        composable(Routes.QUEUE) {
                            QueueAndMissedScreen(
                                queue = uiState.data.queue,
                                missedCalls = uiState.data.missedCalls,
                                autoAssignEnabled = uiState.settings.autoAssignEnabled,
                                onAcceptFromQueue = { item ->
                                    viewModel.takeFromQueue(item) { tktId ->
                                        navController.navigate(Routes.detail(tktId))
                                    }
                                },
                                onCallbackMissed = { viewModel.callbackMissed(it) }
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminPanelScreen(
                                uiState = uiState,
                                onAddAgent = { name, role, shift, langs -> viewModel.addAgent(name, role, shift, langs) },
                                onRemoveAgent = { viewModel.removeAgent(it) },
                                onSilentListen = { viewModel.startAdminMonitor(it, whisper = false) },
                                onWhisperAgent = { viewModel.startAdminMonitor(it, whisper = true) },
                                onVerifyRider = { viewModel.verifyRiderByAdmin(it) },
                                onTestRiderOfflineRating = { viewModel.simulateRiderOfflineRatingCheck(it) }
                            )
                        }

                        composable(
                            route = Routes.DETAIL,
                            arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                        ) { entry ->
                            val ticketId = entry.arguments?.getString("ticketId") ?: uiState.data.tickets.first().id
                            RequestDetailScreen(
                                ticketId = ticketId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onCallCustomerDirect = { name, role -> viewModel.startDirectCall(ticketId, name, role) },
                                onStartThreeWayConference = { viewModel.startThreeWayConference(ticketId) },
                                onSendSmsPush = { msg -> viewModel.sendCustomerPushSms(ticketId, msg) },
                                onOrderAction = { st, inst, lbl -> viewModel.performOrderAction(ticketId, st, inst, lbl) },
                                onOpenSupportChat = { navController.navigate(Routes.chat(ticketId)) },
                                onOpenAfterCallResolve = { viewModel.openAfterCallManually(ticketId) }
                            )
                        }

                        composable(
                            route = Routes.CHAT,
                            arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                        ) { entry ->
                            val ticketId = entry.arguments?.getString("ticketId") ?: uiState.data.tickets.first().id
                            SupportChatScreen(
                                ticketId = ticketId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSendMessage = { text, attach -> viewModel.sendChat(ticketId, text, attach) },
                                onFinishChatCheckRating = { viewModel.finishChatAndCheckRating(ticketId) },
                                onGenerateAiReply = { query -> viewModel.generateAiSmartReply(ticketId, query) }
                            )
                        }

                        composable(Routes.SUPPLIER_DESK) {
                            SupplierDeskScreen(
                                suppliers = uiState.data.suppliers,
                                onBack = { navController.popBackStack() },
                                onUpdatePrepStatus = { id, status -> viewModel.updateSupplierPrep(id, status) },
                                onCallSupplier = { sup ->
                                    val tkt = uiState.data.tickets.find { it.supplierId == sup.id }?.id ?: "TKT-4005"
                                    viewModel.startDirectCall(tkt, sup.shopName, "Supplier")
                                },
                                onChatSupplier = { sup ->
                                    val tkt = uiState.data.tickets.find { it.supplierId == sup.id }?.id ?: "TKT-4005"
                                    navController.navigate(Routes.chat(tkt))
                                }
                            )
                        }

                        composable(Routes.RATINGS) {
                            RatingsScreen(
                                ratings = uiState.data.ratings,
                                averageRating = uiState.currentAgent.rating,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = uiState.data.notifications,
                                language = uiState.settings.language,
                                onBack = { navController.popBackStack() },
                                onMarkAllRead = { viewModel.markNotificationsRead() }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = uiState.settings,
                                onBack = { navController.popBackStack() },
                                onLanguageChange = { viewModel.setLanguage(it) },
                                onRingtoneChange = { viewModel.setRingtone(it) },
                                onVibrationChange = { viewModel.toggleVibration(it) },
                                onThemeIntensityChange = { viewModel.setThemeIntensity(it) },
                                onAutoAssignChange = { viewModel.toggleAutoAssign(it) },
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }

                // ---- FULL-SCREEN & MODAL OVERLAYS ----

                // 1) Customer Not Answering Rider Demo Modal
                RiderNotAnsweringDemoModal(
                    stage = uiState.demoStage,
                    onRiderConnectSupport = { viewModel.riderTapsConnectSupportInDemo(context) },
                    onCancel = { viewModel.cancelDemo() }
                )

                // 2) Full-Screen Animated Incoming Support Call Overlay
                AnimatedVisibility(
                    visible = uiState.incomingRequest != null,
                    enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { -it / 6 },
                    exit = fadeOut(tween(200))
                ) {
                    uiState.incomingRequest?.let { req ->
                        IncomingRequestFullScreenOverlay(
                            request = req,
                            onAccept = {
                                viewModel.acceptIncomingRequest { ticketId ->
                                    navController.navigate(Routes.detail(ticketId))
                                }
                            },
                            onReject = { viewModel.rejectIncomingRequest() }
                        )
                    }
                }

                // 3) Full-Screen WebRTC Active Voice / 3-Way Conference Call Overlay
                AnimatedVisibility(
                    visible = uiState.activeCall != null,
                    enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.94f),
                    exit = fadeOut(tween(200))
                ) {
                    uiState.activeCall?.let { call ->
                        WebRtcActiveCallOverlay(
                            call = call,
                            agents = uiState.data.agents,
                            onToggleMute = { viewModel.toggleCallMute() },
                            onToggleSpeaker = { viewModel.toggleCallSpeaker() },
                            onToggleHold = { viewModel.toggleCallHold() },
                            onToggleWeakNetwork = { viewModel.toggleWeakNetwork() },
                            onAddParticipant = { name, role -> viewModel.addConferenceParticipant(name, role) },
                            onTransferCall = { target -> viewModel.transferActiveCall(target) },
                            onEndCall = { viewModel.endActiveCall() }
                        )
                    }
                }

                // 4) Mandatory After-Call Resolution Modal
                if (uiState.showAfterCallSheet) {
                    val afterId = uiState.afterCallTicketId ?: uiState.selectedTicketId ?: "TKT-4001"
                    AfterCallResolutionModal(
                        ticketId = afterId,
                        agents = uiState.data.agents,
                        onResolve = { reason, note -> viewModel.resolveTicketAfterCall(reason, note) },
                        onEscalate = { sup, note -> viewModel.escalateAfterCall(sup, note) },
                        onTransfer = { ag -> viewModel.transferAfterCall(ag) },
                        onDismiss = { viewModel.dismissAfterCallSheet() }
                    )
                }

                // 5) Post-Support Rating Prompt Modal
                uiState.ratingPrompt?.let { prompt ->
                    SupportRatingPromptModal(
                        prompt = prompt,
                        onSubmit = { stars, comment -> viewModel.submitSupportRating(stars, comment) },
                        onSkip = { viewModel.dismissRatingPrompt() }
                    )
                }

                // 6) Lottie-style Success Checkmark Overlay (+₹0.40 / Demo Complete)
                LottieStyleSuccessOverlay(
                    message = uiState.showSuccessOverlayMessage,
                    onDismiss = { viewModel.clearSuccessOverlay() }
                )
            }
        }
    }
}
