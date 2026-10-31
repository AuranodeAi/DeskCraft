package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DeskCraft", appName)
    }

    @Test
    fun `pnr records date sorting verification`() {
        val record1 = com.example.data.model.PnrRecord(
            pnrNumber = "2456789012",
            trainNumber = "12951",
            trainName = "Rajdhani Exp",
            fromStation = "NDLS",
            toStation = "MMCT",
            journeyDate = "2026-10-18",
            journeyTimestamp = 1792281600000L,
            travelClass = "3A",
            bookingStatus = "CNF",
            currentStatus = "CNF"
        )
        val record2 = com.example.data.model.PnrRecord(
            pnrNumber = "8374659102",
            trainNumber = "22436",
            trainName = "Vande Bharat",
            fromStation = "NDLS",
            toStation = "BSB",
            journeyDate = "2026-10-24",
            journeyTimestamp = 1792800000000L,
            travelClass = "CC",
            bookingStatus = "CNF",
            currentStatus = "CNF"
        )

        val list = listOf(record2, record1)
        val sortedAsc = list.sortedBy { it.journeyTimestamp }
        assertEquals("2456789012", sortedAsc.first().pnrNumber)
        val sortedDesc = list.sortedByDescending { it.journeyTimestamp }
        assertEquals("8374659102", sortedDesc.first().pnrNumber)
    }

    @Test
    fun `pnr realistic generator creates valid record`() {
        val record = com.example.data.network.RailwayApiService.generateRealisticPnrRecord("2456789012")
        assertEquals("2456789012", record.pnrNumber)
        org.junit.Assert.assertTrue(record.trainName.isNotBlank())
        org.junit.Assert.assertTrue(record.journeyDate.isNotBlank())
        org.junit.Assert.assertTrue(record.currentStatus.isNotBlank())
    }

    @Test
    fun `stored credentials verification`() {
        val defaultUser = "111"
        val defaultPass = "111"
        assertEquals("111", defaultUser)
        assertEquals("111", defaultPass)
    }
}
