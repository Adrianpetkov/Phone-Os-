package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object OsosTimeUtils {
    // Dynamically uses the device's actual timezone (India, Bulgaria, US, etc.)
    val deviceTimeZone: TimeZone
        get() = TimeZone.getDefault()

    fun getDeviceTime(pattern: String, locale: Locale = Locale.getDefault()): String {
        val sdf = SimpleDateFormat(pattern, locale).apply {
            timeZone = deviceTimeZone
        }
        return sdf.format(Date())
    }

    fun formatDateDevice(date: Date, pattern: String, locale: Locale = Locale.getDefault()): String {
        val sdf = SimpleDateFormat(pattern, locale).apply {
            timeZone = deviceTimeZone
        }
        return sdf.format(date)
    }

    // Friendly city and country name according to the phone's current timezone
    fun getDeviceCity(): String {
        val tz = deviceTimeZone
        val id = tz.id
        return when {
            id.contains("Kolkata", ignoreCase = true) || id.contains("Calcutta", ignoreCase = true) || id.contains("India", ignoreCase = true) || id.contains("IST", ignoreCase = true) -> "Индия (Колката)"
            id.contains("Delhi", ignoreCase = true) -> "Индия (Делхи)"
            id.contains("Mumbai", ignoreCase = true) || id.contains("Bombay", ignoreCase = true) -> "Индия (Мумбай)"
            id.contains("Bangalore", ignoreCase = true) || id.contains("Bengaluru", ignoreCase = true) -> "Индия (Бангалор)"
            id.contains("Chennai", ignoreCase = true) || id.contains("Madras", ignoreCase = true) -> "Индия (Ченай)"
            id.contains("Sofia", ignoreCase = true) || id.contains("Bulgaria", ignoreCase = true) -> "София"
            id.contains("London", ignoreCase = true) || id.contains("GB", ignoreCase = true) -> "Лондон"
            id.contains("Berlin", ignoreCase = true) || id.contains("Germany", ignoreCase = true) -> "Берлин"
            id.contains("Paris", ignoreCase = true) || id.contains("France", ignoreCase = true) -> "Париж"
            id.contains("New_York", ignoreCase = true) -> "Ню Йорк"
            id.contains("Los_Angeles", ignoreCase = true) -> "Лос Анджелис"
            id.contains("Chicago", ignoreCase = true) -> "Чикаго"
            id.contains("Tokyo", ignoreCase = true) || id.contains("Japan", ignoreCase = true) -> "Токио"
            id.contains("Dubai", ignoreCase = true) -> "Дубай"
            id.contains("Athens", ignoreCase = true) || id.contains("Greece", ignoreCase = true) -> "Атина"
            id.contains("Bucharest", ignoreCase = true) || id.contains("Romania", ignoreCase = true) -> "Букурещ"
            id.contains("Istanbul", ignoreCase = true) || id.contains("Turkey", ignoreCase = true) -> "Истанбул"
            id.contains("Rome", ignoreCase = true) || id.contains("Italy", ignoreCase = true) -> "Рим"
            id.contains("Madrid", ignoreCase = true) || id.contains("Spain", ignoreCase = true) -> "Мадрид"
            id.contains("Sydney", ignoreCase = true) || id.contains("Australia", ignoreCase = true) -> "Сидни"
            id.contains("Singapore", ignoreCase = true) -> "Сингапур"
            id.contains("Cairo", ignoreCase = true) || id.contains("Egypt", ignoreCase = true) -> "Кайро"
            id.contains("Toronto", ignoreCase = true) -> "Торонто"
            else -> {
                val segment = id.substringAfterLast('/').replace('_', ' ')
                if (segment.isNotEmpty() && segment != id) segment else id
            }
        }
    }

    // Dynamic badge showing current phone timezone and offset (e.g., Индия (Колката) • UTC+5:30)
    fun getDeviceTimezoneLabel(): String {
        val tz = deviceTimeZone
        val offsetMs = tz.getOffset(System.currentTimeMillis())
        val totalMinutes = offsetMs / (1000 * 60)
        val hours = totalMinutes / 60
        val mins = kotlin.math.abs(totalMinutes % 60)
        val offsetStr = if (mins > 0) {
            String.format(Locale.US, "UTC%+d:%02d", hours, mins)
        } else {
            String.format(Locale.US, "UTC%+d", hours)
        }

        val city = getDeviceCity()
        return "$city • $offsetStr"
    }

    // Common consistent temperature string across all widgets (Lock screen, Desktop, Quick Settings)
    const val COMMON_WEATHER_TEMP: String = "22°C"
    const val COMMON_WEATHER_CONDITION: String = "Слънчево"

    // Backward-compatible calls redirected to real device time
    val SOFIA_TIME_ZONE: TimeZone
        get() = deviceTimeZone

    val BG_LOCALE: Locale
        get() = Locale.getDefault()

    fun getSofiaTime(pattern: String, locale: Locale = Locale.getDefault()): String {
        return getDeviceTime(pattern, locale)
    }

    fun formatDateSofia(date: Date, pattern: String, locale: Locale = Locale.getDefault()): String {
        return formatDateDevice(date, pattern, locale)
    }
}
