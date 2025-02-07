package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityEditProfileBinding
import com.cakecom.request.UpdateProfileRequest
import com.cakecom.utils.hideKeyboard
import com.cakecom.utils.openKeyboard
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.darb_driver.utils.setSafeOnClickListener
import com.user.nuzul.base.BaseActivity

class EditProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }


    override fun initView() {
        Glide.with(this).load(sharedPreference.profileImage).placeholder(R.drawable.profile_r)
            .into(binding.profileImage)
        binding.name.text = sharedPreference.firstName + " " + sharedPreference.lastName
        binding.phoneNumber.text = if (sharedPreference.countryCode.isNotEmpty()) {
            sharedPreference.countryCode + "-" + sharedPreference.phoneNo
        } else sharedPreference.phoneNo
        binding.emailAddress.setText(sharedPreference.email)

        viewModel.getProfileApi(sharedPreference.accessToken)



        binding.editPhoneNo.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java).apply {
                putExtra("forUpdatePhoneNo", true)
            })
        }


        binding.editEmail.setOnClickListener {
            binding.emailAddress.isEnabled = true
            binding.emailAddress.openKeyboard()
            binding.emailAddress.setSelection(binding.emailAddress.text.toString().length)
        }

        binding.emailAddress.setOnEditorActionListener { _, _, _ ->
            if (validateEmail()) {
                viewModel.updateProfileApi(
                    sharedPreference.accessToken,
                    request = UpdateProfileRequest(
                        email = binding.emailAddress.text.toString().trim()
                    )
                )
                binding.emailAddress.clearFocus()
                true
            } else false
        }
    }

    private fun validateEmail(): Boolean {
        when {
            binding.emailAddress.text.isNullOrBlank() -> {
                showToast("Please enter email")
            }

            Patterns.EMAIL_ADDRESS.matcher(binding.emailAddress.text.toString().trim()).matches()
                .not() -> {
                showToast("Please enter valid email")
            }

            else -> {
                return true
            }
        }
        return false
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {

        viewModel.getProfileApiResponse.observe(this) {

            Glide.with(this).load(it.data?.profileImg).placeholder(R.drawable.profile_r)
                .into(binding.profileImage)
            binding.name.text = it.data?.firstName + " " + it.data?.lastName
            binding.phoneNumber.text = if (it.data?.countryCode.isNullOrEmpty().not()) {
                it.data?.countryCode + "-" + it.data?.phoneNumber
            } else it.data?.phoneNumber
            binding.emailAddress.setText(it.data?.email)
            sharedPreference.notification = it.data?.notification == true

        }

        viewModel.updateProfileApiResponse.observe(this) {

            showToast("Email Updated Successfully")
            Glide.with(this).load(it.data?.profileImg).placeholder(R.drawable.profile_r)
                .into(binding.profileImage)
            binding.name.text = it.data?.firstName + " " + it.data?.lastName
            binding.phoneNumber.text = if (it.data?.countryCode.isNullOrEmpty().not()) {
                it.data?.countryCode + "-" + it.data?.phoneNumber
            } else it.data?.phoneNumber
            binding.emailAddress.setText(it.data?.email)

            sharedPreference.countryCode = it.data?.countryCode ?: ""
            sharedPreference.firstName = it.data?.firstName ?: ""
            sharedPreference.lastName = it.data?.lastName ?: ""
            sharedPreference.email = it.data?.email ?: ""
            sharedPreference.profileImage = it.data?.profileImg ?: ""

            binding.emailAddress.isEnabled = false

        }

        viewModel.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }

        viewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }


}