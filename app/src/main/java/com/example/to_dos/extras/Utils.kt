package com.example.to_dos.extras

import android.os.Build
import java.time.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun dateToString(date: LocalDate): String {
    val formattedDate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        date.toString()
        //    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    } else {
        TODO("VERSION.SDK_INT < O")
    }

    return formattedDate
}



@OptIn(ExperimentalTime::class)
fun Long?.toFormattedDateString(): String {
    val instant = Instant.fromEpochMilliseconds(this ?: System.currentTimeMillis().plus(3600000))
    val date = instant.toString().substring(0,10)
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