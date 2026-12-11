package com.findtrack.app.data

import android.content.Context

/**
 * Local-only sync stub. All data stays on the phone — there is no cloud
 * database. These methods are no-ops so existing callers keep working.
 */
class CloudSync(private val context: Context) {

    val configured: Boolean = false

    suspend fun saveProfile(email: String?, name: String?): Boolean = false

    suspend fun saveDevices(devices: List<Pair<String, String>>): Boolean = false

    suspend fun deleteCloudData(): Boolean = false
}
