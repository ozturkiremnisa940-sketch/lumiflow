package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MascotAnimal(
    val trName: String,
    val emoji: String,
    val feedPromptGenitive: String
) {
    FOX("Tilki", "🦊", "Mor Tilkini"),
    MONKEY("Maymun", "🐒", "Maymununu"),
    BEAR("Ayı", "🐻", "Ayını"),
    SQUIRREL("Sincap", "🐿️", "Sincabını"),
    PANDA("Panda", "🐼", "Pandanı"),
    RABBIT("Tavşan", "🐰", "Tavşanını");

    companion object {
        fun fromName(name: String): MascotAnimal =
            entries.firstOrNull { it.name == name } ?: FOX
    }
}

enum class MascotHomeTheme(
    val trName: String,
    val emoji: String
) {
    LAVENDER_ROOM("Lavanta Oda", "🏡"),
    FOREST_CABIN("Orman Kulübesi", "🌲"),
    CLOUD_TERRACE("Bulut Terası", "☁️"),
    FLOWER_GARDEN("Çiçek Bahçesi", "🌸");

    companion object {
        fun fromName(name: String): MascotHomeTheme =
            entries.firstOrNull { it.name == name } ?: LAVENDER_ROOM
    }
}

enum class HomeDecorItem(
    val trName: String,
    val emoji: String
) {
    LAMP("Yıldız Lamba", "💡"),
    PLANT("Bambu Saksı", "🪴"),
    CUSHION("Pofuduk Minder", "🛋️"),
    BOOKSHELF("Mini Kitaplık", "📚"),
    FAIRY_LIGHTS("Peri Işıkları", "✨");

    companion object {
        fun parseSet(csv: String): Set<HomeDecorItem> =
            csv.split(",")
                .mapNotNull { token -> entries.firstOrNull { it.name == token.trim() } }
                .toSet()

        fun toCsv(items: Set<HomeDecorItem>): String =
            items.joinToString(",") { it.name }
    }
}

enum class LumiMood(
    val trLabel: String,
    val emoji: String
) {
    CALM("Sakin & Dengeli", "🌿"),
    FOCUSED("Odaklı", "🎯"),
    GENTLE("Yumuşak", "☁️"),
    HAPPY("Mutlu", "😊"),
    SAD("Üzgün", "😢"),
    ANGRY("Kızgın", "😤"),
    EATING("Besleniyor", "🎋"),
    CELEBRATE("Kutluyor", "🎉");

    companion object {
        fun fromName(name: String): LumiMood =
            entries.firstOrNull { it.name == name } ?: CALM
    }
}

enum class FoodType(
    val trName: String,
    val emoji: String,
    val hungerGain: Int,
    val happinessGain: Int,
    val xpGain: Int
) {
    BAMBOO("Taze Bambu", "🎋", hungerGain = 20, happinessGain = 12, xpGain = 15),
    APPLE("Kırmızı Elma", "🍎", hungerGain = 30, happinessGain = 20, xpGain = 25),
    GOLDEN_STRAWBERRY("Altın Çilek", "🍓", hungerGain = 45, happinessGain = 30, xpGain = 45)
}

enum class TimeSlot(val trLabel: String) {
    MORNING("Sabah"),
    AFTERNOON("Öğleden Sonra"),
    EVENING("Akşam"),
    NIGHT("Gece");

    companion object {
        fun current(): TimeSlot {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return when (hour) {
                in 5..11 -> MORNING
                in 12..16 -> AFTERNOON
                in 17..21 -> EVENING
                else -> NIGHT
            }
        }

        fun fromName(name: String): TimeSlot =
            entries.firstOrNull { it.name == name } ?: current()
    }
}

enum class RhythmMode(
    val trTitle: String,
    val shortLabel: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val lumiMessage: String
) {
    GENTLE(
        trTitle = "Yumuşak / Düşük Enerji Modu",
        shortLabel = "15 / 5",
        focusMinutes = 15,
        breakMinutes = 5,
        lumiMessage = "Bugün enerjin biraz düşük olabilir ve bu tamamen normal. Kendini zorlamadan 15 dakikalık nazik adımlarla ilerleyelim."
    ),
    BALANCED(
        trTitle = "Dengeli Ritim",
        shortLabel = "25 / 5",
        focusMinutes = 25,
        breakMinutes = 5,
        lumiMessage = "Zihnin dengeli bir akışa hazır! 25 dakikalık sakin bir blok ve ardından 5 dakikalık tazeleyici mola harika gider."
    ),
    DEEP_FLOW(
        trTitle = "Derin Akış Modu",
        shortLabel = "45 / 10",
        focusMinutes = 45,
        breakMinutes = 10,
        lumiMessage = "Enerjin ve odağın ışıldıyor! 45 dakikalık derin akış bloğuna geçelim, arada 20-20-20 göz molalarını unutmayalım."
    );

    companion object {
        val gentleMiniTasks: List<String> = listOf(
            "Sadece 10 dakikalık eski not/kart gözden geçirme",
            "Klasör veya masaüstü dosyalarını hafifçe düzenleme",
            "Bugünün 3 maddelik mini özetini çıkarma"
        )

        fun recommend(energy: Int, focus: Int): RhythmMode = when {
            energy <= 2 || focus <= 2 -> GENTLE
            energy >= 4 && focus >= 4 -> DEEP_FLOW
            else -> BALANCED
        }

        fun fromName(name: String): RhythmMode =
            entries.firstOrNull { it.name == name } ?: BALANCED
    }
}

enum class MicroBreakType(
    val trTitle: String,
    val shortLabel: String,
    val emoji: String,
    val durationSeconds: Int,
    val subtitle: String,
    val guidanceSteps: List<String>
) {
    BREATHING(
        trTitle = "4-7-8 Sakin Nefes",
        shortLabel = "Nefes",
        emoji = "🌬️",
        durationSeconds = 45,
        subtitle = "4 sn burundan al · 7 sn tut · 8 sn yavaşça ver",
        guidanceSteps = listOf(
            "Burundan 4 saniye yumuşakça nefes al",
            "Nefesini 7 saniye rahatça tut",
            "Ağızdan 8 saniye yavaşça bırak"
        )
    ),
    STRETCH(
        trTitle = "Omuz & Boyun Gevşetme",
        shortLabel = "Esneme",
        emoji = "🧘",
        durationSeconds = 60,
        subtitle = "Omuzları geriye yuvarla, boynu nazikçe esnet",
        guidanceSteps = listOf(
            "Başını sağ omzuna doğru nazikçe eğ ve nefes al",
            "Başını sol omzuna doğru yumuşakça esnet",
            "Omuzlarını geriye doğru yavaşça 5 kez yuvarla",
            "Kollarını yukarı uzatıp sırtını ferahlat"
        )
    ),
    EYE_REST(
        trTitle = "Uzak Nokta Göz Dinlendirme",
        shortLabel = "Göz Dinlendirme",
        emoji = "👀",
        durationSeconds = 45,
        subtitle = "Ekrandan uzaklaş, en az 6 metre uzağa odaklan",
        guidanceSteps = listOf(
            "Ekrandan başını kaldır ve en az 6 metre uzağa bak",
            "Göz kapaklarını 5 kez yavaşça kırp ve nemlendir",
            "Uzak bir noktada göz kaslarını tamamen serbest bırak"
        )
    );

    companion object {
        fun fromName(name: String): MicroBreakType =
            entries.firstOrNull { it.name == name } ?: BREATHING
    }
}

enum class ReturnEase(val trLabel: String, val emoji: String) {
    EASY("Kolay", "🌿"),
    MEDIUM("Orta", "🌤️"),
    HARD("Zor", "🌊");

    companion object {
        fun fromName(name: String): ReturnEase =
            entries.firstOrNull { it.name == name } ?: EASY
    }
}

enum class TaskFilter(val trLabel: String) {
    ALL("Tümü"),
    ACTIVE("Aktif"),
    COMPLETED("Tamamlanan")
}

enum class BadgeType(
    val emoji: String,
    val trTitle: String,
    val trDescription: String,
    val targetCount: Int
) {
    FIRST_FOCUS(
        emoji = "🌱",
        trTitle = "İlk Odak Bloğu",
        trDescription = "İlk odak oturumunu tamamlama",
        targetCount = 1
    ),
    EYE_HERO(
        emoji = "👀",
        trTitle = "Ekran Molası Kahramanı",
        trDescription = "Toplam 5 kez 20-20-20 göz dinlendirme molası yapma",
        targetCount = 5
    ),
    EVENING_BALANCER(
        emoji = "🌙",
        trTitle = "Akşam Enerji Dengeleyici",
        trDescription = "Akşam saat diliminde düşük enerjiyi Yumuşak Mod ile dengeleme",
        targetCount = 1
    ),
    WEEKLY_STREAK(
        emoji = "🎀",
        trTitle = "Haftalık Ritim Serisi",
        trDescription = "Haftanın en az 5 farklı gününde odak veya mola kaydı oluşturma",
        targetCount = 5
    ),
    BREAK_MASTER(
        emoji = "🫧",
        trTitle = "Mola Ustası",
        trDescription = "Mikro molalardan sonra 5 kez \"Kolay\" geri dönüş kaydetme",
        targetCount = 5
    )
}

data class BadgeProgress(
    val type: BadgeType,
    val current: Int,
    val target: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long?
)

data class DailySummary(
    val focusMinutes: Int = 0,
    val completedSessions: Int = 0,
    val eyeRestCount: Int = 0,
    val avgEnergy: Float? = null,
    val avgFocus: Float? = null,
    val microBreakCount: Int = 0
)

data class WeeklyDayRow(
    val dateKey: String,
    val displayDate: String,
    val dayName: String,
    val shortDayName: String,
    val dominantTimeSlot: String,
    val sessionCount: Int,
    val focusMinutes: Int,
    val avgEnergy: Float?,
    val avgFocus: Float?,
    val eyeRestCount: Int,
    val microBreakCount: Int
)

data class RewardResult(
    val xpGained: Int,
    val bambooGained: Int,
    val appleGained: Int,
    val strawberryGained: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val newlyUnlockedBadges: List<BadgeType>
)

object DateUtils {
    private val trLocale = Locale("tr", "TR")

    fun todayKey(): String = formatDateKey(Calendar.getInstance().time)

    fun formatDateKey(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(date)
    }

    fun formatHoursMinutes(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return "$hours sa $mins dk"
    }

    fun formatGoalHours(goalMinutes: Int): String {
        val hours = goalMinutes / 60f
        return if (goalMinutes % 60 == 0) {
            "${goalMinutes / 60} sa"
        } else {
            String.format(Locale.US, "%.1f sa", hours)
        }
    }

    fun lastSevenDays(): List<Triple<String, String, Pair<String, String>>> {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val displayFmt = SimpleDateFormat("dd MMM", trLocale)
        val dayFmt = SimpleDateFormat("EEEE", trLocale)
        val shortDayFmt = SimpleDateFormat("EEE", trLocale)
        val cal = Calendar.getInstance()
        val result = mutableListOf<Triple<String, String, Pair<String, String>>>()
        for (i in 6 downTo 0) {
            val dayCal = cal.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_YEAR, -i)
            val date = dayCal.time
            val dayName = dayFmt.format(date).replaceFirstChar { it.titlecase(trLocale) }
            val shortName = shortDayFmt.format(date).replaceFirstChar { it.titlecase(trLocale) }
            result.add(Triple(keyFmt.format(date), displayFmt.format(date), dayName to shortName))
        }
        return result
    }
}
