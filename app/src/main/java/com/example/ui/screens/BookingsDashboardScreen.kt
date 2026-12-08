package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingEntity
import com.example.data.model.BookingStatus
import com.example.data.model.CraftsmanEntity
import com.example.data.model.ScheduleSlotEntity
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.EmergencyBadge
import com.example.ui.components.formatYer
import com.example.ui.theme.VerifiedGreen
import com.example.util.LocationHelper
import com.example.util.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsDashboardScreen(
    allBookings: List<BookingEntity>,
    ownProfile: CraftsmanEntity?,
    fallbackCraftsman: CraftsmanEntity?,
    scheduleSlots: List<ScheduleSlotEntity>,
    onUpdateBookingStatus: (BookingEntity, BookingStatus) -> Unit,
    onToggleScheduleSlot: (Long, Boolean) -> Unit,
    onSimulateIncomingRequest: (CraftsmanEntity) -> Unit,
    onSubmitReview: (craftsmanId: Long, clientName: String, rating: Int, comment: String, serviceType: String, bookingId: Long) -> Unit,
    onOpenChat: (Long) -> Unit,
    onOpenCraftsman: (Long) -> Unit,
    onOpenRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Client Bookings, 1 = Craftsman Dashboard
    var selectedStatusFilter by remember { mutableStateOf<BookingStatus?>(null) }
    var reviewTargetBooking by remember { mutableStateOf<BookingEntity?>(null) }
    var hasNotifPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val activeDashboardCraftsman = ownProfile ?: fallbackCraftsman
    val dashboardBookings = if (ownProfile != null) {
        allBookings.filter { it.craftsmanId == ownProfile.id }
    } else {
        allBookings
    }

    val filteredClientBookings = if (selectedStatusFilter == null) {
        allBookings
    } else {
        allBookings.filter { it.statusName == selectedStatusFilter!!.name }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الحجوزات ولوحة التحكم") }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_client_bookings")
                    ) {
                        Text("حجوزاتي (عميل)")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_craftsman_dashboard")
                    ) {
                        Text("لوحة تحكم الحرفي")
                    }
                }
            }

            if (selectedTab == 0) {
                // Client Bookings Status Filter
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = selectedStatusFilter == null,
                            onClick = { selectedStatusFilter = null },
                            label = { Text("الكل") }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == BookingStatus.PENDING,
                            onClick = { selectedStatusFilter = BookingStatus.PENDING },
                            label = { Text("قيد الانتظار") }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == BookingStatus.CONFIRMED,
                            onClick = { selectedStatusFilter = BookingStatus.CONFIRMED },
                            label = { Text("مؤكد") }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == BookingStatus.COMPLETED,
                            onClick = { selectedStatusFilter = BookingStatus.COMPLETED },
                            label = { Text("مكتمل") }
                        )
                    }
                }

                if (filteredClientBookings.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("لا توجد حجوزات في هذا التصنيف", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "تصفح الحرفيين في الرئيسية لطلب أي خدمة مع تحديد الموقع والدفع الإلكتروني.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredClientBookings, key = { it.id }) { booking ->
                        ClientBookingCard(
                            booking = booking,
                            onOpenCraftsman = { onOpenCraftsman(booking.craftsmanId) },
                            onOpenChat = { onOpenChat(booking.craftsmanId) },
                            onOpenMaps = {
                                LocationHelper.openInMaps(
                                    context,
                                    booking.latitude,
                                    booking.longitude,
                                    booking.addressDetails
                                )
                            },
                            onRateClick = { reviewTargetBooking = booking }
                        )
                    }
                }
            } else {
                // CRAFTSMAN DASHBOARD
                if (ownProfile == null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "سجّل ملفك كصاحب مهنة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "أضف تخصصك وأسعارك وموقعك الجغرافي لتستقبل طلبات العملاء مباشرة وتدير مواعيدك هنا.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(onClick = onOpenRegister, shape = RoundedCornerShape(12.dp)) {
                                    Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إنشاء ملفي المهني الآن")
                                }
                            }
                        }
                    }
                }

                // Notification Permission Banner if needed
                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "فعّل إشعارات الدفع الفوري حتى لا تفوّت أي طلب عميل جديد.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("تفعيل")
                                }
                            }
                        }
                    }
                }

                // KPI Cards
                item {
                    val pendingCount = dashboardBookings.count { it.statusName == BookingStatus.PENDING.name }
                    val activeCount = dashboardBookings.count {
                        it.statusName == BookingStatus.CONFIRMED.name || it.statusName == BookingStatus.IN_PROGRESS.name
                    }
                    val totalRevenue = dashboardBookings
                        .filter { it.statusName != BookingStatus.CANCELLED.name }
                        .sumOf { it.estimatedPriceYer }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardKpiCard("طلبات جديدة", "$pendingCount", Modifier.weight(1f))
                        DashboardKpiCard("مواعيد نشطة", "$activeCount", Modifier.weight(1f))
                        DashboardKpiCard("إيراد تقديري", formatYer(totalRevenue), Modifier.weight(1.3f))
                    }
                }

                // Instant Alert Test Action
                if (activeDashboardCraftsman != null) {
                    item {
                        OutlinedButton(
                            onClick = {
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onSimulateIncomingRequest(activeDashboardCraftsman)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("simulate_incoming_request_button")
                        ) {
                            Icon(Icons.Filled.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("محاكاة وصول طلب عميل عاجل + تنبيه فوري")
                        }
                    }
                }

                // Weekly Schedule Manager
                if (scheduleSlots.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("جدول تنظيم المواعيد الأسبوعي", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "فعّل أو أوقف أيام استقبال الحجوزات حسب جدولك",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                scheduleSlots.forEachIndexed { index, slot ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(slot.dayLabel, style = MaterialTheme.typography.titleSmall)
                                            Text(slot.workWindow, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(
                                            checked = slot.isAvailable,
                                            onCheckedChange = { onToggleScheduleSlot(slot.id, it) }
                                        )
                                    }
                                    if (index < scheduleSlots.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Incoming Bookings Management
                item {
                    Text(
                        text = "إدارة الحجوزات الواردة (${dashboardBookings.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(dashboardBookings, key = { "dash_${it.id}" }) { booking ->
                    DashboardBookingCard(
                        booking = booking,
                        onAccept = { onUpdateBookingStatus(booking, BookingStatus.CONFIRMED) },
                        onStart = { onUpdateBookingStatus(booking, BookingStatus.IN_PROGRESS) },
                        onComplete = { onUpdateBookingStatus(booking, BookingStatus.COMPLETED) },
                        onDecline = { onUpdateBookingStatus(booking, BookingStatus.CANCELLED) },
                        onOpenChat = { onOpenChat(booking.craftsmanId) },
                        onOpenMaps = {
                            LocationHelper.openInMaps(
                                context,
                                booking.latitude,
                                booking.longitude,
                                booking.addressDetails
                            )
                        }
                    )
                }
            }
        }
    }

    reviewTargetBooking?.let { booking ->
        AddReviewDialog(
            craftsmanName = booking.craftsmanName,
            onDismiss = { reviewTargetBooking = null },
            onSubmit = { rating, name, comment, serviceType ->
                onSubmitReview(
                    booking.craftsmanId,
                    name.ifBlank { booking.clientName },
                    rating,
                    comment,
                    serviceType.ifBlank { booking.craftsmanCategory },
                    booking.id
                )
                reviewTargetBooking = null
            }
        )
    }
}

@Composable
private fun DashboardKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ClientBookingCard(
    booking: BookingEntity,
    onOpenCraftsman: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenMaps: () -> Unit,
    onRateClick: () -> Unit
) {
    val status = BookingStatus.fromName(booking.statusName)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.craftsmanName, style = MaterialTheme.typography.titleMedium)
                    Text(booking.craftsmanCategory, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                BookingStatusPill(status)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(booking.serviceDescription, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                Text("${booking.scheduledDate} • ${booking.scheduledTimeSlot}", style = MaterialTheme.typography.bodySmall)
                if (booking.isUrgent) {
                    Spacer(modifier = Modifier.width(8.dp))
                    EmergencyBadge()
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                Text(booking.addressDetails, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(booking.paymentStatus, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text(formatYer(booking.estimatedPriceYer), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenChat, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("محادثة")
                }
                OutlinedButton(onClick = onOpenMaps, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.Map, contentDescription = "الخريطة", modifier = Modifier.size(16.dp))
                }
                if (status == BookingStatus.COMPLETED && !booking.hasReviewed) {
                    Button(onClick = onRateClick, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1.1f)) {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("قيّم الخدمة")
                    }
                } else {
                    Button(onClick = onOpenCraftsman, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("الملف")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardBookingCard(
    booking: BookingEntity,
    onAccept: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onDecline: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val status = BookingStatus.fromName(booking.statusName)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.clientName, style = MaterialTheme.typography.titleMedium)
                    Text("جوال: ${booking.clientPhone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BookingStatusPill(status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(booking.serviceDescription, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${booking.scheduledDate} (${booking.scheduledTimeSlot}) • ${booking.addressDetails}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${booking.paymentStatus} • ${formatYer(booking.estimatedPriceYer)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                when (status) {
                    BookingStatus.PENDING -> {
                        Button(
                            onClick = onAccept,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("قبول")
                        }
                        OutlinedButton(
                            onClick = onDecline,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("رفض")
                        }
                    }
                    BookingStatus.CONFIRMED -> {
                        Button(onClick = onStart, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("بدء العمل")
                        }
                    }
                    BookingStatus.IN_PROGRESS -> {
                        Button(
                            onClick = onComplete,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إكمال الخدمة")
                        }
                    }
                    else -> {}
                }
                OutlinedButton(onClick = onOpenChat, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "مراسلة", modifier = Modifier.size(16.dp))
                }
                OutlinedButton(onClick = onOpenMaps, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.Map, contentDescription = "الموقع", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
