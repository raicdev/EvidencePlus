package bio.rai.evidencePlus.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeUtil {
    private val timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z")
    private val lineFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun formatTimestamp(epochMillis: Long, zoneId: ZoneId): String {
        val zoned = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        return "${zoned.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)} (${zoned.format(timeFormatter)})"
    }

    fun formatLineTime(epochMillis: Long, zoneId: ZoneId): String {
        val zoned = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        return zoned.format(lineFormatter)
    }
}
