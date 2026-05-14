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
    val date = instant.toString()
    return date.substring(0,10)
}