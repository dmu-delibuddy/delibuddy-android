package com.example.delibuddy.ui.mypage.profile

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.delibuddy.R
import com.example.delibuddy.data.profile.ProfileType
import com.example.delibuddy.databinding.DialogEditProfileBinding
import com.example.delibuddy.ui.common.BirthDatePickerDialog

class EditProfileDialogFragment : DialogFragment() {

    private var _binding: DialogEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels(
        ownerProducer = { requireParentFragment() }
    )

    private var newImage: Uri? = null

    private var removeImage = false

    private var birthDate: String? = null

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { onImagePicked(it) } }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (closeIfProfileMissing()) return
        setUpContent(savedInstanceState)
        setUpImageButtons()
        setUpBirthPicker()
        setUpBottomButtons()
        observeProfileState()
    }

    private fun closeIfProfileMissing(): Boolean {
        if (viewModel.currentProfile != null) return false
        Toast.makeText(requireContext(), R.string.profile_load_error, Toast.LENGTH_SHORT).show()
        dismiss()
        return true
    }

    private fun setUpContent(savedInstanceState: Bundle?) {
        renderTitle()
        if (savedInstanceState == null) fillCurrentValues()
        else restoreState(savedInstanceState)
        renderImage()
        renderBirth()
    }

    private fun observeProfileState() {
        viewModel.profileState.observe(viewLifecycleOwner) {
            binding.buttonSave.isEnabled = viewModel.currentProfile != null
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
    }

    private fun renderTitle() {
        val mode = getString(
            if (viewModel.selectedType.value == ProfileType.MEAL_BUDDY) R.string.common_mode_meal_buddy
            else R.string.common_mode_pickup
        )
        binding.textTitle.text = getString(R.string.mypage_profile_edit_mode_title, mode)
    }

    private fun fillCurrentValues() {
        val profile = viewModel.currentProfile
        binding.editNickname.setText(profile?.nickname.orEmpty())
        binding.editBio.setText(profile?.bio.orEmpty())
        birthDate = viewModel.birthDate.value
    }

    private fun restoreState(state: Bundle) {
        newImage = BundleCompat.getParcelable(state, KEY_IMAGE, Uri::class.java)
        removeImage = state.getBoolean(KEY_REMOVE_IMAGE)
        birthDate = state.getString(KEY_BIRTH)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(KEY_IMAGE, newImage)
        outState.putBoolean(KEY_REMOVE_IMAGE, removeImage)
        outState.putString(KEY_BIRTH, birthDate)
    }

    private fun setUpImageButtons() {
        binding.layoutProfileImage.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
        binding.buttonRemoveImage.setOnClickListener {
            newImage = null
            removeImage = true
            renderImage()
        }
    }

    private fun onImagePicked(uri: Uri) {
        newImage = uri
        removeImage = false
        renderImage()
    }

    private fun renderImage() {
        val image = binding.imageProfile
        val currentUrl = viewModel.currentProfile?.imageUrl.orEmpty()
        val source: Any? = when {
            newImage != null -> newImage
            removeImage || currentUrl.isBlank() -> null
            else -> currentUrl
        }
        if (source == null) {
            Glide.with(image).clear(image)
            image.setImageResource(R.drawable.mypage_icon)
        } else {
            Glide.with(image)
                .load(source)
                .placeholder(R.drawable.mypage_icon)
                .into(image)
        }
        binding.buttonRemoveImage.isVisible = source != null
    }

    private fun setUpBirthPicker() {
        childFragmentManager.setFragmentResultListener(REQUEST_BIRTH_DATE, viewLifecycleOwner) { _, result ->
            birthDate = result.getString(BirthDatePickerDialog.KEY_DATE)
            renderBirth()
        }
        binding.textBirth.setOnClickListener {
            BirthDatePickerDialog.show(childFragmentManager, REQUEST_BIRTH_DATE, birthDate)
        }
    }

    private fun renderBirth() {
        binding.textBirth.text = birthDate
            ?.let { ProfileViewModel.formatBirth(it) }
            .orEmpty()
    }

    private fun setUpBottomButtons() {
        binding.buttonCancel.setOnClickListener { dismiss() }
        binding.buttonSave.setOnClickListener { save() }
    }

    private fun save() {
        val nickname = binding.editNickname.text?.toString().orEmpty()
        val error = viewModel.validate(nickname)
        if (error != null) {
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.save(
            nickname = nickname,
            bio = binding.editBio.text?.toString().orEmpty(),
            birthDate = birthDate,
            newImage = newImage,
            removeImage = removeImage,
        )
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "EditProfileDialog"
        private const val KEY_IMAGE = "newImage"
        private const val KEY_REMOVE_IMAGE = "removeImage"
        private const val KEY_BIRTH = "birthDate"
        private const val REQUEST_BIRTH_DATE = "birth_date"
    }
}
