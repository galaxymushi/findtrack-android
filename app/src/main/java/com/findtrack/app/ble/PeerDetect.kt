package com.findtrack.app.ble

/**
 * Identity of a FindTrack phone on the air.
 *
 * A phone that has "Visible to other FindTrack phones" switched on advertises
 * a private service UUID. Other phones that see that UUID mark the device as a
 * FindTrack phone, so two phones running this app can find each other.
 *
 * The helpers take plain strings and booleans, so they stay unit-testable
 * without Android Bluetooth classes.
 */
object PeerDetect {

    /** Private 128-bit UUID: 8f1e0001-3c2a-4b8e-9f1a-6d2c7e5a4b10. */
    const val SERVICE_UUID: String = "8f1e0001-3c2a-4b8e-9f1a-6d2c7e5a4b10"

    /** Prefix for the advertised name, so two peers are easy to tell apart. */
    const val NAME_PREFIX: String = "FT-"

    /** True when a scan record advertises the FindTrack service UUID. */
    fun advertisesFindTrack(uuids: List<String>?): Boolean {
        if (uuids == null) return false
        return uuids.any { it.equals(SERVICE_UUID, ignoreCase = true) }
    }

    /**
     * Display name for a peer: the advertised name without the prefix, or a
     * clear fallback when the peer hides its name.
     */
    fun peerName(advertisedName: String?): String {
        val name = advertisedName?.trim().orEmpty()
        if (name.isEmpty()) return "FindTrack phone"
        return name.removePrefix(NAME_PREFIX).ifEmpty { "FindTrack phone" }
    }
}
