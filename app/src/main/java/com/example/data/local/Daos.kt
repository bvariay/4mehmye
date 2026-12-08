package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppNotificationEntity
import com.example.data.model.BookingEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CraftsmanEntity
import com.example.data.model.ReviewEntity
import com.example.data.model.ScheduleSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CraftsmanDao {
    @Query("SELECT * FROM craftsmen ORDER BY isVerified DESC, ratingAverage DESC, completedJobsCount DESC")
    fun observeAllCraftsmen(): Flow<List<CraftsmanEntity>>

    @Query("SELECT * FROM craftsmen WHERE id = :id")
    fun observeCraftsmanById(id: Long): Flow<CraftsmanEntity?>

    @Query("SELECT * FROM craftsmen WHERE isOwnProfile = 1 ORDER BY id DESC LIMIT 1")
    fun observeOwnCraftsmanProfile(): Flow<CraftsmanEntity?>

    @Query("SELECT * FROM craftsmen WHERE id = :id")
    suspend fun getCraftsmanById(id: Long): CraftsmanEntity?

    @Query("SELECT COUNT(*) FROM craftsmen")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftsman(craftsman: CraftsmanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCraftsmen(craftsmen: List<CraftsmanEntity>)

    @Update
    suspend fun updateCraftsman(craftsman: CraftsmanEntity)

    @Query("UPDATE craftsmen SET ratingAverage = :avg, reviewCount = :count WHERE id = :craftsmanId")
    suspend fun updateRatingSummary(craftsmanId: Long, avg: Double, count: Int)

    @Query("UPDATE craftsmen SET completedJobsCount = completedJobsCount + 1 WHERE id = :craftsmanId")
    suspend fun incrementCompletedJobs(craftsmanId: Long)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE craftsmanId = :craftsmanId ORDER BY createdAt DESC")
    fun observeReviewsForCraftsman(craftsmanId: Long): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE craftsmanId = :craftsmanId")
    suspend fun getReviewsForCraftsman(craftsmanId: Long): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE craftsmanId = :craftsmanId ORDER BY createdAt DESC")
    fun observeBookingsForCraftsman(craftsmanId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    suspend fun getBookingById(bookingId: Long): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Query("UPDATE bookings SET statusName = :statusName WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: Long, statusName: String)

    @Query("UPDATE bookings SET hasReviewed = 1 WHERE id = :bookingId")
    suspend fun markBookingReviewed(bookingId: Long)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE craftsmanId = :craftsmanId ORDER BY timestamp ASC")
    fun observeMessagesForCraftsman(craftsmanId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Query("UPDATE chat_messages SET isRead = 1 WHERE craftsmanId = :craftsmanId")
    suspend fun markConversationRead(craftsmanId: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeAllNotifications(): Flow<List<AppNotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_slots WHERE craftsmanId = :craftsmanId ORDER BY id ASC")
    fun observeScheduleForCraftsman(craftsmanId: Long): Flow<List<ScheduleSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<ScheduleSlotEntity>)

    @Query("UPDATE schedule_slots SET isAvailable = :isAvailable WHERE id = :slotId")
    suspend fun updateSlotAvailability(slotId: Long, isAvailable: Boolean)
}
