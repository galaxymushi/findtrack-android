package com.findtrack.app.ble

/**
 * "Left behind" detector for one tracked device.
 *
 * The first readings are used to learn how strong the signal is while the
 * device sits next to the phone. After that, a signal that stays far below
 * that learned baseline for a few seconds means the phone is moving away from
 * the device — the user is probably leaving it behind.
 *
 * Pure Kotlin (no Android types) so the rule can be unit tested.
 */
class LeftBehindWatch(
    private val baselineSamples: Int = 15,
    private val dropDb: Int = 12,
    private val holdMillis: Long = 15_000L
) {
    private var sampleCount = 0
    private var sampleSum = 0
    private var baseline: Int? = null
    private var belowSince: Long? = null
    private var alertRaised = false

    /** Learned signal level, or null while the detector is still learning. */
    val baselineRssi: Int? get() = baseline

    val isLearned: Boolean get() = baseline != null

    /** True after the alert fired, until the device comes back near the baseline. */
    val hasAlerted: Boolean get() = alertRaised

    /**
     * Feed one smoothed RSSI reading.
     *
     * @return true exactly once, when the device has been out of the learned
     *   range long enough to warn the user.
     */
    fun onReading(rssi: Int, now: Long): Boolean {
        val base = baseline
        if (base == null) {
            sampleSum += rssi
            sampleCount++
            if (sampleCount >= baselineSamples) {
                baseline = sampleSum / sampleCount
            }
            return false
        }
        if (rssi <= base - dropDb) {
            val since = belowSince ?: now.also { belowSince = now }
            if (!alertRaised && now - since >= holdMillis) {
                alertRaised = true
                return true
            }
        } else {
            belowSince = null
            // Back within a few dB of the learned level: arm the alert again.
            if (rssi >= base - dropDb / 2) alertRaised = false
        }
        return false
    }

    /** Start a new learning phase (new tracking session). */
    fun reset() {
        sampleCount = 0
        sampleSum = 0
        baseline = null
        belowSince = null
        alertRaised = false
    }
}
