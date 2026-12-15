package com.luchowl.flybook.util

import com.luchowl.flybook.data.Flight
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Format {

    private val dateFmt = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun date(millis: Long): String = dateFmt.format(Date(millis))

    fun iso(millis: Long): String = isoFmt.format(Date(millis))

    fun parseIso(dateStr: String): Long? = try {
        isoFmt.parse(dateStr)?.time
    } catch (e: Exception) {
        null
    }

    fun year(millis: Long): Int =
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
            .get(Calendar.YEAR)

    fun month(millis: Long): Int =
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
            .get(Calendar.MONTH)

    fun distance(km: Double): String =
        if (km <= 0) "—"
        else "%,d km".format(Locale.getDefault(), Math.round(km))

    fun duration(minutes: Int): String {
        if (minutes <= 0) return "—"
        val h = minutes / 60
        val m = minutes % 60
        return if (h == 0) "${m}m" else if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    fun arrivalDelay(minutes: Int): String = when {
        minutes > 0 -> "$minutes min late"
        minutes < 0 -> "${-minutes.toLong()} min early"
        else -> "On time"
    }

    fun time(hour: Int, minute: Int): String =
        if (hour < 0) "—" else "%02d:%02d".format(Locale.US, hour, minute)

    fun timeInput(hour: Int, minute: Int): String =
        if (hour in 0..23 && minute in 0..59) "%02d%02d".format(Locale.US, hour, minute) else ""

    fun validTimeInput(value: String): Boolean =
        value.isEmpty() || (value.length == 4 && value.all { it in '0'..'9' } &&
            value.substring(0, 2).toInt() in 0..23 && value.substring(2, 4).toInt() in 0..59)

    fun flighteraUrl(flight: Flight): String? {
        val airportCode = flight.departureIcao.ifBlank {
            flight.departureIata.takeIf { it.length == 4 }.orEmpty()
        }
        val parts = listOf(flight.airlineName, flight.departureCity, flight.arrivalCity)
        if (parts.any { it.isBlank() } || flight.flightNumber.isBlank() || airportCode.isBlank()) return null
        fun encode(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")
        val route = parts.joinToString("-") { it.trim().replace(Regex("\\s+"), "-") }
        return "https://www.flightera.net/en/flight_details/${encode(route)}/${encode(flight.flightNumber.trim())}/${encode(airportCode.trim())}/${iso(flight.flightDate)}"
    }

    fun code(iata: String, icao: String): String =
        if (iata.isNotEmpty()) iata else if (icao.isNotEmpty()) icao else "?"
}
