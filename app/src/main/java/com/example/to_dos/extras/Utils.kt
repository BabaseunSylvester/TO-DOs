package com.example.to_dos.extras


import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import kotlin.time.ExperimentalTime

//@OptIn(ExperimentalTime::class)
//fun Long?.toCurrentTimeZone(): Long {
//    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
//    return formatter.format(Date(this ?: System.currentTimeMillis())).toLongOrNull() ?: 0L
//}

fun convertTimeToString(hour: Int, min: Int): String {
    val minString = if (min in 0..9) "0$min" else "$min"
    return "$hour:$minString"
}


@OptIn(ExperimentalTime::class)
fun Long?.toCurrentTimeZoneString(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(this ?: System.currentTimeMillis()))
}

fun LocalDateTime?.toCurrentTimeZoneString(): String {
    val long = this?.toMillisecondLong()
    return long.toCurrentTimeZoneString()
}

fun Long?.toLocalDateTime(): LocalDateTime = LocalDateTime.ofInstant(
    java.time.Instant.ofEpochMilli(this ?: 0L),
    ZoneId.systemDefault()
)

fun String.toLocalDateTime(): LocalDateTime {
    val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    return LocalDateTime.parse(this, formatter)
}


fun LocalDateTime?.toMillisecondLong(): Long = this?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli() ?: 0L



@OptIn(ExperimentalTime::class)
fun LocalDateTime?.toFormattedDateString(): String {
    val date = this.toCurrentTimeZoneString().substring(0,10)
    val day = date.substring(8,10)
    val formattedDay = if(day.startsWith('0')) date[1] else day
    val formattedMonth = when(date.substring(5,7)) {
        "01" -> "Jan"
        "02" -> "Feb"
        "03" -> "Mar"
        "04" -> "Apr"
        "05" -> "May"
        "06" -> "Jun"
        "07" -> "Jul"
        "08" -> "Aug"
        "09" -> "Sept"
        "10" -> "Oct"
        "11" -> "Nov"
        else -> "Dec"
    }
    val year = date.substring(0,4)
    val formattedDate = "$formattedDay $formattedMonth, $year"
    return formattedDate
}