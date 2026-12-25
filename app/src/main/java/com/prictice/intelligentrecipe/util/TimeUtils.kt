package com.prictice.intelligentrecipe.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeUtils {
    private val shanghaiZone: ZoneId = ZoneId.of("Asia/Shanghai")
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun getCurrentTime(): String = LocalDateTime.now(shanghaiZone).format(dateTimeFormatter)

    fun getCurrentDate(): String = LocalDate.now(shanghaiZone).format(dateFormatter)

    fun getCurrentTimestamp(): Long = System.currentTimeMillis()

    fun stringToLong(timeStr: String): Long {
        return try {
            val normalized = timeStr.replace("T", " ").take(19)
            val ldt = LocalDateTime.parse(normalized, dateTimeFormatter)
            ldt.atZone(shanghaiZone).toInstant().toEpochMilli()
        } catch (_: Exception) {
            0L
        }
    }
}
