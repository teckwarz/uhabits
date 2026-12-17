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

package org.isoron.uhabits.core.ui.screens.habits.show

import dev.mokkery.answering.calls
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import org.isoron.platform.time.getToday
import org.isoron.uhabits.core.BaseUnitTest
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.preferences.Preferences
import org.isoron.uhabits.core.ui.callbacks.NumberPickerCallback
import org.isoron.uhabits.core.ui.screens.habits.list.ListHabitsPresenter
import org.isoron.uhabits.core.ui.screens.habits.show.views.BarCardPresenter
import org.isoron.uhabits.core.ui.screens.habits.show.views.HistoryCardPresenter
import org.isoron.uhabits.core.ui.screens.habits.show.views.SubtitleCardPresenter
import org.isoron.uhabits.core.ui.screens.habits.show.views.TargetCardPresenter
import org.isoron.uhabits.core.ui.views.LightTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DurationPresentersTest : BaseUnitTest() {

    @Test
    fun testPresenterStatesForDurationHabit() {
        val today = getToday()
        val habit = fixtures.createEmptyDurationHabit(targetMinutes = 60.0)
        habitList.add(habit)
        habit.originalEntries.add(Entry(today, 90000, "Morning walk"))
        habit.recompute()

        val theme = LightTheme()
        val subtitleState = SubtitleCardPresenter.buildState(habit, theme)
        assertTrue(subtitleState.isDuration)
        assertTrue(subtitleState.isNumerical)
        assertEquals(60.0, subtitleState.targetValue)

        val targetState = TargetCardPresenter.buildState(habit, 1, theme)
        assertTrue(targetState.isDuration)
        assertEquals(90.0, targetState.values.first())
        assertEquals(60.0, targetState.targets.first())

        val barState = BarCardPresenter.buildState(habit, 1, 0, 0, theme)
        assertTrue(barState.isDuration)

        val listState = ListHabitsPresenter.buildState(
            allHabits = habitList,
            filter = null,
            primaryOrder = habitList.primaryOrder,
            secondaryOrder = habitList.secondaryOrder,
            checkmarkCount = 7,
            theme = theme
        )
        assertEquals(1, listState.items.size)
        assertTrue(listState.items[0].isDuration)
        assertTrue(listState.items[0].isNumerical)
        assertEquals(90000, listState.items[0].checkmarks[0])
        assertTrue(listState.items[0].completed[0])
    }

    @Test
    fun testHistoryCardOnDateShortPressOpensDurationPopup() {
        val today = getToday()
        val habit = fixtures.createEmptyDurationHabit(targetMinutes = 60.0)
        habitList.add(habit)
        val screen: HistoryCardPresenter.Screen = mock()
        val preferences: Preferences = mock()
        var captured: NumberPickerCallback? = null
        every {
            screen.showDurationPopup(any(), any(), any())
        } calls { args ->
            captured = args.arg<NumberPickerCallback>(2)
            Unit
        }

        val presenter = HistoryCardPresenter(
            commandRunner = commandRunner,
            habit = habit,
            habitList = habitList,
            preferences = preferences,
            screen = screen
        )
        presenter.onDateShortPress(today)
        verify { screen.showDurationPopup(-0.001, "", any()) }
        captured!!.onNumberPicked(60.0, "1h walk")
        assertEquals(60000, habit.computedEntries.get(today).value)
        assertTrue(habit.isCompletedToday())
    }
}
