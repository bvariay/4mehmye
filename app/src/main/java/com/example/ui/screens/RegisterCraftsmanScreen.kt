package com.example.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CraftCategory
import com.example.data.model.CraftsmanEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.YemenCity
import com.example.util.DetectedLocation
import com.example.util.LocationHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterCraftsmanScreen(
    existingProfile: CraftsmanEntity?,
    detectedLocation: DetectedLocation?,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onDetectLocation: () -> Unit,
    onSaveProfile: (
        existingId: Long?,
        name: String,
        category: CraftCategory,
        city: String,
        district: String,
        latitude: Double,
        longitude: Double,
        phone: String,
        bio: String,
        servicesOffered: String,
        hourlyRateYer: Int,
        inspectionFeeYer: Int,
        experienceYears: Int,
        isEmergencyAvailable: Boolean,
        workingDays: String,
        workingHours: String,
        supportedPayments: List<PaymentMethod>,
        avatarUri: String?,
        portfolioHighlights: String
    ) -> Unit,
    onViewPublicProfile: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var name by remember(existingProfile) { mutableStateOf(existingProfile?.name ?: "") }
    var phone by remember(existingProfile) { mutableStateOf(existingProfile?.phone ?: "") }
    var selectedCategory by remember(existingProfile) {
        mutableStateOf(
            existingProfile?.let { CraftCategory.fromName(it.categoryName) } ?: CraftCategory.AUTO_MECHANIC
        )
    }
    var selectedCity by remember(existingProfile) {
        mutableStateOf(existingProfile?.city ?: detectedLocation?.cityTitle ?: YemenCity.SANAA.titleAr)
    }
    var district by remember(existingProfile) {
        mutableStateOf(existingProfile?.district ?: "شارع حدة")
    }
    var latitude by remember(existingProfile) {
        mutableStateOf(existingProfile?.latitude ?: YemenCity.fromTitle(selectedCity).latitude)
    }
    var longitude by remember(existingProfile) {
        mutableStateOf(existingProfile?.longitude ?: YemenCity.fromTitle(selectedCity).longitude)
    }
    var hourlyRateText by remember(existingProfile) {
        mutableStateOf((existingProfile?.hourlyRateYer ?: selectedCategory.defaultRateYer).toString())
    }
    var inspectionFeeText by remember(existingProfile) {
        mutableStateOf((existingProfile?.inspectionFeeYer ?: 3000).toString())
    }
    var experienceYearsText by remember(existingProfile) {
        mutableStateOf((existingProfile?.experienceYears ?: 5).toString())
    }
    var bio by remember(existingProfile) { mutableStateOf(existingProfile?.bio ?: "") }
    var servicesOffered by remember(existingProfile) {
        mutableStateOf(existingProfile?.servicesOffered ?: selectedCategory.subtitleAr)
    }
    var portfolioHighlights by remember(existingProfile) {
        mutableStateOf(existingProfile?.portfolioHighlights ?: "")
    }
    var workingHours by remember(existingProfile) {
        mutableStateOf(existingProfile?.workingHours ?: "08:00 ص - 09:00 م")
    }
    var isEmergencyAvailable by remember(existingProfile) {
        mutableStateOf(existingProfile?.isEmergencyAvailable ?: true)
    }
    var selectedPayments by remember(existingProfile) {
        mutableStateOf(
            existingProfile?.supportedPayments?.split(",")
                ?.filter { it.isNotBlank() }
                ?.map { PaymentMethod.fromName(it) }
                ?: listOf(PaymentMethod.KURAIMI, PaymentMethod.FLOOSAK, PaymentMethod.CASH)
        )
    }
    var avatarUri by remember(existingProfile) { mutableStateOf(existingProfile?.avatarUri) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(detectedLocation) {
        if (detectedLocation != null && existingProfile == null) {
            selectedCity = detectedLocation.cityTitle
            district = detectedLocation.addressLabel
            latitude = detectedLocation.latitude
            longitude = detectedLocation.longitude
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUri = com.example.util.ImageStorage.importAvatar(context, uri) ?: uri.toString()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (existingProfile != null) "تعديل ملفي المهني" else "تسجيل صاحب مهنة جديد")
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                },
                actions = {
                    if (existingProfile != null) {
                        TextButton(onClick = { onViewPublicProfile(existingProfile.id) }) {
                            Text("عرض للجمهور")
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (existingProfile != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ملفك منشور للجمهور في ${existingProfile.city} (${existingProfile.reviewCount} تقييمات)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Photo Picker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    if (!avatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(avatarUri),
                            contentDescription = "الصورة الشخصية",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AddAPhoto,
                            contentDescription = "اختر صورة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("صورة الحساب أو شعار الورشة", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "اضغط لاختيار صورة من المعرض (اختياري)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; validationError = null },
                label = { Text("الاسم التجاري أو اسم الحرفي *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; validationError = null },
                label = { Text("رقم الجوال في اليمن (مثال: 77xxxxxxx) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_phone_input")
            )

            Text("التخصص المهني", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CraftCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            if (existingProfile == null) {
                                servicesOffered = cat.subtitleAr
                                hourlyRateText = cat.defaultRateYer.toString()
                            }
                        },
                        label = { Text(cat.titleAr) }
                    )
                }
            }

            // Location Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المدينة والموقع الجغرافي", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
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
                    Text("تحديد موقعي GPS")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                YemenCity.entries.forEach { city ->
                    FilterChip(
                        selected = selectedCity == city.titleAr,
                        onClick = {
                            selectedCity = city.titleAr
                            latitude = city.latitude
                            longitude = city.longitude
                        },
                        label = { Text(city.titleAr) }
                    )
                }
            }

            OutlinedTextField(
                value = district,
                onValueChange = { district = it },
                label = { Text("الحي أو الشارع (مثلاً: شارع حدة، المنصورة)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = hourlyRateText,
                    onValueChange = { hourlyRateText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("سعر الساعة (ر.ي)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = inspectionFeeText,
                    onValueChange = { inspectionFeeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("رسوم المعاينة (ر.ي)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = experienceYearsText,
                    onValueChange = { experienceYearsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("سنوات الخبرة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = workingHours,
                    onValueChange = { workingHours = it },
                    label = { Text("ساعات العمل") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it; validationError = null },
                label = { Text("نبذة عن خبرتك وتخصصك *") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_bio_input")
            )

            OutlinedTextField(
                value = servicesOffered,
                onValueChange = { servicesOffered = it },
                label = { Text("الخدمات التي تقدمها (افصل بينها بـ •)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = portfolioHighlights,
                onValueChange = { portfolioHighlights = it },
                label = { Text("نماذج أعمال منجزة (اختياري)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Emergency Toggle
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("متاح لطلبات الطوارئ 24/7", style = MaterialTheme.typography.titleSmall)
                        Text("يظهر وسم الطوارئ على ملفك لجذب الطلبات العاجلة", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(checked = isEmergencyAvailable, onCheckedChange = { isEmergencyAvailable = it })
                }
            }

            // Supported Payment Options
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("وسائل الدفع التي تقبلها في اليمن", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    PaymentMethod.entries.forEach { method ->
                        val checked = selectedPayments.contains(method)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPayments = if (checked && selectedPayments.size > 1) {
                                        selectedPayments - method
                                    } else if (!checked) {
                                        selectedPayments + method
                                    } else {
                                        selectedPayments
                                    }
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedPayments = if (!isChecked && selectedPayments.size > 1) {
                                        selectedPayments - method
                                    } else if (isChecked) {
                                        selectedPayments + method
                                    } else {
                                        selectedPayments
                                    }
                                }
                            )
                            Text(method.titleAr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            validationError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    when {
                        name.isBlank() -> validationError = "يرجى إدخال الاسم المهني أو اسم الورشة"
                        phone.isBlank() -> validationError = "يرجى إدخال رقم الجوال للتواصل"
                        bio.isBlank() -> validationError = "يرجى كتابة نبذة مختصرة عن خدماتك"
                        else -> {
                            onSaveProfile(
                                existingProfile?.id,
                                name,
                                selectedCategory,
                                selectedCity,
                                district.ifBlank { selectedCity },
                                latitude,
                                longitude,
                                phone,
                                bio,
                                servicesOffered.ifBlank { selectedCategory.subtitleAr },
                                hourlyRateText.toIntOrNull() ?: selectedCategory.defaultRateYer,
                                inspectionFeeText.toIntOrNull() ?: 3000,
                                experienceYearsText.toIntOrNull() ?: 5,
                                isEmergencyAvailable,
                                "السبت - الخميس",
                                workingHours.ifBlank { "08:00 ص - 09:00 م" },
                                selectedPayments,
                                avatarUri,
                                portfolioHighlights
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_craftsman_profile_button")
            ) {
                Text(if (existingProfile != null) "حفظ وتحديث الملف المهني" else "نشر خدمتي للجمهور الآن")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
