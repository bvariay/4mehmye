package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "craftsmen")
data class CraftsmanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryName: String,
    val city: String,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val bio: String,
    val servicesOffered: String,
    val hourlyRateYer: Int,
    val inspectionFeeYer: Int,
    val experienceYears: Int,
    val isVerified: Boolean = false,
    val isEmergencyAvailable: Boolean = false,
    val workingDays: String = "السبت - الخميس",
    val workingHours: String = "08:00 ص - 09:00 م",
    val supportedPayments: String = "KURAIMI,FLOOSAK,JAWALI,CASH",
    val ratingAverage: Double = 5.0,
    val reviewCount: Int = 0,
    val completedJobsCount: Int = 0,
    val avatarUri: String? = null,
    val portfolioHighlights: String = "",
    val isOwnProfile: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val craftsmanId: Long,
    val clientName: String,
    val rating: Int,
    val comment: String,
    val serviceType: String,
    val isVerifiedBooking: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val craftsmanId: Long,
    val craftsmanName: String,
    val craftsmanCategory: String,
    val clientName: String,
    val clientPhone: String,
    val serviceDescription: String,
    val scheduledDate: String,
    val scheduledTimeSlot: String,
    val city: String,
    val addressDetails: String,
    val latitude: Double,
    val longitude: Double,
    val isUrgent: Boolean = false,
    val estimatedPriceYer: Int,
    val paymentMethodName: String,
    val paymentReference: String = "",
    val paymentStatus: String = "بانتظار الدفع",
    val statusName: String = BookingStatus.PENDING.name,
    val hasReviewed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val craftsmanId: Long,
    val craftsmanName: String,
    val senderRole: String, // "CLIENT" or "CRAFTSMAN"
    val messageText: String,
    val attachmentLabel: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val category: String, // "BOOKING", "CHAT", "REVIEW", "ALERT"
    val targetCraftsmanId: Long? = null,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "schedule_slots")
data class ScheduleSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val craftsmanId: Long,
    val dayLabel: String,
    val isAvailable: Boolean = true,
    val workWindow: String = "08:30 ص - 08:00 م"
)
