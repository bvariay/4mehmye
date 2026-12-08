package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CraftCategory
import com.example.data.model.CraftsmanEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.ReviewEntity
import com.example.data.model.ScheduleSlotEntity
import com.example.data.model.YemenCity
import com.example.data.model.YemenTimeSlots
import com.example.ui.components.CraftsmanAvatar
import com.example.ui.components.EmergencyBadge
import com.example.ui.components.RatingSummaryChip
import com.example.ui.components.StarRatingSelector
import com.example.ui.components.formatRelativeTimeAr
import com.example.ui.components.formatYer
import com.example.ui.theme.StarGold
import com.example.ui.theme.VerifiedGreen
import com.example.util.DetectedLocation
import com.example.util.LocationHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CraftsmanDetailScreen(
    craftsman: CraftsmanEntity?,
    reviews: List<ReviewEntity>,
    scheduleSlots: List<ScheduleSlotEntity>,
    detectedLocation: DetectedLocation?,
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onDetectLocation: () -> Unit,
    onSubmitReview: (rating: Int, clientName: String, comment: String, serviceType: String) -> Unit,
    onConfirmBooking: (
        clientName: String,
        clientPhone: String,
        description: String,
        date: String,
        timeSlot: String,
        city: String,
        address: String,
        lat: Double,
        lng: Double,
        isUrgent: Boolean,
        payment: PaymentMethod,
        paymentRef: String
    ) -> Unit
) {
    val context = LocalContext.current
    var showBookingSheet by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    if (craftsman == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("الملف الشخصي") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Text("جاري تحميل بيانات المحترف...")
            }
        }
        return
    }

    val category = CraftCategory.fromName(craftsman.categoryName)
    val supportedPayments = craftsman.supportedPayments.split(",")
        .filter { it.isNotBlank() }
        .map { PaymentMethod.fromName(it) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الملف التعريفي للمحترف") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        LocationHelper.openInMaps(
                            context,
                            craftsman.latitude,
                            craftsman.longitude,
                            "${craftsman.name} - ${craftsman.city}"
                        )
                    }) {
                        Icon(Icons.Filled.Map, contentDescription = "عرض الموقع على الخريطة")
                    }
                    IconButton(onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${craftsman.phone}"))
                        try {
                            context.startActivity(dialIntent)
                        } catch (_: Exception) {
                        }
                    }) {
                        Icon(Icons.Filled.Call, contentDescription = "اتصال مباشر")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenChat(craftsman.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("محادثة فورية")
                    }
                    Button(
                        onClick = { showBookingSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(50.dp)
                            .testTag("detail_book_service_button")
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("طلب الخدمة وحجز موعد")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CraftsmanAvatar(
                                name = craftsman.name,
                                category = category,
                                avatarUri = craftsman.avatarUri,
                                isVerified = craftsman.isVerified,
                                size = 76.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = craftsman.name,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = category.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RatingSummaryChip(craftsman.ratingAverage, craftsman.reviewCount)
                                    if (craftsman.isEmergencyAvailable) {
                                        EmergencyBadge()
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .clickable {
                                    LocationHelper.openInMaps(
                                        context,
                                        craftsman.latitude,
                                        craftsman.longitude,
                                        "${craftsman.name} - ${craftsman.city}"
                                    )
                                }
                                .padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${craftsman.city} - ${craftsman.district}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "اضغط لفتح الموقع الجغرافي على الخريطة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatBox(label = "سعر الساعة", value = formatYer(craftsman.hourlyRateYer), modifier = Modifier.weight(1f))
                            StatBox(label = "المعاينة", value = formatYer(craftsman.inspectionFeeYer), modifier = Modifier.weight(1f))
                            StatBox(label = "مهام منجزة", value = "${craftsman.completedJobsCount}+", modifier = Modifier.weight(1f))
                            StatBox(label = "الخبرة", value = "${craftsman.experienceYears} سنة", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Bio & Services
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "نبذة عن الخبرة والخدمات", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = craftsman.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "الخدمات المقدمة", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            craftsman.servicesOffered.split("•").map { it.trim() }.filter { it.isNotEmpty() }.forEach { srv ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        text = srv,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (craftsman.portfolioHighlights.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(text = "نماذج من الأعمال المنجزة", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            craftsman.portfolioHighlights.split("•").map { it.trim() }.filter { it.isNotEmpty() }.forEach { work ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = VerifiedGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = work, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // Supported Yemeni E-Payment Methods
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "خيارات الدفع الإلكتروني المعتمدة", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            supportedPayments.forEach { method ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = method.icon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = method.titleAr, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Schedule Availability Strip
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "جدول المواعيد الأسبوعي (${craftsman.workingHours})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(scheduleSlots) { slot ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (slot.isAvailable) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = slot.dayLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (slot.isAvailable) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (slot.isAvailable) "متاح" else "إجازة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (slot.isAvailable) VerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Public Reviews Header + Add Review CTA
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "آراء وتقييمات الجمهور (${reviews.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        onClick = { showReviewDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_public_review_button")
                    ) {
                        Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("قيّم الآن")
                    }
                }
            }

            if (reviews.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "كن أول من يضيف تقييماً مباشراً لهذا الحرفي!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(reviews, key = { it.id }) { review ->
                    ReviewCard(review = review)
                }
            }
        }
    }

    if (showReviewDialog) {
        AddReviewDialog(
            craftsmanName = craftsman.name,
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, name, comment, serviceType ->
                onSubmitReview(rating, name, comment, serviceType)
                showReviewDialog = false
            }
        )
    }

    if (showBookingSheet) {
        ServiceBookingSheet(
            craftsman = craftsman,
            detectedLocation = detectedLocation,
            supportedPayments = supportedPayments,
            onDetectLocation = onDetectLocation,
            onDismiss = { showBookingSheet = false },
            onConfirmBooking = { clientName, phone, desc, date, slot, city, addr, lat, lng, urgent, pay, ref ->
                onConfirmBooking(clientName, phone, desc, date, slot, city, addr, lat, lng, urgent, pay, ref)
                showBookingSheet = false
            }
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ReviewCard(review: ReviewEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = review.clientName, style = MaterialTheme.typography.titleSmall)
                    if (review.isVerifiedBooking) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "تقييم موثق",
                            tint = VerifiedGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = formatRelativeTimeAr(review.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(review.rating) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = review.serviceType,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AddReviewDialog(
    craftsmanName: String,
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, clientName: String, comment: String, serviceType: String) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var clientName by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تقييم مباشر لـ $craftsmanName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اختر عدد النجوم:", style = MaterialTheme.typography.labelLarge)
                StarRatingSelector(selectedStars = selectedStars, onSelect = { selectedStars = it })
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("اسمك") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serviceType,
                    onValueChange = { serviceType = it },
                    label = { Text("نوع الخدمة (مثلاً: صيانة مكيف)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("اكتب رأيك للجمهور") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (comment.isNotBlank()) {
                        onSubmit(selectedStars, clientName, comment, serviceType)
                    }
                },
                enabled = comment.isNotBlank(),
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text("نشر التقييم")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ServiceBookingSheet(
    craftsman: CraftsmanEntity,
    detectedLocation: DetectedLocation?,
    supportedPayments: List<PaymentMethod>,
    onDetectLocation: () -> Unit,
    onDismiss: () -> Unit,
    onConfirmBooking: (
        clientName: String,
        clientPhone: String,
        description: String,
        date: String,
        timeSlot: String,
        city: String,
        address: String,
        lat: Double,
        lng: Double,
        isUrgent: Boolean,
        payment: PaymentMethod,
        paymentRef: String
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("اليوم") }
    var selectedSlot by remember { mutableStateOf(YemenTimeSlots.defaultSlots[1]) }
    var selectedCity by remember { mutableStateOf(detectedLocation?.cityTitle ?: craftsman.city) }
    var addressDetails by remember { mutableStateOf(detectedLocation?.addressLabel ?: "${craftsman.city} - ") }
    var lat by remember { mutableStateOf(detectedLocation?.latitude ?: YemenCity.fromTitle(craftsman.city).latitude) }
    var lng by remember { mutableStateOf(detectedLocation?.longitude ?: YemenCity.fromTitle(craftsman.city).longitude) }
    var isUrgent by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(supportedPayments.firstOrNull() ?: PaymentMethod.KURAIMI) }
    var paymentRef by remember { mutableStateOf("") }

    LaunchedEffect(detectedLocation) {
        if (detectedLocation != null) {
            selectedCity = detectedLocation.cityTitle
            addressDetails = detectedLocation.addressLabel
            lat = detectedLocation.latitude
            lng = detectedLocation.longitude
        }
    }

    val dates = listOf("اليوم", "غداً", "بعد غد", "السبت القادم")
    val estimatedTotal = craftsman.hourlyRateYer + if (isUrgent) 2500 else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "طلب خدمة من ${craftsman.name}",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "حدد تفاصيل العطل والموعد والموقع الجغرافي وطريقة الدفع المناسبة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("الاسم الكامل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clientPhone,
                onValueChange = { clientPhone = it },
                label = { Text("رقم الجوال للتواصل (مثال: 77xxxxxxx)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("وصف المشكلة أو الخدمة المطلوبة") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_description_input")
            )

            // Date & Time Slot
            Text("اختر اليوم والوقت", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dates.forEach { d ->
                    FilterChip(
                        selected = selectedDate == d,
                        onClick = { selectedDate = d },
                        label = { Text(d) }
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                YemenTimeSlots.defaultSlots.forEach { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot) }
                    )
                }
            }

            // Geographic Location
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الموقع الجغرافي للخدمة", style = MaterialTheme.typography.titleSmall)
                TextButton(
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            onDetectLocation()
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    }
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("التقاط موقعي GPS")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(YemenCity.entries) { city ->
                    FilterChip(
                        selected = selectedCity == city.titleAr,
                        onClick = {
                            selectedCity = city.titleAr
                            lat = city.latitude
                            lng = city.longitude
                            if (addressDetails.isBlank() || addressDetails.endsWith("- ")) {
                                addressDetails = "${city.titleAr} - ${city.sampleDistricts.first()}"
                            }
                        },
                        label = { Text(city.titleAr) }
                    )
                }
            }
            OutlinedTextField(
                value = addressDetails,
                onValueChange = { addressDetails = it },
                label = { Text("الحي / الشارع / أقرب معلم") },
                modifier = Modifier.fillMaxWidth()
            )

            // Urgent Switch
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("طلب طوارئ عاجل (+2,500 ر.ي)", style = MaterialTheme.typography.titleSmall)
                            Text("أولوية قصوى وتنبيه فوري للحرفي", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Switch(checked = isUrgent, onCheckedChange = { isUrgent = it })
                }
            }

            // Yemeni E-Payment Options
            HorizontalDivider()
            Text("خيارات الدفع في اليمن", style = MaterialTheme.typography.titleSmall)
            supportedPayments.forEach { method ->
                val isSelected = selectedPayment == method
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedPayment = method }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        RadioButton(selected = isSelected, onClick = { selectedPayment = method })
                        Icon(method.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(method.titleAr, style = MaterialTheme.typography.titleSmall)
                            Text(method.subtitleAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (selectedPayment.isElectronic) {
                OutlinedTextField(
                    value = paymentRef,
                    onValueChange = { paymentRef = it },
                    label = { Text("رقم الحوالة / المرجع الإلكتروني (اختياري الآن)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Total & Confirm
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("التكلفة التقديرية المبدئية:", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = formatYer(estimatedTotal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Button(
                onClick = {
                    onConfirmBooking(
                        clientName.ifBlank { "عميل حرفي اليمن" },
                        clientPhone.ifBlank { "777000111" },
                        description.ifBlank { "طلب خدمة ${CraftCategory.fromName(craftsman.categoryName).titleAr}" },
                        selectedDate,
                        selectedSlot,
                        selectedCity,
                        addressDetails.ifBlank { selectedCity },
                        lat,
                        lng,
                        isUrgent,
                        selectedPayment,
                        paymentRef
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_booking_button")
            ) {
                Text("تأكيد الطلب وإرسال التنبيه الفوري")
            }
        }
    }
}
