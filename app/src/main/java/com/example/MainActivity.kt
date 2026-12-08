package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.screens.BookingsDashboardScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.CraftsmanDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RegisterCraftsmanScreen
import com.example.ui.theme.HirfaYemenTheme
import com.example.ui.viewmodel.HirfaViewModel
import com.example.util.NotificationHelper

private object Routes {
    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val CHATS = "chats"
    const val REGISTER = "register"
    const val CRAFTSMAN_DETAIL = "craftsman/{craftsmanId}"
    const val CHAT_DETAIL = "chat/{craftsmanId}"

    fun craftsmanDetail(id: Long) = "craftsman/$id"
    fun chatDetail(id: Long) = "chat/$id"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()
        setContent {
            HirfaYemenTheme {
                HirfaAppRoot()
            }
        }
    }
}

@Composable
fun HirfaAppRoot(viewModel: HirfaViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val allCraftsmen by viewModel.allCraftsmen.collectAsStateWithLifecycle()
    val filteredCraftsmen by viewModel.filteredCraftsmen.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val detectedLocation by viewModel.detectedLocation.collectAsStateWithLifecycle()
    val isDetectingLocation by viewModel.isDetectingLocation.collectAsStateWithLifecycle()
    val ownProfile by viewModel.ownCraftsmanProfile.collectAsStateWithLifecycle()
    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val allMessages by viewModel.allMessages.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifications by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomTabs = listOf(
        BottomNavTab(Routes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavTab(Routes.BOOKINGS, "الحجوزات", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
        BottomNavTab(Routes.CHATS, "المحادثات", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
        BottomNavTab(Routes.REGISTER, "ملفي المهني", Icons.Filled.Build, Icons.Outlined.Build)
    )

    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    craftsmen = filteredCraftsmen,
                    filter = filter,
                    detectedLocation = detectedLocation,
                    isDetectingLocation = isDetectingLocation,
                    unreadNotificationCount = unreadNotifications,
                    onSearchChange = viewModel::updateSearchQuery,
                    onSelectCategory = viewModel::selectCategory,
                    onSelectCity = viewModel::selectCity,
                    onToggleEmergency = viewModel::toggleEmergencyOnly,
                    onClearFilters = viewModel::clearFilters,
                    onDetectLocation = viewModel::detectCurrentLocation,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenRegister = {
                        navController.navigate(Routes.REGISTER) {
                            launchSingleTop = true
                        }
                    },
                    onOpenCraftsman = { id ->
                        navController.navigate(Routes.craftsmanDetail(id))
                    },
                    onOpenChat = { id ->
                        navController.navigate(Routes.chatDetail(id))
                    }
                )
            }

            composable(Routes.BOOKINGS) {
                val activeCraftsman = ownProfile ?: allCraftsmen.firstOrNull()
                val scheduleFlow = remember(activeCraftsman?.id) {
                    activeCraftsman?.let { viewModel.observeSchedule(it.id) }
                }
                val scheduleSlots = scheduleFlow?.collectAsStateWithLifecycle(initialValue = emptyList())?.value ?: emptyList()

                BookingsDashboardScreen(
                    allBookings = allBookings,
                    ownProfile = ownProfile,
                    fallbackCraftsman = allCraftsmen.firstOrNull(),
                    scheduleSlots = scheduleSlots,
                    onUpdateBookingStatus = viewModel::updateBookingStatus,
                    onToggleScheduleSlot = viewModel::toggleScheduleSlot,
                    onSimulateIncomingRequest = viewModel::simulateIncomingRequest,
                    onSubmitReview = viewModel::submitReview,
                    onOpenChat = { id -> navController.navigate(Routes.chatDetail(id)) },
                    onOpenCraftsman = { id -> navController.navigate(Routes.craftsmanDetail(id)) },
                    onOpenRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.CHATS) {
                ChatListScreen(
                    craftsmen = allCraftsmen,
                    allMessages = allMessages,
                    onOpenChat = { id -> navController.navigate(Routes.chatDetail(id)) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterCraftsmanScreen(
                    existingProfile = ownProfile,
                    detectedLocation = detectedLocation,
                    showBackButton = false,
                    onBack = { navController.popBackStack() },
                    onDetectLocation = viewModel::detectCurrentLocation,
                    onSaveProfile = { existingId, name, cat, city, dist, lat, lng, phone, bio, services, rate, fee, exp, emergency, days, hours, payments, avatar, portfolio ->
                        viewModel.registerOrUpdateCraftsman(
                            existingId, name, cat, city, dist, lat, lng, phone, bio, services, rate, fee, exp, emergency, days, hours, payments, avatar, portfolio
                        ) { savedId ->
                            navController.navigate(Routes.craftsmanDetail(savedId))
                        }
                    },
                    onViewPublicProfile = { id ->
                        navController.navigate(Routes.craftsmanDetail(id))
                    }
                )
            }

            composable(
                route = Routes.CRAFTSMAN_DETAIL,
                arguments = listOf(navArgument("craftsmanId") { type = NavType.LongType })
            ) { backStackEntry ->
                val craftsmanId = backStackEntry.arguments?.getLong("craftsmanId") ?: 0L
                val craftsman by remember(craftsmanId) { viewModel.observeCraftsman(craftsmanId) }
                    .collectAsStateWithLifecycle(initialValue = null)
                val reviews by remember(craftsmanId) { viewModel.observeReviews(craftsmanId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val schedule by remember(craftsmanId) { viewModel.observeSchedule(craftsmanId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                CraftsmanDetailScreen(
                    craftsman = craftsman,
                    reviews = reviews,
                    scheduleSlots = schedule,
                    detectedLocation = detectedLocation,
                    onBack = { navController.popBackStack() },
                    onOpenChat = { id -> navController.navigate(Routes.chatDetail(id)) },
                    onDetectLocation = viewModel::detectCurrentLocation,
                    onSubmitReview = { rating, clientName, comment, serviceType ->
                        viewModel.submitReview(craftsmanId, clientName, rating, comment, serviceType)
                    },
                    onConfirmBooking = { clientName, phone, desc, date, slot, city, addr, lat, lng, urgent, pay, ref ->
                        craftsman?.let { c ->
                            viewModel.createBooking(
                                craftsman = c,
                                clientName = clientName,
                                clientPhone = phone,
                                serviceDescription = desc,
                                scheduledDate = date,
                                scheduledTimeSlot = slot,
                                city = city,
                                addressDetails = addr,
                                latitude = lat,
                                longitude = lng,
                                isUrgent = urgent,
                                paymentMethod = pay,
                                paymentReference = ref
                            )
                        }
                    }
                )
            }

            composable(
                route = Routes.CHAT_DETAIL,
                arguments = listOf(navArgument("craftsmanId") { type = NavType.LongType })
            ) { backStackEntry ->
                val craftsmanId = backStackEntry.arguments?.getLong("craftsmanId") ?: 0L
                val craftsman by remember(craftsmanId) { viewModel.observeCraftsman(craftsmanId) }
                    .collectAsStateWithLifecycle(initialValue = null)
                val messages by remember(craftsmanId) { viewModel.observeMessages(craftsmanId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                ChatDetailScreen(
                    craftsman = craftsman,
                    messages = messages,
                    onBack = { navController.popBackStack() },
                    onMarkRead = { viewModel.markConversationRead(craftsmanId) },
                    onSendMessage = { senderRole, text, attachment ->
                        craftsman?.let { c ->
                            viewModel.sendChatMessage(c, senderRole, text, attachment)
                        }
                    }
                )
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationCenterSheet(
            notifications = notifications,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onNotificationClick = { notif ->
                showNotificationsSheet = false
                notif.targetCraftsmanId?.let { id ->
                    if (notif.category == "CHAT") {
                        navController.navigate(Routes.chatDetail(id))
                    } else {
                        navController.navigate(Routes.craftsmanDetail(id))
                    }
                }
            }
        )
    }
}
