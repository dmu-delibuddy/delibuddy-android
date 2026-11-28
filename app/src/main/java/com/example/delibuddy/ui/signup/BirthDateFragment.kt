package com.example.delibuddy.ui.signup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.example.delibuddy.R
import com.example.delibuddy.databinding.FragmentBirthDateBinding
import com.example.delibuddy.ui.common.BirthDatePickerDialog

class BirthDateFragment : Fragment() {

    private var _binding: FragmentBirthDateBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SignUpViewModel by navGraphViewModels(R.id.navigation_signup)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentBirthDateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.signupProgress.setStep(STEP)
        setUpListeners()
        updateBirthDate()
    }

    private fun setUpListeners() {
        childFragmentManager.setFragmentResultListener(REQUEST_BIRTH_DATE, viewLifecycleOwner) { _, result ->
            viewModel.setBirthDate(result.getString(BirthDatePickerDialog.KEY_DATE))
            updateBirthDate()
        }
        binding.buttonBirthDate.setOnClickListener {
            BirthDatePickerDialog.show(childFragmentManager, REQUEST_BIRTH_DATE, viewModel.birthDate)
        }
        binding.buttonSkip.setOnClickListener {
            viewModel.setBirthDate(null)
            navigateToAccountInfo()
        }
        binding.buttonNext.setOnClickListener { navigateToAccountInfo() }
    }

    private fun updateBirthDate() {
        val date = viewModel.birthDate
        binding.buttonBirthDate.text = date?.replace("-", ". ") ?: getString(R.string.signup_birth_date_hint)
        binding.buttonNext.isEnabled = date != null
    }

    private fun navigateToAccountInfo() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.navigation_birth_date) {
            navController.navigate(R.id.action_birth_date_to_account_info)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val STEP = 3
        private const val REQUEST_BIRTH_DATE = "birth_date"
    }
}
