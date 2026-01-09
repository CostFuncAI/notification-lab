package com.notificationlab.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Utility for formatting timestamps into human-readable relative time strings.
 */
object RelativeTimeFormatter {

    private const val SECONDS_IN_MINUTE = 60L
    private const val MINUTES_IN_HOUR = 60L
    private const val HOURS_IN_DAY = 24L

    /**
     * Formats a timestamp into a relative time string.
     *
     * Examples:
     * - "Just now" for < 1 minute
     * - "5 min ago" for < 60 minutes
     * - "2 hours ago" for same day but hours ago
     * - "Yesterday 3:45 PM" for yesterday
     * - "Jan 5, 3:45 PM" for older dates
     *
     * @param timestamp The Unix timestamp in milliseconds.
     * @return A human-readable relative time string.
     */
    fun format(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        val diffSeconds = TimeUnit.MILLISECONDS.toSeconds(diff)
        val diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diff)
        val diffHours = TimeUnit.MILLISECONDS.toHours(diff)

        val timestampCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val nowCalendar = Calendar.getInstance()

        return when {
            diffSeconds < SECONDS_IN_MINUTE -> "Just now"
            diffMinutes < MINUTES_IN_HOUR -> "$diffMinutes min ago"
            isSameDay(timestampCalendar, nowCalendar) -> "$diffHours hours ago"
            isYesterday(timestampCalendar, nowCalendar) -> {
                val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                "Yesterday ${timeFormat.format(Date(timestamp))}"
            }
            else -> {
                val dateTimeFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                dateTimeFormat.format(Date(timestamp))
            }
        }
    }

    /**
     * Gets a group label for a timestamp (for grouping history entries by day).
     *
     * Examples:
     * - "Today" for today
     * - "Yesterday" for yesterday
     * - "January 5" for older dates
     *
     * @param timestamp The Unix timestamp in milliseconds.
     * @return A group label string.
     */
    fun getGroupLabel(timestamp: Long): String {
        val timestampCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        val nowCalendar = Calendar.getInstance()

        return when {
            isSameDay(timestampCalendar, nowCalendar) -> "Today"
            isYesterday(timestampCalendar, nowCalendar) -> "Yesterday"
            isSameYear(timestampCalendar, nowCalendar) -> {
                val dateFormat = SimpleDateFormat("MMMM d", Locale.getDefault())
                dateFormat.format(Date(timestamp))
            }
            else -> {
                val dateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
                dateFormat.format(Date(timestamp))
            }
        }
    }

    /**
     * Formats a timestamp as an absolute date/time string.
     *
     * Example: "January 5, 2024, 3:45 PM"
     *
     * @param timestamp The Unix timestamp in milliseconds.
     * @return An absolute date/time string.
     */
    fun formatAbsolute(timestamp: Long): String {
        val dateTimeFormat = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault())
        return dateTimeFormat.format(Date(timestamp))
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(timestamp: Calendar, now: Calendar): Boolean {
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = now.timeInMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(timestamp, yesterday)
    }

    private fun isSameYear(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
    }
}
