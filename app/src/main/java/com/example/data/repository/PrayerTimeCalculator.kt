package com.example.data.repository

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.core.SiratCopy
import com.example.data.local.AuthenticIslamicCatalog
import com.example.data.model.AsrJuristic
import com.example.data.model.CalculationMethod
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LNG)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculatePrayerTimes(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        asrJuristic: AsrJuristic,
        copy: SiratCopy
    ): List<PrayerTimeEntry> {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd)

        val dhuhrHours = 12.0 + tzHours - longitude / 15.0 - eqTime
        val sunriseHours = dhuhrHours - hourAngle(latitude, declination, 0.833) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(latitude, declination, 0.833) / 15.0
        val fajrHours = dhuhrHours - hourAngle(latitude, declination, method.fajrAngle) / 15.0

        val asrAngle = -Math.toDegrees(
            atan(1.0 / (asrJuristic.shadowFactor + tan(Math.toRadians(kotlin.math.abs(latitude - declination)))))
        )
        val asrHours = dhuhrHours + hourAngle(latitude, declination, asrAngle) / 15.0

        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHours + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + hourAngle(latitude, declination, method.ishaAngle) / 15.0
        }

        val rawEntries = listOf(
            Triple(copy.prayerFajr, "الفجر", hoursToMinutes(fajrHours)),
            Triple(copy.prayerSunrise, "الشروق", hoursToMinutes(sunriseHours)),
            Triple(copy.prayerDhuhr, "الظهر", hoursToMinutes(dhuhrHours)),
            Triple(copy.prayerAsr, "العصر", hoursToMinutes(asrHours)),
            Triple(copy.prayerMaghrib, "المغرب", hoursToMinutes(sunsetHours)),
            Triple(copy.prayerIsha, "العشاء", hoursToMinutes(ishaHours))
        )

        val nextIdx = rawEntries.indexOfFirst { it.third > nowMinutes }.let { if (it == -1) 0 else it }

        return rawEntries.mapIndexed { idx, (name, arName, mins) ->
            PrayerTimeEntry(
                name = name,
                arabicName = arName,
                timeFormatted = formatMinutes(mins),
                minutesFromMidnight = mins,
                isNext = idx == nextIdx
            )
        }
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(
            atan2(
                cos(Math.toRadians(e)) * sin(Math.toRadians(l)),
                cos(Math.toRadians(l))
            )
        ) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val latRad = Math.toRadians(lat)
        val declRad = Math.toRadians(decl)
        val num = -sin(Math.toRadians(angle)) - sin(latRad) * sin(declRad)
        val den = cos(latRad) * cos(declRad)
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(cosVal))
    }

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(a: Double): Double {
        var res = a - 24.0 * floor(a / 24.0)
        if (res < 0) res += 24.0
        return res
    }

    private fun hoursToMinutes(hours: Double): Int {
        val normalized = fixHour(hours)
        return (normalized * 60.0).roundToInt() % 1440
    }

    private fun formatMinutes(minutesFromMidnight: Int): String {
        val m = ((minutesFromMidnight % 1440) + 1440) % 1440
        val h24 = m / 60
        val min = m % 60
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, min, amPm)
    }
}

object HijriCalendarHelper {

    private val monthNamesEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
    )

    private val monthNamesAr = listOf(
        "مُحَرَّم", "صَفَر", "رَبِيع الأَوَّل", "رَبِيع الثَّانِي",
        "جُمَادَى الأُولَى", "جُمَادَى الآخِرَة", "رَجَب", "شَعْبَان",
        "رَمَضَان", "شَوَّال", "ذُو القَعْدَة", "ذُو الحِجَّة"
    )

    fun currentHijriDate(dayOffset: Int = 0): HijriDateInfo {
        val cal = IslamicCalendar(ULocale("en@calendar=islamic-umalqura"))
        cal.add(IslamicCalendar.DAY_OF_MONTH, dayOffset)
        val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIdx = cal.get(IslamicCalendar.MONTH)
        val year = cal.get(IslamicCalendar.YEAR)

        val gregCal = Calendar.getInstance()
        gregCal.add(Calendar.DAY_OF_MONTH, dayOffset)
        val gregFormatted = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(gregCal.time)

        val monthNum = monthIdx + 1
        val upcoming = AuthenticIslamicCatalog.islamicEvents.filter {
            it.hijriMonth > monthNum || (it.hijriMonth == monthNum && it.hijriDay >= day)
        } + AuthenticIslamicCatalog.islamicEvents.filter { it.hijriMonth < monthNum }

        return HijriDateInfo(
            day = day,
            monthNumber = monthNum,
            monthNameEnglish = monthNamesEn.getOrElse(monthIdx) { "Muharram" },
            monthNameArabic = monthNamesAr.getOrElse(monthIdx) { "" },
            year = year,
            gregorianFormatted = gregFormatted,
            upcomingEvents = upcoming
        )
    }

    fun daysInMonth(year: Int, monthNumber: Int): List<Pair<Int, String>> {
        val cal = IslamicCalendar(ULocale("en@calendar=islamic-umalqura"))
        cal.set(IslamicCalendar.YEAR, year)
        cal.set(IslamicCalendar.MONTH, (monthNumber - 1).coerceIn(0, 11))
        cal.set(IslamicCalendar.DAY_OF_MONTH, 1)
        val maxDays = cal.getActualMaximum(IslamicCalendar.DAY_OF_MONTH)
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        return (1..maxDays).map { d ->
            cal.set(IslamicCalendar.DAY_OF_MONTH, d)
            d to sdf.format(cal.time)
        }
    }

    fun monthNameEnglish(monthNumber: Int): String =
        monthNamesEn.getOrElse((monthNumber - 1).coerceIn(0, 11)) { "Muharram" }

    fun monthNameArabic(monthNumber: Int): String =
        monthNamesAr.getOrElse((monthNumber - 1).coerceIn(0, 11)) { "" }
}
