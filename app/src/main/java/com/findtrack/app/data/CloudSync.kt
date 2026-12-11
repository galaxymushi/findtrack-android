package com.findtrack.app.data

import android.content.Context
import android.util.Log
import com.clerk.convex.createClerkConvexClient
import com.findtrack.app.BuildConfig
import dev.convex.android.ConvexClientWithAuth

/**
 * Convex database sync. The signed-in Clerk session is passed to Convex by
 * clerk-convex-kotlin, so the backend knows which user owns each row.
 *
 * Sync is best effort: when the phone is offline or no deployment URL is set,
 * the app keeps every feature on-device and quietly tries again later.
 */
class CloudSync(context: Context) {

    val configured: Boolean = BuildConfig.CONVEX_DEPLOYMENT_URL.isNotBlank()

    private val client: ConvexClientWithAuth<String>? = if (configured) {
        runCatching {
            createClerkConvexClient(
                deploymentUrl = BuildConfig.CONVEX_DEPLOYMENT_URL,
                context = context.applicationContext
            )
        }.onFailure { Log.w(TAG, "Convex start failed", it) }.getOrNull()
    } else {
        null
    }

    /** Creates or updates the signed-in user's row in Convex. */
    suspend fun saveProfile(email: String?, name: String?): Boolean {
        val convex = client ?: return false
        return runCatching {
            convex.mutation<String?>(
                "users:upsert",
                mapOf("email" to email, "name" to name)
            )
            true
        }.onFailure { Log.w(TAG, "Profile sync failed", it) }.getOrDefault(false)
    }

    /** Replaces the user's saved device list with [addresses and names]. */
    suspend fun saveDevices(devices: List<Pair<String, String>>): Boolean {
        val convex = client ?: return false
        val rows = devices.map { (address, name) ->
            mapOf("address" to address, "name" to name)
        }
        return runCatching {
            convex.mutation<String?>("devices:sync", mapOf("devices" to rows))
            true
        }.onFailure { Log.w(TAG, "Device sync failed", it) }.getOrDefault(false)
    }

    /**
     * Deletes the signed-in user's cloud rows (profile and saved devices).
     * Called before the Clerk account is deleted, while the session is valid.
     */
    suspend fun deleteCloudData(): Boolean {
        val convex = client ?: return false
        return runCatching {
            convex.mutation<String?>("users:remove", emptyMap<String, Any?>())
            true
        }.onFailure { Log.w(TAG, "Cloud delete failed", it) }.getOrDefault(false)
    }

    private companion object {
        const val TAG = "CloudSync"
    }
}
