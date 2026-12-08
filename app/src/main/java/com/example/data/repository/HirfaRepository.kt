package com.example.data.repository

import android.content.Context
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
import com.example.data.model.YemenCity
import com.example.data.model.YemenTimeSlots
import com.example.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class HirfaRepository(
    private val db: AppDatabase,
    private val appContext: Context
) {
    private val craftsmanDao = db.craftsmanDao()
    private val reviewDao = db.reviewDao()
    private val bookingDao = db.bookingDao()
    private val chatDao = db.chatDao()
    private val notificationDao = db.notificationDao()
    private val scheduleDao = db.scheduleDao()

    fun observeAllCraftsmen(): Flow<List<CraftsmanEntity>> = craftsmanDao.observeAllCraftsmen()
    fun observeCraftsmanById(id: Long): Flow<CraftsmanEntity?> = craftsmanDao.observeCraftsmanById(id)
    fun observeOwnCraftsmanProfile(): Flow<CraftsmanEntity?> = craftsmanDao.observeOwnCraftsmanProfile()
    fun observeReviewsForCraftsman(craftsmanId: Long): Flow<List<ReviewEntity>> = reviewDao.observeReviewsForCraftsman(craftsmanId)
    fun observeAllBookings(): Flow<List<BookingEntity>> = bookingDao.observeAllBookings()
    fun observeBookingsForCraftsman(craftsmanId: Long): Flow<List<BookingEntity>> = bookingDao.observeBookingsForCraftsman(craftsmanId)
    fun observeMessagesForCraftsman(craftsmanId: Long): Flow<List<ChatMessageEntity>> = chatDao.observeMessagesForCraftsman(craftsmanId)
    fun observeAllMessages(): Flow<List<ChatMessageEntity>> = chatDao.observeAllMessages()
    fun observeNotifications(): Flow<List<AppNotificationEntity>> = notificationDao.observeAllNotifications()
    fun observeUnreadNotificationCount(): Flow<Int> = notificationDao.observeUnreadCount()
    fun observeScheduleForCraftsman(craftsmanId: Long): Flow<List<ScheduleSlotEntity>> = scheduleDao.observeScheduleForCraftsman(craftsmanId)

    suspend fun ensureSeeded() {
        if (craftsmanDao.getCount() > 0) return

        val now = System.currentTimeMillis()
        val sampleCraftsmen = listOf(
            CraftsmanEntity(
                name = "م. طارق الأغبري",
                categoryName = CraftCategory.AUTO_MECHANIC.name,
                city = YemenCity.SANAA.titleAr,
                district = "شارع الستين الجنوبي",
                latitude = 15.3412,
                longitude = 44.1856,
                phone = "777123456",
                bio = "مهندس ميكانيكا وفحص كمبيوتر لجميع السيارات الحديثة (تويوتا، هيونداي، كيا) مع خدمة فحص ميداني عند تعطل السيارة في الطريق.",
                servicesOffered = "فحص كمبيوتر OBD2 • توضيب محركات • تغيير زيوت وفلاتر • صيانة جيربكس • إنقاذ طريق",
                hourlyRateYer = 9000,
                inspectionFeeYer = 4000,
                experienceYears = 11,
                isVerified = true,
                isEmergencyAvailable = true,
                workingDays = "السبت - الخميس",
                workingHours = "08:00 ص - 10:00 م",
                supportedPayments = "KURAIMI,FLOOSAK,JAWALI,CASH",
                ratingAverage = 4.9,
                reviewCount = 3,
                completedJobsCount = 148,
                portfolioHighlights = "فحص وتوضيب محرك لاندكروزر 2022 • برمجة حساسات هايلوكس • صيانة نظام الفرامل ABS"
            ),
            CraftsmanEntity(
                name = "أبو ماجد الحميري",
                categoryName = CraftCategory.SOLAR_TECHNICIAN.name,
                city = YemenCity.SANAA.titleAr,
                district = "شارع حدة",
                latitude = 15.3248,
                longitude = 44.1932,
                phone = "771234567",
                bio = "متخصص في تصميم وتركيب منظومات الطاقة الشمسية للمنازل والآبار، وبرمجة الإنفرترات الهجينة وبطاريات الليثيوم.",
                servicesOffered = "تركيب ألواح شمسية • برمجة إنفرتر • فحص البطاريات • صيانة قواطع الحماية",
                hourlyRateYer = 8500,
                inspectionFeeYer = 3500,
                experienceYears = 9,
                isVerified = true,
                isEmergencyAvailable = true,
                workingDays = "السبت - الخميس",
                workingHours = "08:30 ص - 08:30 م",
                supportedPayments = "KURAIMI,ONECASH,JAWALI,CASH",
                ratingAverage = 4.8,
                reviewCount = 2,
                completedJobsCount = 210,
                portfolioHighlights = "منظومة طاقة شمسية 10 كيلووات في حدة • تركيب نظام ليثيوم متكامل • صيانة محول 5KW"
            ),
            CraftsmanEntity(
                name = "فؤاد باوزير",
                categoryName = CraftCategory.AC_TECHNICIAN.name,
                city = YemenCity.ADEN.titleAr,
                district = "المنصورة",
                latitude = 12.8516,
                longitude = 44.9963,
                phone = "735445566",
                bio = "فني تكييف وتبريد معتمد في عدن، صيانة مكيفات السبليت والشباك والمركزي وتعبئة الفريون الأمريكي الأصلي.",
                servicesOffered = "تنظيف وغسيل مكيفات • تعبئة فريون R410A • تبديل كمبروسور • صيانة ثلاجات",
                hourlyRateYer = 7500,
                inspectionFeeYer = 3000,
                experienceYears = 8,
                isVerified = true,
                isEmergencyAvailable = true,
                workingDays = "طوال أيام الأسبوع",
                workingHours = "08:00 ص - 11:00 م",
                supportedPayments = "KURAIMI,FLOOSAK,ONECASH,CASH",
                ratingAverage = 4.9,
                reviewCount = 2,
                completedJobsCount = 192,
                portfolioHighlights = "تأسيس 6 مكيفات سبليت في خور مكسر • صيانة تبريد مركزي • كشف تهريب فريون بالنيتروجين"
            ),
            CraftsmanEntity(
                name = "عمر المقطري",
                categoryName = CraftCategory.HOME_ELECTRICIAN.name,
                city = YemenCity.TAIZ.titleAr,
                district = "شارع جمال",
                latitude = 13.5775,
                longitude = 44.0145,
                phone = "774889900",
                bio = "كهربائي منازل ومبانٍ سكنية، حل مشاكل الالتماس الكهربائي وتوزيع الأحمال وتأسيس الطبلونات الذكية.",
                servicesOffered = "كشف التماس كهربائي • تركيب طبلونات • تمديدات إنارة • ربط المولدات والطاقة",
                hourlyRateYer = 5500,
                inspectionFeeYer = 2500,
                experienceYears = 10,
                isVerified = true,
                isEmergencyAvailable = true,
                workingDays = "السبت - الجمعة",
                workingHours = "07:30 ص - 10:30 م",
                supportedPayments = "KURAIMI,JAWALI,CASH",
                ratingAverage = 4.7,
                reviewCount = 2,
                completedJobsCount = 165,
                portfolioHighlights = "تأسيس كهرباء فيلا دورين • معالجة هبوط الجهد في حي المسبح • تركيب قواطع حماية أوتوماتيك"
            ),
            CraftsmanEntity(
                name = "صالح السماوي",
                categoryName = CraftCategory.PLUMBER.name,
                city = YemenCity.IBB.titleAr,
                district = "شارع تعز",
                latitude = 13.9682,
                longitude = 44.1731,
                phone = "770332211",
                bio = "سباك محترف لتمديدات الشبكات الحرارية، صيانة تسربات المياه، وتركيب السخانات الشمسية ومضخات الرفع.",
                servicesOffered = "كشف تسربات المياه • تركيب مضخات • تسليك مجاري • تأسيس سباكة حرارية",
                hourlyRateYer = 5000,
                inspectionFeeYer = 2000,
                experienceYears = 12,
                isVerified = true,
                isEmergencyAvailable = false,
                workingDays = "السبت - الخميس",
                workingHours = "08:00 ص - 07:00 م",
                supportedPayments = "KURAIMI,FLOOSAK,CASH",
                ratingAverage = 4.8,
                reviewCount = 1,
                completedJobsCount = 134,
                portfolioHighlights = "تأسيس شبكة مياه حرارية • إصلاح تسرب خط رئيسي • تركيب مضخة غاطسة مع عوامة إلكترونية"
            ),
            CraftsmanEntity(
                name = "م. حسام الوصابي",
                categoryName = CraftCategory.AUTO_ELECTRICIAN.name,
                city = YemenCity.SANAA.titleAr,
                district = "الأصبحي",
                latitude = 15.3089,
                longitude = 44.2014,
                phone = "773998877",
                bio = "كهربائي سيارات متخصص في إصلاح الضفائر، الدينمو، السلف، المكيفات الكهربائية للسيارات وبرمجة المفاتيح.",
                servicesOffered = "فحص ضفيرة • إصلاح دينمو وسلف • برمجة ريموت • فحص بطارية وتهريب شحن",
                hourlyRateYer = 7000,
                inspectionFeeYer = 3000,
                experienceYears = 7,
                isVerified = false,
                isEmergencyAvailable = true,
                workingDays = "السبت - الخميس",
                workingHours = "08:30 ص - 09:30 م",
                supportedPayments = "KURAIMI,JAWALI,ONECASH,CASH",
                ratingAverage = 4.6,
                reviewCount = 1,
                completedJobsCount = 87,
                portfolioHighlights = "إعادة تأهيل ضفيرة كامري 2019 • إصلاح دينمو شحن • فحص مكيف سيارة كهربائياً"
            ),
            CraftsmanEntity(
                name = "المعلم يحيى القباطي",
                categoryName = CraftCategory.BUILDER_CONTRACTOR.name,
                city = YemenCity.MUKALLA.titleAr,
                district = "الديس",
                latitude = 14.5441,
                longitude = 49.1289,
                phone = "776554433",
                bio = "مقاول بناء وتشطيب متكامل: أعمال البلوك واللياسة والبلاط والترميمات وعزل الأسطح ضد الأمطار والحرارة.",
                servicesOffered = "بناء وترميم • تركيب سيراميك وبلاط • عزل مائي وحراري • دهانات وديكور جبس",
                hourlyRateYer = 14000,
                inspectionFeeYer = 5000,
                experienceYears = 16,
                isVerified = true,
                isEmergencyAvailable = false,
                workingDays = "السبت - الخميس",
                workingHours = "07:00 ص - 05:00 م",
                supportedPayments = "KURAIMI,ONECASH,CASH",
                ratingAverage = 4.9,
                reviewCount = 1,
                completedJobsCount = 74,
                portfolioHighlights = "تشطيب شقق سكنية في فوة • عزل أسطح بمادة الإيبوكسي • ترميم واجهات حجرية"
            ),
            CraftsmanEntity(
                name = "ناصر الحداد",
                categoryName = CraftCategory.CARPENTER_SMITH.name,
                city = YemenCity.HODEIDAH.titleAr,
                district = "شارع صنعاء",
                latitude = 14.7985,
                longitude = 42.9598,
                phone = "778112233",
                bio = "نجار وحداد ماهر لتفصيل وصيانة الأبواب الخشبية والحديدية، أقفال الأمان، ولحام الهناجر والمظلات.",
                servicesOffered = "تصليح أبواب وأقفال • لحام حديد ومظلات • تفصيل مطابخ • صيانة نوافذ ألمنيوم",
                hourlyRateYer = 6500,
                inspectionFeeYer = 2500,
                experienceYears = 13,
                isVerified = false,
                isEmergencyAvailable = false,
                workingDays = "السبت - الخميس",
                workingHours = "08:00 ص - 08:00 م",
                supportedPayments = "KURAIMI,FLOOSAK,CASH",
                ratingAverage = 4.5,
                reviewCount = 1,
                completedJobsCount = 98,
                portfolioHighlights = "تركيب مظلة سيارات • تغيير أقفال أمان تركية • تفصيل أبواب سنديان"
            )
        )

        val ids = sampleCraftsmen.map { craftsmanDao.insertCraftsman(it) }

        // Seed schedule slots for every craftsman
        ids.forEach { cId ->
            val slots = YemenTimeSlots.dayLabels.map { day ->
                ScheduleSlotEntity(
                    craftsmanId = cId,
                    dayLabel = day,
                    isAvailable = day != "الجمعة",
                    workWindow = if (day == "الخميس") "08:30 ص - 03:00 م" else "08:30 ص - 08:30 م"
                )
            }
            scheduleDao.insertSlots(slots)
        }

        // Seed realistic reviews
        val seededReviews = listOf(
            ReviewEntity(
                craftsmanId = ids[0],
                clientName = "محمد الصنعاني",
                rating = 5,
                comment = "وصل في الموعد المحدد وشخص العطل بالكمبيوتر بدقة عالية دون تكاليف زائدة. أنصح به بشدة.",
                serviceType = "فحص كمبيوتر سيارة",
                createdAt = now - 86_400_000L * 2
            ),
            ReviewEntity(
                craftsmanId = ids[0],
                clientName = "عبدالله الشامي",
                rating = 5,
                comment = "خدمة طوارئ ممتازة، أنقذ سيارتي في جولة عصر خلال 25 دقيقة.",
                serviceType = "إنقاذ طريق",
                createdAt = now - 86_400_000L * 5
            ),
            ReviewEntity(
                craftsmanId = ids[0],
                clientName = "سعيد الذماري",
                rating = 5,
                comment = "شغل نظيف وأمانة في القطع، وتم الدفع عبر الكريمي بكل سهولة.",
                serviceType = "صيانة محرك",
                createdAt = now - 86_400_000L * 9
            ),
            ReviewEntity(
                craftsmanId = ids[1],
                clientName = "أحمد الآنسي",
                rating = 5,
                comment = "ضبط برمجة الإنفرتر والبطاريات وأصبحت المنظومة تعمل بكفاءة طوال الليل.",
                serviceType = "برمجة منظومة شمسية",
                createdAt = now - 86_400_000L * 3
            ),
            ReviewEntity(
                craftsmanId = ids[1],
                clientName = "هدى العولقي",
                rating = 5,
                comment = "التزام ممتاز بالمواعيد وشرح واضح لكيفية الحفاظ على البطاريات.",
                serviceType = "فحص ألواح",
                createdAt = now - 86_400_000L * 7
            ),
            ReviewEntity(
                craftsmanId = ids[2],
                clientName = "خالد العدني",
                rating = 5,
                comment = "غسيل وتعبئة فريون أصلية، المكيف عاد يبرد مثل الجديد في حر عدن!",
                serviceType = "صيانة مكيف سبليت",
                createdAt = now - 86_400_000L * 1
            ),
            ReviewEntity(
                craftsmanId = ids[2],
                clientName = "أمير السقاف",
                rating = 5,
                comment = "محترم وسريع في الإنجاز والسعر مطابق للمتفق عليه في التطبيق.",
                serviceType = "تنظيف مكيفات",
                createdAt = now - 86_400_000L * 4
            ),
            ReviewEntity(
                craftsmanId = ids[3],
                clientName = "وليد التعزي",
                rating = 5,
                comment = "حل مشكلة التماس كان يطفي الكهرباء كل يوم، بارك الله فيه.",
                serviceType = "كشف التماس كهربائي",
                createdAt = now - 86_400_000L * 6
            ),
            ReviewEntity(
                craftsmanId = ids[3],
                clientName = "سامي الشرعبي",
                rating = 4,
                comment = "عمل جيد ومرتب جداً في تركيب الطبلون الجديد.",
                serviceType = "تركيب طبلون",
                createdAt = now - 86_400_000L * 12
            ),
            ReviewEntity(
                craftsmanId = ids[4],
                clientName = "مازن الإبي",
                rating = 5,
                comment = "اكتشف التسرب بدون تكسير عشوائي ووفر علينا الكثير.",
                serviceType = "كشف تسربات",
                createdAt = now - 86_400_000L * 3
            ),
            ReviewEntity(
                craftsmanId = ids[5],
                clientName = "ياسر الحرازي",
                rating = 5,
                comment = "ممتاز في كهرباء السيارات الحديثة وحل مشكلة التهريب.",
                serviceType = "فحص ضفيرة",
                createdAt = now - 86_400_000L * 4
            ),
            ReviewEntity(
                craftsmanId = ids[6],
                clientName = "سالم الكثيري",
                rating = 5,
                comment = "دقة في المواعيد وجودة عالية في عزل السطح.",
                serviceType = "عزل سطح",
                createdAt = now - 86_400_000L * 8
            ),
            ReviewEntity(
                craftsmanId = ids[7],
                clientName = "جمال التهامي",
                rating = 5,
                comment = "لحام متين وسرعة في تركيب الباب الحديدي.",
                serviceType = "لحام وصيانة باب",
                createdAt = now - 86_400_000L * 5
            )
        )
        reviewDao.insertReviews(seededReviews)

        // Seed initial sample booking & chat message so user sees live features immediately
        bookingDao.insertBookings(
            listOf(
                BookingEntity(
                    craftsmanId = ids[0],
                    craftsmanName = sampleCraftsmen[0].name,
                    craftsmanCategory = CraftCategory.AUTO_MECHANIC.titleAr,
                    clientName = "أنت (عميل)",
                    clientPhone = "777000111",
                    serviceDescription = "فحص كمبيوتر سيارة تويوتا كورولا وإصلاح اهتزاز المحرك",
                    scheduledDate = "اليوم",
                    scheduledTimeSlot = "03:30 عصراً",
                    city = YemenCity.SANAA.titleAr,
                    addressDetails = "صنعاء - شارع حدة جوار جولة المصباحي",
                    latitude = 15.3248,
                    longitude = 44.1932,
                    isUrgent = false,
                    estimatedPriceYer = 9000,
                    paymentMethodName = PaymentMethod.KURAIMI.name,
                    paymentReference = "KR-88412",
                    paymentStatus = "مدفوع عبر الكريمي",
                    statusName = BookingStatus.CONFIRMED.name,
                    createdAt = now - 3_600_000L * 4
                ),
                BookingEntity(
                    craftsmanId = ids[2],
                    craftsmanName = sampleCraftsmen[2].name,
                    craftsmanCategory = CraftCategory.AC_TECHNICIAN.titleAr,
                    clientName = "أنت (عميل)",
                    clientPhone = "777000111",
                    serviceDescription = "غسيل وتعبئة فريون مكيف سبليت 2 طن",
                    scheduledDate = "أمس",
                    scheduledTimeSlot = "10:30 صباحاً",
                    city = YemenCity.ADEN.titleAr,
                    addressDetails = "عدن - المنصورة بلوك 14",
                    latitude = 12.8516,
                    longitude = 44.9963,
                    isUrgent = false,
                    estimatedPriceYer = 7500,
                    paymentMethodName = PaymentMethod.CASH.name,
                    paymentStatus = "نقداً عند الإنجاز",
                    statusName = BookingStatus.COMPLETED.name,
                    hasReviewed = false,
                    createdAt = now - 86_400_000L
                )
            )
        )

        chatDao.insertMessages(
            listOf(
                ChatMessageEntity(
                    craftsmanId = ids[0],
                    craftsmanName = sampleCraftsmen[0].name,
                    senderRole = "CLIENT",
                    messageText = "السلام عليكم يا مهندس، هل متاح لفحص سيارة تويوتا كورولا في شارع حدة؟",
                    timestamp = now - 3_600_000L * 5,
                    isRead = true
                ),
                ChatMessageEntity(
                    craftsmanId = ids[0],
                    craftsmanName = sampleCraftsmen[0].name,
                    senderRole = "CRAFTSMAN",
                    messageText = "وعليكم السلام ورحمة الله، حياك الله! نعم متاح الساعة 3:30 عصراً ومعي جهاز الفحص المتكامل.",
                    timestamp = now - 3_600_000L * 4,
                    isRead = true
                )
            )
        )

        notificationDao.insertNotification(
            AppNotificationEntity(
                title = "تم تأكيد موعدك مع ${sampleCraftsmen[0].name}",
                body = "الموعد مؤكد اليوم الساعة 03:30 عصراً في شارع حدة. يمكنك متابعة المسار أو مراسلة المهندس.",
                category = "BOOKING",
                targetCraftsmanId = ids[0],
                isRead = false,
                timestamp = now - 1_800_000L
            )
        )
    }

    suspend fun createBooking(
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
        paymentReference: String
    ): Long {
        val urgentExtra = if (isUrgent) 2500 else 0
        val estimatedTotal = craftsman.hourlyRateYer + urgentExtra
        val payStatus = when {
            !paymentMethod.isElectronic -> "نقداً عند الإنجاز"
            paymentReference.isNotBlank() -> "مدفوع إلكترونياً (${paymentMethod.titleAr})"
            else -> "بانتظار إشعار التحويل (${paymentMethod.titleAr})"
        }

        val booking = BookingEntity(
            craftsmanId = craftsman.id,
            craftsmanName = craftsman.name,
            craftsmanCategory = CraftCategory.fromName(craftsman.categoryName).titleAr,
            clientName = clientName.ifBlank { "عميل حرفي اليمن" },
            clientPhone = clientPhone,
            serviceDescription = serviceDescription,
            scheduledDate = scheduledDate,
            scheduledTimeSlot = scheduledTimeSlot,
            city = city,
            addressDetails = addressDetails,
            latitude = latitude,
            longitude = longitude,
            isUrgent = isUrgent,
            estimatedPriceYer = estimatedTotal,
            paymentMethodName = paymentMethod.name,
            paymentReference = paymentReference,
            paymentStatus = payStatus,
            statusName = BookingStatus.PENDING.name
        )

        val bookingId = bookingDao.insertBooking(booking)

        val urgentTag = if (isUrgent) " [طلب طوارئ عاجل]" else ""
        val notifTitle = "طلب خدمة جديد$urgentTag"
        val notifBody = "تم إرسال طلبك إلى ${craftsman.name} بتاريخ $scheduledDate ($scheduledTimeSlot) - $city ($addressDetails)"
        notificationDao.insertNotification(
            AppNotificationEntity(
                title = notifTitle,
                body = notifBody,
                category = "BOOKING",
                targetCraftsmanId = craftsman.id,
                isRead = false
            )
        )

        NotificationHelper.showInstantAlert(
            context = appContext,
            notificationId = (bookingId % Int.MAX_VALUE).toInt() + 1000,
            title = notifTitle,
            body = notifBody
        )

        // Also drop an initial automated confirmation message in chat
        chatDao.insertMessage(
            ChatMessageEntity(
                craftsmanId = craftsman.id,
                craftsmanName = craftsman.name,
                senderRole = "CLIENT",
                messageText = "تم إرسال طلب حجز: $serviceDescription • الموعد: $scheduledDate ($scheduledTimeSlot) • الموقع: $addressDetails",
                attachmentLabel = "موقع الخدمة: $city",
                isRead = true
            )
        )

        return bookingId
    }

    suspend fun updateBookingStatus(booking: BookingEntity, newStatus: BookingStatus) {
        bookingDao.updateBookingStatus(booking.id, newStatus.name)
        if (newStatus == BookingStatus.COMPLETED) {
            craftsmanDao.incrementCompletedJobs(booking.craftsmanId)
        }

        val title = when (newStatus) {
            BookingStatus.CONFIRMED -> "تم قبول وتأكيد الحجز"
            BookingStatus.IN_PROGRESS -> "بدأ الحرفي تنفيذ الخدمة"
            BookingStatus.COMPLETED -> "اكتملت الخدمة بنجاح — قيّم الآن"
            BookingStatus.CANCELLED -> "تم إلغاء الحجز"
            BookingStatus.PENDING -> "تحديث حالة الحجز"
        }
        val body = "${booking.craftsmanName}: حالة طلب (${booking.serviceDescription.take(40)}) أصبحت ${newStatus.titleAr}"
        notificationDao.insertNotification(
            AppNotificationEntity(
                title = title,
                body = body,
                category = "BOOKING",
                targetCraftsmanId = booking.craftsmanId
            )
        )
        NotificationHelper.showInstantAlert(
            context = appContext,
            notificationId = (booking.id.toInt() * 31) + newStatus.ordinal,
            title = title,
            body = body
        )
    }

    suspend fun submitReview(
        craftsmanId: Long,
        clientName: String,
        rating: Int,
        comment: String,
        serviceType: String,
        bookingId: Long? = null
    ) {
        val review = ReviewEntity(
            craftsmanId = craftsmanId,
            clientName = clientName.ifBlank { "عميل موثق" },
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            serviceType = serviceType.ifBlank { "خدمة مهنية" },
            isVerifiedBooking = bookingId != null
        )
        reviewDao.insertReview(review)
        if (bookingId != null) {
            bookingDao.markBookingReviewed(bookingId)
        }

        val allReviews = reviewDao.getReviewsForCraftsman(craftsmanId)
        val count = allReviews.size
        val avg = if (count > 0) {
            ((allReviews.sumOf { it.rating }.toDouble() / count) * 10.0).roundToInt() / 10.0
        } else {
            5.0
        }
        craftsmanDao.updateRatingSummary(craftsmanId, avg, count)

        val craftsman = craftsmanDao.getCraftsmanById(craftsmanId)
        val notifTitle = "تقييم جديد (${rating} نجوم)"
        val notifBody = "أضاف ${review.clientName} تقييماً عاماً لحساب ${craftsman?.name ?: "الحرفي"}"
        notificationDao.insertNotification(
            AppNotificationEntity(
                title = notifTitle,
                body = notifBody,
                category = "REVIEW",
                targetCraftsmanId = craftsmanId
            )
        )
    }

    suspend fun registerOrUpdateCraftsman(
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
    ): Long {
        val paymentString = supportedPayments.joinToString(",") { it.name }.ifBlank { PaymentMethod.CASH.name }
        val existing = existingId?.let { craftsmanDao.getCraftsmanById(it) }
        val entity = if (existing != null) {
            existing.copy(
                name = name.trim(),
                categoryName = category.name,
                city = city,
                district = district.trim(),
                latitude = latitude,
                longitude = longitude,
                phone = phone.trim(),
                bio = bio.trim(),
                servicesOffered = servicesOffered.trim(),
                hourlyRateYer = hourlyRateYer,
                inspectionFeeYer = inspectionFeeYer,
                experienceYears = experienceYears,
                isEmergencyAvailable = isEmergencyAvailable,
                workingDays = workingDays,
                workingHours = workingHours,
                supportedPayments = paymentString,
                avatarUri = avatarUri ?: existing.avatarUri,
                portfolioHighlights = portfolioHighlights.trim(),
                isOwnProfile = true
            )
        } else {
            CraftsmanEntity(
                name = name.trim(),
                categoryName = category.name,
                city = city,
                district = district.trim(),
                latitude = latitude,
                longitude = longitude,
                phone = phone.trim(),
                bio = bio.trim(),
                servicesOffered = servicesOffered.trim(),
                hourlyRateYer = hourlyRateYer,
                inspectionFeeYer = inspectionFeeYer,
                experienceYears = experienceYears,
                isVerified = false,
                isEmergencyAvailable = isEmergencyAvailable,
                workingDays = workingDays,
                workingHours = workingHours,
                supportedPayments = paymentString,
                ratingAverage = 5.0,
                reviewCount = 0,
                completedJobsCount = 0,
                avatarUri = avatarUri,
                portfolioHighlights = portfolioHighlights.trim(),
                isOwnProfile = true
            )
        }

        val id = if (existing != null) {
            craftsmanDao.updateCraftsman(entity)
            existing.id
        } else {
            val newId = craftsmanDao.insertCraftsman(entity)
            val slots = YemenTimeSlots.dayLabels.map { day ->
                ScheduleSlotEntity(
                    craftsmanId = newId,
                    dayLabel = day,
                    isAvailable = day != "الجمعة",
                    workWindow = workingHours
                )
            }
            scheduleDao.insertSlots(slots)
            newId
        }

        val title = if (existing != null) "تم تحديث ملفك المهني" else "تم نشر ملفك المهني للجمهور!"
        val body = "أصبح ملف ${entity.name} (${category.titleAr}) ظاهراً للعملاء في $city - $district"
        notificationDao.insertNotification(
            AppNotificationEntity(
                title = title,
                body = body,
                category = "ALERT",
                targetCraftsmanId = id
            )
        )
        NotificationHelper.showInstantAlert(appContext, 5001, title, body)
        return id
    }

    suspend fun sendChatMessage(
        craftsman: CraftsmanEntity,
        senderRole: String,
        messageText: String,
        attachmentLabel: String? = null
    ) {
        val msg = ChatMessageEntity(
            craftsmanId = craftsman.id,
            craftsmanName = craftsman.name,
            senderRole = senderRole,
            messageText = messageText.trim(),
            attachmentLabel = attachmentLabel,
            isRead = true
        )
        chatDao.insertMessage(msg)

        // If the user is chatting as CLIENT with a directory craftsman (not own profile),
        // provide a quick realistic local response so two-way chat is immediately demonstrable.
        if (senderRole == "CLIENT" && !craftsman.isOwnProfile) {
            CoroutineScope(Dispatchers.IO).launch {
                delay(1100L)
                val autoReplyText = when {
                    messageText.contains("موقع") || messageText.contains("عنوان") ->
                        "أبشر، وصلني الموقع في ${craftsman.city}، أنا قريب من ${craftsman.district} ويمكنني الوصول في الموعد المحدد."
                    messageText.contains("سعر") || messageText.contains("تكلفة") || messageText.contains("كم") ->
                        "تكلفة المعاينة المبدئية ${craftsman.inspectionFeeYer} ريال يمني وسعر الساعة ${craftsman.hourlyRateYer} ريال، ونقبل الدفع عبر الكريمي أو نقداً."
                    messageText.contains("متاح") || messageText.contains("اليوم") || messageText.contains("موعد") ->
                        "نعم متاح إن شاء الله حسب جدول المواعيد (${craftsman.workingHours})، يمكنك تأكيد الحجز من الملف الشخصي."
                    else ->
                        "تم استلام رسالتك، حياك الله! معك ${craftsman.name}. هل ترغب في تأكيد الموعد أو إرسال تفاصيل أكثر عن العطل؟"
                }
                chatDao.insertMessage(
                    ChatMessageEntity(
                        craftsmanId = craftsman.id,
                        craftsmanName = craftsman.name,
                        senderRole = "CRAFTSMAN",
                        messageText = autoReplyText,
                        isRead = false
                    )
                )
                val notifTitle = "رسالة جديدة من ${craftsman.name}"
                notificationDao.insertNotification(
                    AppNotificationEntity(
                        title = notifTitle,
                        body = autoReplyText,
                        category = "CHAT",
                        targetCraftsmanId = craftsman.id
                    )
                )
                NotificationHelper.showInstantAlert(
                    context = appContext,
                    notificationId = 3000 + craftsman.id.toInt(),
                    title = notifTitle,
                    body = autoReplyText
                )
            }
        }
    }

    suspend fun simulateIncomingClientRequest(targetCraftsman: CraftsmanEntity) {
        val city = YemenCity.fromTitle(targetCraftsman.city)
        val district = city.sampleDistricts.firstOrNull() ?: targetCraftsman.district
        val incomingBooking = BookingEntity(
            craftsmanId = targetCraftsman.id,
            craftsmanName = targetCraftsman.name,
            craftsmanCategory = CraftCategory.fromName(targetCraftsman.categoryName).titleAr,
            clientName = "عميل جديد - فؤاد اليافعي",
            clientPhone = "775443322",
            serviceDescription = "طلب صيانة عاجل: فحص وإصلاح فوري في الموقع",
            scheduledDate = "اليوم",
            scheduledTimeSlot = "05:30 مساءً",
            city = targetCraftsman.city,
            addressDetails = "${targetCraftsman.city} - $district",
            latitude = city.latitude,
            longitude = city.longitude,
            isUrgent = true,
            estimatedPriceYer = targetCraftsman.hourlyRateYer + 2500,
            paymentMethodName = PaymentMethod.FLOOSAK.name,
            paymentReference = "FL-${(1000..9999).random()}",
            paymentStatus = "مدفوع عبر فلوسك",
            statusName = BookingStatus.PENDING.name
        )
        val bookingId = bookingDao.insertBooking(incomingBooking)
        val title = "تنبيه دفع فوري: طلب عميل جديد!"
        val body = "طلب عاجل من فؤاد اليافعي في ${targetCraftsman.city} - $district (مدفوع عبر فلوسك). بادر بالقبول الآن!"
        notificationDao.insertNotification(
            AppNotificationEntity(
                title = title,
                body = body,
                category = "BOOKING",
                targetCraftsmanId = targetCraftsman.id
            )
        )
        NotificationHelper.showInstantAlert(
            context = appContext,
            notificationId = 8000 + bookingId.toInt(),
            title = title,
            body = body
        )
    }

    suspend fun toggleScheduleSlot(slotId: Long, isAvailable: Boolean) {
        scheduleDao.updateSlotAvailability(slotId, isAvailable)
    }

    suspend fun markConversationRead(craftsmanId: Long) {
        chatDao.markConversationRead(craftsmanId)
    }

    suspend fun markAllNotificationsRead() {
        notificationDao.markAllRead()
    }
}
