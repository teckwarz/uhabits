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

package org.isoron.uhabits.activities.common.dialogs

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.appcompat.app.AppCompatDialogFragment
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.utils.durationToMinutes
import org.isoron.uhabits.databinding.DurationPopupBinding
import org.isoron.uhabits.utils.InterfaceUtils
import org.isoron.uhabits.utils.requestFocusWithKeyboard
import org.isoron.uhabits.utils.sres
import kotlin.math.abs
import kotlin.math.roundToLong

internal fun populateDurationFields(
    totalMinutes: Double,
    hoursInput: EditText,
    minutesInput: EditText
) {
    val isSkip = abs(totalMinutes - Entry.SKIP.toDouble() / 1000) < 1e-6
    if (totalMinutes <= 0.0 || isSkip || totalMinutes.isNaN() || totalMinutes.isInfinite()) {
        hoursInput.setText("0")
        minutesInput.setText("0")
    } else {
        val roundedMinutes = totalMinutes.roundToLong()
        val hours = (roundedMinutes / 60).toInt()
        val minutes = (roundedMinutes % 60).toInt()
        hoursInput.setText(hours.toString())
        minutesInput.setText(minutes.toString())
    }
}

internal fun readDurationMinutes(
    hoursInput: EditText,
    minutesInput: EditText
): Double? {
    val hStr = hoursInput.text.toString().trim()
    val mStr = minutesInput.text.toString().trim()
    if (hStr.isEmpty() && mStr.isEmpty()) return null
    val h = hStr.toIntOrNull() ?: 0
    val m = mStr.toIntOrNull() ?: 0
    return durationToMinutes(h, m)
}

internal fun wireDurationDoneAction(
    minutesInput: EditText,
    onDone: () -> Unit
) {
    minutesInput.setOnEditorActionListener { _, actionId, _ ->
        if (actionId == EditorInfo.IME_ACTION_DONE) {
            onDone()
            true
        } else {
            false
        }
    }
    minutesInput.setOnKeyListener { _, keyCode, event ->
        if (event.action == MotionEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
            onDone()
            true
        } else {
            false
        }
    }
}

class DurationDialog : AppCompatDialogFragment() {

    var onToggle: (Double, String) -> Unit = { _, _ -> }
    var onDismiss: () -> Unit = {}

    private var dismissedViaSaveAction = false
    private var originalNotes: String = ""
    private var originalValue: Double = 0.0
    private lateinit var view: DurationPopupBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val appComponent = (requireActivity().application as HabitsApplication).component
        val prefs = appComponent.preferences
        view = DurationPopupBinding.inflate(LayoutInflater.from(context))

        view.unknownBtnDuration.setTextColor(view.root.sres.getColor(R.attr.contrast60))
        view.unknownBtnDuration.typeface = InterfaceUtils.getFontAwesome(requireContext())

        if (!prefs.isSkipEnabled) view.skipBtnDuration.visibility = View.GONE
        if (!prefs.areQuestionMarksEnabled) view.unknownBtnDuration.visibility = View.GONE

        originalNotes = requireArguments().getString("notes")!!
        originalValue = requireArguments().getDouble("value")
        view.notes.setText(originalNotes)
        populateDurationFields(
            originalValue,
            view.hoursInput,
            view.minutesInput
        )

        wireDurationDoneAction(view.minutesInput) { save() }
        view.notes.setOnEditorActionListener { _, _, _ ->
            save()
            true
        }
        view.saveBtn.setOnClickListener { save() }
        view.skipBtnDuration.setOnClickListener {
            dismissedViaSaveAction = true
            val notes = view.notes.text.toString().trim()
            onToggle(Entry.SKIP.toDouble() / 1000, notes)
            requireDialog().dismiss()
        }
        view.unknownBtnDuration.setOnClickListener {
            dismissedViaSaveAction = true
            val notes = view.notes.text.toString().trim()
            onToggle(Entry.UNKNOWN.toDouble() / 1000, notes)
            requireDialog().dismiss()
        }

        view.hoursInput.requestFocusWithKeyboard()
        val dialog = Dialog(requireContext())
        dialog.setContentView(view.root)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
        }
        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (!dismissedViaSaveAction) {
            val currentNotes = view.notes.text.toString().trim()
            if (currentNotes != originalNotes) {
                onToggle(originalValue, currentNotes)
            }
        }
        onDismiss()
    }

    fun save() {
        dismissedViaSaveAction = true
        val value = readDurationMinutes(
            view.hoursInput,
            view.minutesInput
        ) ?: (Entry.UNKNOWN.toDouble() / 1000)
        val notes = view.notes.text.toString().trim()
        onToggle(value, notes)
        requireDialog().dismiss()
    }
}
