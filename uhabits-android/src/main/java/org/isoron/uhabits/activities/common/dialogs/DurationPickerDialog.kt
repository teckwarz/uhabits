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
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialogFragment
import org.isoron.uhabits.R
import org.isoron.uhabits.databinding.DurationPickerDialogBinding
import org.isoron.uhabits.utils.requestFocusWithKeyboard

class DurationPickerDialog(
    private val initialMinutes: Double = 0.0
) : AppCompatDialogFragment() {

    constructor() : this(0.0)

    var onDurationPicked: (Double) -> Unit = {}

    private var _binding: DurationPickerDialogBinding? = null
    private val binding get() = _binding!!

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DurationPickerDialogBinding.inflate(LayoutInflater.from(requireActivity()))

        val savedMinutes = savedInstanceState?.getDouble(KEY_MINUTES) ?: initialMinutes
        populateDurationFields(
            savedMinutes,
            binding.hoursInput,
            binding.minutesInput
        )
        wireDurationDoneAction(binding.minutesInput) {
            saveAndDismiss()
        }
        binding.hoursInput.requestFocusWithKeyboard()

        return AlertDialog.Builder(requireActivity())
            .setTitle(R.string.select_duration)
            .setView(binding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                saveAndDismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val current = _binding?.let {
            readDurationMinutes(it.hoursInput, it.minutesInput)
        } ?: initialMinutes
        outState.putDouble(KEY_MINUTES, current)
    }

    private fun saveAndDismiss() {
        val minutes = readDurationMinutes(
            binding.hoursInput,
            binding.minutesInput
        ) ?: 0.0
        onDurationPicked(minutes)
        dismissAllowingStateLoss()
    }

    companion object {
        private const val KEY_MINUTES = "minutes"
    }
}
