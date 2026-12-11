package com.findtrack.app

import com.findtrack.app.ble.LeftBehindWatch
import com.findtrack.app.ble.PeerDetect
import com.findtrack.app.data.HistoryEntity
import com.findtrack.app.ui.theme.ThemeMode
import com.findtrack.app.util.PositionPredictor
import com.findtrack.app.util.groupHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for the pure logic added with dark theme, alerts, peers and history groups. */
class NewFeaturesTest {

    @Test
    fun predictKeepsDirectionAndUsesCurrentDistance() {
        // Phone at Nairobi centre, device last seen 100 m north of it.
        val phone = 1.2921 to 36.8219
        val north = PositionPredictor.destination(phone.first, phone.second, 0.0, 100.0)
        val predicted = PositionPredictor.predict(
            phoneLat = phone.first,
            phoneLon = phone.second,
            lastLat = north.first,
            lastLon = north.second,
            distanceM = 10.0
        )
        assertTrue(predicted != null)
        val p = predicted!!
        // 10 m away now, in the same (north) direction.
        val gap = PositionPredictor.distanceM(phone.first, phone.second, p.lat, p.lon)
        assertEquals(10.0, gap, 0.5)
        assertTrue(p.lat > phone.first)
        assertEquals(8.0, p.accuracyM, 0.1)
        assertFalse(p.fromLastFixOnly)
    }

    @Test
    fun predictNeedsAPhoneFixOrALastFix() {
        assertTrue(PositionPredictor.predict(1.0, 36.0, null, null, 5.0) == null)
        val onlyLast = PositionPredictor.predict(null, null, 1.0, 36.0, 5.0)
        assertTrue(onlyLast != null)
        assertEquals(1.0, onlyLast!!.lat, 1e-9)
        assertEquals(36.0, onlyLast.lon, 1e-9)
        assertTrue(onlyLast.fromLastFixOnly)
    }

    @Test
    fun bearingAndDestinationRoundTrip() {
        val start = 1.2921 to 36.8219
        val east = PositionPredictor.destination(start.first, start.second, 90.0, 50.0)
        val bearing = PositionPredictor.bearingDeg(start.first, start.second, east.first, east.second)
        assertEquals(90.0, bearing, 0.5)
        assertEquals(50.0, PositionPredictor.distanceM(start.first, start.second, east.first, east.second), 0.5)
    }

    @Test
    fun themeModeParsesKeysWithFallback() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("nonsense"))
    }

    @Test
    fun leftBehindWatchLearnsThenAlertsOnceOnLongDrop() {
        val watch = LeftBehindWatch(baselineSamples = 3, dropDb = 12, holdMillis = 10_000)
        // Learning phase: no alert.
        assertFalse(watch.onReading(-60, 0))
        assertFalse(watch.onReading(-62, 1_000))
        assertFalse(watch.onReading(-58, 2_000))
        assertTrue(watch.isLearned)
        assertEquals(-60, watch.baselineRssi)

        // Signal drops 20 dB below the baseline and stays there.
        assertFalse(watch.onReading(-80, 3_000))
        assertFalse(watch.onReading(-80, 8_000))
        assertTrue(watch.onReading(-80, 13_500))
        // No second alert while still low.
        assertFalse(watch.onReading(-80, 14_000))

        // Coming back near the baseline re-arms the alert.
        assertFalse(watch.onReading(-62, 15_000))
        assertFalse(watch.onReading(-80, 16_000))
        assertFalse(watch.onReading(-80, 20_000))
        assertTrue(watch.onReading(-80, 26_500))
    }

    @Test
    fun leftBehindWatchIgnoresSmallDip() {
        val watch = LeftBehindWatch(baselineSamples = 2, dropDb = 12, holdMillis = 5_000)
        watch.onReading(-60, 0)
        watch.onReading(-60, 1_000)
        // 5 dB dip is not a left-behind.
        assertFalse(watch.onReading(-65, 2_000))
        assertFalse(watch.onReading(-65, 20_000))
    }

    @Test
    fun peerDetectMatchesUuidAndNames() {
        assertTrue(PeerDetect.advertisesFindTrack(listOf(PeerDetect.SERVICE_UUID)))
        assertTrue(
            PeerDetect.advertisesFindTrack(
                listOf("0000180f-0000-1000-8000-00805f9b34fb", PeerDetect.SERVICE_UUID.uppercase())
            )
        )
        assertFalse(PeerDetect.advertisesFindTrack(listOf("0000180f-0000-1000-8000-00805f9b34fb")))
        assertFalse(PeerDetect.advertisesFindTrack(null))
        assertEquals("Pixel 8", PeerDetect.peerName("FT-Pixel 8"))
        assertEquals("FindTrack phone", PeerDetect.peerName(null))
        assertEquals("FindTrack phone", PeerDetect.peerName("FT-"))
    }

    @Test
    fun historyGroupsByDayNewestFirst() {
        val day = 24L * 60 * 60 * 1000
        val startOfToday = 1_700_000_000_000L
        fun row(ts: Long) = HistoryEntity(
            address = "AA:BB", name = "Phone", rssi = -70,
            lat = null, lon = null, place = "Home", timestamp = ts
        )
        val groups = groupHistory(
            listOf(
                row(startOfToday - 3 * day + 100),   // just under 3 days before midnight
                row(startOfToday + 100),             // today
                row(startOfToday - day + 100),       // yesterday
                row(startOfToday + 200),             // today
                row(startOfToday - day + 200)        // yesterday
            ),
            startOfToday
        )
        assertEquals(listOf("Today", "Yesterday", "2 days ago"), groups.map { it.label })
        assertEquals(2, groups[0].entries.size)
        assertEquals(2, groups[1].entries.size)
        assertEquals(1, groups[2].entries.size)
        assertTrue(groups[0].entries.first().timestamp >= groups[0].entries.last().timestamp)
    }

    @Test
    fun historyGroupsHandleEmpty() {
        assertTrue(groupHistory(emptyList(), 1_000).isEmpty())
    }
}
