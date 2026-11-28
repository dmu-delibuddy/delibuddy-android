package com.example.delibuddy.ui.common

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.example.delibuddy.databinding.DialogBirthDatePickerBinding
import java.util.Calendar
import java.util.Locale

class BirthDatePickerDialog : DialogFragment() {

    private var _binding: DialogBirthDatePickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogBirthDatePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpDatePicker()
        setUpListeners()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val width = (resources.displayMetrics.widthPixels * 0.85).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setUpDatePicker() {
        val initial = Calendar.getInstance()
        val parts = requireArguments().getString(ARG_SELECTED_DATE)
            ?.split("-")
            ?.mapNotNull { it.toIntOrNull() }
        if (parts?.size == 3) {
            initial.set(parts[0], parts[1] - 1, parts[2])
        } else {
            initial.add(Calendar.YEAR, -DEFAULT_AGE)
        }
        binding.datePicker.maxDate = System.currentTimeMillis()
        binding.datePicker.updateDate(
            initial.get(Calendar.YEAR),
            initial.get(Calendar.MONTH),
            initial.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun setUpListeners() {
        binding.buttonCancel.setOnClickListener { dismiss() }
        binding.buttonConfirm.setOnClickListener {
            val picker = binding.datePicker
            picker.clearFocus()
            val date = String.format(
                Locale.ROOT,
                "%04d-%02d-%02d",
                picker.year,
                picker.month + 1,
                picker.dayOfMonth,
            )
            val requestKey = requireArguments().getString(ARG_REQUEST_KEY).orEmpty()
            val manager = parentFragmentManager
            dismiss()
            manager.setFragmentResult(requestKey, bundleOf(KEY_DATE to date))
        }
    }

    companion object {
        const val KEY_DATE = "date"
        private const val TAG = "BirthDatePickerDialog"
        private const val ARG_REQUEST_KEY = "request_key"
        private const val ARG_SELECTED_DATE = "selected_date"
        private const val DEFAULT_AGE = 20

        fun show(fragmentManager: FragmentManager, requestKey: String, selectedDate: String?) {
            if (fragmentManager.isStateSaved || fragmentManager.findFragmentByTag(TAG) != null) return
            BirthDatePickerDialog().apply {
                arguments = bundleOf(
                    ARG_REQUEST_KEY to requestKey,
                    ARG_SELECTED_DATE to selectedDate,
                )
            }.showNow(fragmentManager, TAG)
        }
    }
}
