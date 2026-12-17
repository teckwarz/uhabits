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

import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

class DurationUtilsTest {

    @Test
    fun testSplitDuration() {
        assertEquals(DurationComponents(0, 0, 0), splitDuration(0.0))
        assertEquals(DurationComponents(0, 0, 0), splitDuration(-5.0))
        assertEquals(DurationComponents(0, 0, 0), splitDuration(Double.NaN))
        assertEquals(DurationComponents(0, 0, 0), splitDuration(Double.POSITIVE_INFINITY))
        assertEquals(DurationComponents(0, 0, 30), splitDuration(0.5))
        assertEquals(DurationComponents(0, 45, 0), splitDuration(45.0))
        assertEquals(DurationComponents(1, 0, 0), splitDuration(60.0))
        assertEquals(DurationComponents(1, 30, 0), splitDuration(90.0))
        assertEquals(DurationComponents(2, 15, 45), splitDuration(135.75))
    }

    @Test
    fun testDurationToMinutesAndThousandthsRoundTrip() {
        assertEquals(60.0, durationToMinutes(1, 0, 0))
        assertEquals(90.0, durationToMinutes(1, 30, 0))
        assertEquals(0.5, durationToMinutes(0, 0, 30))
        assertEquals(0.0, durationToMinutes(-1, -5, -10))

        // Verify every second 0..59 round-trips losslessly through thousandths of a minute
        for (sec in 0..59) {
            val minutes = durationToMinutes(1, 2, sec)
            val stored = (minutes * 1000.0).roundToInt()
            val restored = splitDuration(stored / 1000.0)
            assertEquals(DurationComponents(1, 2, sec), restored)
        }
    }

    @Test
    fun testToDurationString() {
        assertEquals("0m", 0.0.toDurationString())
        assertEquals("30s", 0.5.toDurationString())
        assertEquals("45m", 45.0.toDurationString())
        assertEquals("1m 30s", 1.5.toDurationString())
        assertEquals("1h", 60.0.toDurationString())
        assertEquals("1h 30m", 90.0.toDurationString())
        assertEquals("1h 1m 30s", 61.5.toDurationString())
    }

    @Test
    fun testToShortDurationString() {
        assertEquals("0m", 0.0.toShortDurationString())
        assertEquals("30s", 0.5.toShortDurationString())
        assertEquals("45m", 45.0.toShortDurationString())
        assertEquals("1m30s", 1.5.toShortDurationString())
        assertEquals("1h", 60.0.toShortDurationString())
        assertEquals("1h30m", 90.0.toShortDurationString())
        assertEquals("1h30s", 60.5.toShortDurationString())
    }

    @Test
    fun testToDurationLabelParts() {
        assertEquals("0m" to "", 0.0.toDurationLabelParts())
        assertEquals("30s" to "", 0.5.toDurationLabelParts())
        assertEquals("45m" to "", 45.0.toDurationLabelParts())
        assertEquals("1m" to "30s", 1.5.toDurationLabelParts())
        assertEquals("1h" to "", 60.0.toDurationLabelParts())
        assertEquals("1h" to "30m", 90.0.toDurationLabelParts())
        assertEquals("1h" to "30s", 60.5.toDurationLabelParts())
    }
}
