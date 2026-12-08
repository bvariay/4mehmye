package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Carpenter
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

enum class CraftCategory(
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val defaultRateYer: Int
) {
    AUTO_MECHANIC(
        titleAr = "مهندس سيارات",
        subtitleAr = "فحص كمبيوتر، ميكانيكا، توضيب محركات",
        icon = Icons.Filled.DirectionsCar,
        defaultRateYer = 8000
    ),
    AUTO_ELECTRICIAN(
        titleAr = "كهربائي سيارات",
        subtitleAr = "ضفيرة، دينمو، سلف، برمجة أعطال",
        icon = Icons.Filled.ElectricCar,
        defaultRateYer = 6500
    ),
    HOME_ELECTRICIAN(
        titleAr = "كهربائي منازل",
        subtitleAr = "تمديدات، طبلونات، صيانة التماس",
        icon = Icons.Filled.Bolt,
        defaultRateYer = 5000
    ),
    PLUMBER(
        titleAr = "سباك",
        subtitleAr = "تأسيس سباكة، تسربات، خزانات ومضخات",
        icon = Icons.Filled.Plumbing,
        defaultRateYer = 5000
    ),
    BUILDER_CONTRACTOR(
        titleAr = "بناء ومقاول",
        subtitleAr = "عظم، تشطيب، ترميم، بلاط وديكور",
        icon = Icons.Filled.Apartment,
        defaultRateYer = 12000
    ),
    AC_TECHNICIAN(
        titleAr = "فني تكييف وتبريد",
        subtitleAr = "تعبئة فريون، تنظيف، صيانة سبليت وثلاجات",
        icon = Icons.Filled.AcUnit,
        defaultRateYer = 6000
    ),
    SOLAR_TECHNICIAN(
        titleAr = "فني طاقة شمسية",
        subtitleAr = "تركيب ألواح، إنفرترات، صيانة بطاريات",
        icon = Icons.Filled.WbSunny,
        defaultRateYer = 7500
    ),
    CARPENTER_SMITH(
        titleAr = "نجار وحداد",
        subtitleAr = "أبواب، شبابيك، لحام، أعمال ألمنيوم وخشب",
        icon = Icons.Filled.Carpenter,
        defaultRateYer = 7000
    );

    companion object {
        fun fromName(raw: String): CraftCategory =
            entries.firstOrNull { it.name == raw } ?: HOME_ELECTRICIAN
    }
}

enum class YemenCity(
    val titleAr: String,
    val sampleDistricts: List<String>,
    val latitude: Double,
    val longitude: Double
) {
    SANAA("صنعاء", listOf("شارع حدة", "الستين الجنوبي", "التحرير", "الزبيري", "عطان", "الأصبحي"), 15.3694, 44.1910),
    ADEN("عدن", listOf("المنصورة", "كريتر", "خور مكسر", "الشيخ عثمان", "المعلا", "إنماء"), 12.7855, 45.0187),
    TAIZ("تعز", listOf("شارع جمال", "الحوبان", "المسبح", "عصيفرة", "الروضة"), 13.5789, 44.0178),
    IBB("إب", listOf("شارع تعز", "العدين", "المعاين", "الدائري"), 13.9759, 44.1709),
    MUKALLA("المكلا", listOf("الديس", "فوة", "الشرج", "روكب"), 14.5425, 49.1242),
    HODEIDAH("الحديدة", listOf("شارع صنعاء", "الميناء", "الربصة", "الحالي"), 14.7979, 42.9545),
    DHAMAR("ذمار", listOf("شارع رداع", "وسط المدينة", "الهرم"), 14.5426, 44.4051),
    MARIB("مأرب", listOf("المجمع", "شارع الأربعين", "الروضة"), 15.4622, 45.3264);

    companion object {
        fun fromTitle(title: String): YemenCity =
            entries.firstOrNull { it.titleAr == title || it.name == title } ?: SANAA
    }
}

enum class PaymentMethod(
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val isElectronic: Boolean
) {
    KURAIMI(
        titleAr = "بنك الكريمي (حساب / مفلوس)",
        subtitleAr = "تحويل فوري عبر تطبيق الكريمي جوال",
        icon = Icons.Filled.AccountBalance,
        isElectronic = true
    ),
    FLOOSAK(
        titleAr = "محفظة فلوسك",
        subtitleAr = "دفع إلكتروني سريع برقم المحفظة",
        icon = Icons.Filled.PhoneAndroid,
        isElectronic = true
    ),
    JAWALI(
        titleAr = "محفظة جوالي",
        subtitleAr = "دفع إلكتروني عبر شبكة جوالي",
        icon = Icons.Filled.PhoneAndroid,
        isElectronic = true
    ),
    ONECASH(
        titleAr = "محفظة ون كاش",
        subtitleAr = "دفع وتحويل فوري عبر ون كاش",
        icon = Icons.Filled.PhoneAndroid,
        isElectronic = true
    ),
    CASH(
        titleAr = "نقداً عند الإنجاز",
        subtitleAr = "الدفع المباشر بعد فحص العمل ورضاك",
        icon = Icons.Filled.Payments,
        isElectronic = false
    );

    companion object {
        fun fromName(raw: String): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class BookingStatus(val titleAr: String) {
    PENDING("بانتظار التأكيد"),
    CONFIRMED("موعد مؤكد"),
    IN_PROGRESS("جاري التنفيذ"),
    COMPLETED("مكتمل"),
    CANCELLED("ملغى");

    companion object {
        fun fromName(raw: String): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

object YemenTimeSlots {
    val defaultSlots = listOf(
        "08:30 صباحاً",
        "10:30 صباحاً",
        "01:00 ظهراً",
        "03:30 عصراً",
        "05:30 مساءً",
        "08:00 مساءً (طوارئ)"
    )

    val dayLabels = listOf(
        "السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"
    )
}
