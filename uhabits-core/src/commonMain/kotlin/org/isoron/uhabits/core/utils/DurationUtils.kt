/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.isoron.uhabits.core.utils

import kotlin.math.max
import kotlin.math.round

data class DurationComponents(
    val hours: Int,
    val minutes: Int,
    val seconds: Int
)

fun splitDuration(totalMinutes: Double): DurationComponents {
    if (totalMinutes <= 0.0 || totalMinutes.isNaN() || totalMinutes.isInfinite()) {
        return DurationComponents(0, 0, 0)
    }
    val totalSeconds = round(totalMinutes * 60.0).toLong()
    val hours = (totalSeconds / 3600).toInt()
    val minutes = ((totalSeconds % 3600) / 60).toInt()
    val seconds = (totalSeconds % 60).toInt()
    return DurationComponents(hours, minutes, seconds)
}

fun durationToMinutes(hours: Int, minutes: Int, seconds: Int = 0): Double {
    val h = max(0, hours)
    val m = max(0, minutes)
    val s = max(0, seconds)
    return h * 60.0 + m + s / 60.0
}

fun Double.toDurationString(): String {
    val (h, m, s) = splitDuration(this)
    if (h == 0 && m == 0 && s == 0) return "0m"
    val parts = mutableListOf<String>()
    if (h > 0) parts.add("${h}h")
    if (m > 0) parts.add("${m}m")
    if (s > 0) parts.add("${s}s")
    return parts.joinToString(" ")
}

fun Double.toShortDurationString(): String {
    val (h, m, s) = splitDuration(this)
    return when {
        h > 0 && m > 0 -> "${h}h${m}m"
        h > 0 && s > 0 -> "${h}h${s}s"
        h > 0 -> "${h}h"
        m > 0 && s > 0 -> "${m}m${s}s"
        m > 0 -> "${m}m"
        s > 0 -> "${s}s"
        else -> "0m"
    }
}

fun Double.toDurationLabelParts(): Pair<String, String> {
    val (h, m, s) = splitDuration(this)
    return when {
        h > 0 && m > 0 -> "${h}h" to "${m}m"
        h > 0 && s > 0 -> "${h}h" to "${s}s"
        h > 0 -> "${h}h" to ""
        m > 0 && s > 0 -> "${m}m" to "${s}s"
        m > 0 -> "${m}m" to ""
        s > 0 -> "${s}s" to ""
        else -> "0m" to ""
    }
}
