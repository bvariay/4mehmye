package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AppNotificationEntity
import com.example.data.model.BookingEntity
import com.example.data.model.BookingStatus
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CraftCategory
import com.example.data.model.CraftsmanEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.ReviewEntity
import com.example.data.model.ScheduleSlotEntity
import com.example.data.repository.HirfaRepository
import com.example.util.DetectedLocation
import com.example.util.LocationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MarketplaceFilter(
    val searchQuery: String = "",
    val selectedCategory: CraftCategory? = null,
    val selectedCity: String = "الكل",
    val emergencyOnly: Boolean = false
)

class HirfaViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: HirfaRepository = HirfaRepository(
        AppDatabase.getInstance(application),
        application.applicationContext
    )
) : AndroidViewModel(application) {

    private val _filter = MutableStateFlow(MarketplaceFilter())
    val filter: StateFlow<MarketplaceFilter> = _filter.asStateFlow()

    private val _detectedLocation = MutableStateFlow<DetectedLocation?>(null)
    val detectedLocation: StateFlow<DetectedLocation?> = _detectedLocation.asStateFlow()

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val allCraftsmen: StateFlow<List<CraftsmanEntity>> = repository.observeAllCraftsmen()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredCraftsmen: StateFlow<List<CraftsmanEntity>> = combine(
        allCraftsmen,
        _filter
    ) { list, f ->
        list.filter { craftsman ->
            val matchesQuery = f.searchQuery.isBlank() ||
                craftsman.name.contains(f.searchQuery, ignoreCase = true) ||
                craftsman.servicesOffered.contains(f.searchQuery, ignoreCase = true) ||
                craftsman.district.contains(f.searchQuery, ignoreCase = true) ||
                CraftCategory.fromName(craftsman.categoryName).titleAr.contains(f.searchQuery, ignoreCase = true)

            val matchesCat = f.selectedCategory == null ||
                craftsman.categoryName == f.selectedCategory.name

            val matchesCity = f.selectedCity == "الكل" ||
                craftsman.city == f.selectedCity

            val matchesEmergency = !f.emergencyOnly || craftsman.isEmergencyAvailable

            matchesQuery && matchesCat && matchesCity && matchesEmergency
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ownCraftsmanProfile: StateFlow<CraftsmanEntity?> = repository.observeOwnCraftsmanProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allBookings: StateFlow<List<BookingEntity>> = repository.observeAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allMessages: StateFlow<List<ChatMessageEntity>> = repository.observeAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<AppNotificationEntity>> = repository.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadNotificationCount: StateFlow<Int> = repository.observeUnreadNotificationCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        _filter.value = _filter.value.copy(searchQuery = query)
    }

    fun selectCategory(category: CraftCategory?) {
        _filter.value = _filter.value.copy(selectedCategory = category)
    }

    fun selectCity(city: String) {
        _filter.value = _filter.value.copy(selectedCity = city)
    }

    fun toggleEmergencyOnly() {
        _filter.value = _filter.value.copy(emergencyOnly = !_filter.value.emergencyOnly)
    }

    fun clearFilters() {
        _filter.value = MarketplaceFilter()
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun detectCurrentLocation() {
        viewModelScope.launch {
            _isDetectingLocation.value = true
            val result = LocationHelper.fetchCurrentLocation(getApplication())
            _isDetectingLocation.value = false
            result.onSuccess { loc ->
                _detectedLocation.value = loc
                _statusBanner.value = "تم تحديد موقعك: ${loc.addressLabel}"
            }.onFailure { err ->
                _statusBanner.value = err.message ?: "تعذر تحديد الموقع"
            }
        }
    }

    fun observeCraftsman(id: Long): Flow<CraftsmanEntity?> = repository.observeCraftsmanById(id)
    fun observeReviews(craftsmanId: Long): Flow<List<ReviewEntity>> = repository.observeReviewsForCraftsman(craftsmanId)
    fun observeSchedule(craftsmanId: Long): Flow<List<ScheduleSlotEntity>> = repository.observeScheduleForCraftsman(craftsmanId)
    fun observeMessages(craftsmanId: Long): Flow<List<ChatMessageEntity>> = repository.observeMessagesForCraftsman(craftsmanId)
    fun observeBookingsForCraftsman(craftsmanId: Long): Flow<List<BookingEntity>> = repository.observeBookingsForCraftsman(craftsmanId)

    fun createBooking(
        craftsman: CraftsmanEntity,
        clientName: String,
        clientPhone: String,
        serviceDescription: String,
        scheduledDate: String,
        scheduledTimeSlot: String,
        city: String,
        addressDetails: String,
        latitude: Double,
        longitude: Double,
        isUrgent: Boolean,
        paymentMethod: PaymentMethod,
        paymentReference: String,
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createBooking(
                craftsman = craftsman,
                clientName = clientName,
                clientPhone = clientPhone,
                serviceDescription = serviceDescription,
                scheduledDate = scheduledDate,
                scheduledTimeSlot = scheduledTimeSlot,
                city = city,
                addressDetails = addressDetails,
                latitude = latitude,
                longitude = longitude,
                isUrgent = isUrgent,
                paymentMethod = paymentMethod,
                paymentReference = paymentReference
            )
            _statusBanner.value = "تم إرسال طلبك إلى ${craftsman.name} وتفعيل التنبيه الفوري"
            onComplete(id)
        }
    }

    fun updateBookingStatus(booking: BookingEntity, newStatus: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(booking, newStatus)
            _statusBanner.value = "تم تحديث حالة الحجز إلى: ${newStatus.titleAr}"
        }
    }

    fun submitReview(
        craftsmanId: Long,
        clientName: String,
        rating: Int,
        comment: String,
        serviceType: String,
        bookingId: Long? = null
    ) {
        viewModelScope.launch {
            repository.submitReview(craftsmanId, clientName, rating, comment, serviceType, bookingId)
            _statusBanner.value = "شكراً لك! تم نشر تقييمك العام بنجاح"
        }
    }

    fun registerOrUpdateCraftsman(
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
        portfolioHighlights: String,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = repository.registerOrUpdateCraftsman(
                existingId = existingId,
                name = name,
                category = category,
                city = city,
                district = district,
                latitude = latitude,
                longitude = longitude,
                phone = phone,
                bio = bio,
                servicesOffered = servicesOffered,
                hourlyRateYer = hourlyRateYer,
                inspectionFeeYer = inspectionFeeYer,
                experienceYears = experienceYears,
                isEmergencyAvailable = isEmergencyAvailable,
                workingDays = workingDays,
                workingHours = workingHours,
                supportedPayments = supportedPayments,
                avatarUri = avatarUri,
                portfolioHighlights = portfolioHighlights
            )
            _statusBanner.value = "تم حفظ ونشر ملفك المهني بنجاح"
            onSaved(id)
        }
    }

    fun sendChatMessage(
        craftsman: CraftsmanEntity,
        senderRole: String,
        messageText: String,
        attachmentLabel: String? = null
    ) {
        if (messageText.isBlank()) return
        viewModelScope.launch {
            repository.sendChatMessage(craftsman, senderRole, messageText, attachmentLabel)
        }
    }

    fun simulateIncomingRequest(craftsman: CraftsmanEntity) {
        viewModelScope.launch {
            repository.simulateIncomingClientRequest(craftsman)
            _statusBanner.value = "وصل طلب عميل عاجل جديد في لوحة التحكم!"
        }
    }

    fun toggleScheduleSlot(slotId: Long, isAvailable: Boolean) {
        viewModelScope.launch {
            repository.toggleScheduleSlot(slotId, isAvailable)
        }
    }

    fun markConversationRead(craftsmanId: Long) {
        viewModelScope.launch {
            repository.markConversationRead(craftsmanId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }
}
