package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppNotificationEntity
import com.example.data.model.BookingEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.CraftsmanEntity
import com.example.data.model.ReviewEntity
import com.example.data.model.ScheduleSlotEntity

@Database(
    entities = [
        CraftsmanEntity::class,
        ReviewEntity::class,
        BookingEntity::class,
        ChatMessageEntity::class,
        AppNotificationEntity::class,
        ScheduleSlotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun craftsmanDao(): CraftsmanDao
    abstract fun reviewDao(): ReviewDao
    abstract fun bookingDao(): BookingDao
    abstract fun chatDao(): ChatDao
    abstract fun notificationDao(): NotificationDao
    abstract fun scheduleDao(): ScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hirfa_yemen.db"
                )
                    @Suppress("DEPRECATION")
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
