package com.luchowl.flybook.ui.screens

import com.luchowl.flybook.data.Flight
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightsSearchTest {
    private val flight = Flight(
        id = "flight-1",
        flightDate = 0L,
        bookingReference = "ABC123XYZ",
        bookingPlatform = "Sky Booking",
        notes = "Window seat, direct service",
    )

    @Test
    fun matchesBookingReferenceIgnoringCase() {
        assertTrue(matchesQuery(flight, "abc123"))
        assertTrue(matchesQuery(flight, "XYZ"))
    }

    @Test
    fun matchesBookingPlatformIgnoringCase() {
        assertTrue(matchesQuery(flight, "booking"))
        assertTrue(matchesQuery(flight, "SKY"))
    }

    @Test
    fun matchesNotesIgnoringCase() {
        assertTrue(matchesQuery(flight, "window"))
        assertTrue(matchesQuery(flight, "DIRECT"))
        assertFalse(matchesQuery(flight, "aisle"))
    }
}
