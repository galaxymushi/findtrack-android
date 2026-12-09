package com.findtrack.app.util

import com.findtrack.app.data.HistoryEntity

/** One dated block of history rows shown under a header. */
data class HistoryGroup(
    val label: String,
    val entries: List<HistoryEntity>
)

/**
 * Splits history into "Today", "Yesterday" and one block per older calendar
 * day, newest block first. [startOfToday] is local midnight in milliseconds
 * since the epoch; the caller supplies it so the rule stays testable without
 * Android or a device clock.
 */
fun groupHistory(
    entries: List<HistoryEntity>,
    startOfToday: Long,
    dayMillis: Long = 24L * 60L * 60L * 1000L
): List<HistoryGroup> {
    if (entries.isEmpty()) return emptyList()
    val sorted = entries.sortedByDescending { it.timestamp }
    val groups = LinkedHashMap<String, MutableList<HistoryEntity>>()
    sorted.forEach { entry ->
        val label = when {
            entry.timestamp >= startOfToday -> "Today"
            entry.timestamp >= startOfToday - dayMillis -> "Yesterday"
            else -> {
                val daysBack = ((startOfToday - entry.timestamp) / dayMillis).coerceAtLeast(1)
                "$daysBack days ago"
            }
        }
        groups.getOrPut(label) { mutableListOf() }.add(entry)
    }
    return groups.map { (label, rows) -> HistoryGroup(label, rows) }
        .sortedByDescending { it.entries.first().timestamp }
}
