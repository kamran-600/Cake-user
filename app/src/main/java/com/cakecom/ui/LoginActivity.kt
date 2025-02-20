package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels

import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityLoginBinding
import com.cakecom.request.LoginRequest
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showCustomDialog
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.LoginViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class LoginActivity : BaseActivity(), View.OnClickListener {
    lateinit var binding: ActivityLoginBinding
    private val viewModel by viewModels<LoginViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarTransparent()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()

    }

    private fun observer() {

        viewModel.sendOTPtoChangePhoneNoApiResponse.observe(this){
            showToast(it.data.toString())
            startActivity(Intent(this, OtpActivity::class.java)
                .putExtra("ccp",binding.etCode.selectedCountryCodeWithPlus )
                .putExtra("phoneNo", binding.etAcMobileNumber.text.toString().trim())
                .putExtra("forUpdatePhoneNo", true))
        }


        viewModel.loginResponse.observe(this) {
            it.data?.let {

                startActivity(Intent(this, OtpActivity::class.java).apply {
                    putExtra("accessToken", it.accessToken)
                })
            }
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

    override fun initView() {

        if (intent.hasExtra("forUpdatePhoneNo")){
            binding.tvLogin.text = getString(R.string.change_phone_number)
        }

    }

    override fun initControl() {
        binding.btnLogin.setOnClickListener(this)
    }


    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btnLogin -> {
                if (binding.etAcMobileNumber.text.toString().isNullOrEmpty()) {
                    //showToast("Enter mobile number")

                    showCustomDialog(this, getString(R.string.enter_mobile_number))
                } else if (isValidMobileNumber(binding.etAcMobileNumber.text.toString().trim())) {

                    if (intent.hasExtra("forUpdatePhoneNo")) {
                        viewModel.sendOTPtoChangePhoneNoApi(
                            sharedPreference.accessToken,
                            request = LoginRequest(
                                countryCode = binding.etCode.selectedCountryCodeWithPlus,
                                phoneNumber = binding.etAcMobileNumber.text.toString().trim()
                            )
                        )
                    } else hitLoginApi()

                } /*else {
                    showToast("Enter valid mobile number")
                }*/
            }
        }
    }

    private fun hitLoginApi() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.login(
                request = LoginRequest(
                    countryCode = binding.etCode.selectedCountryCodeWithPlus,
                    phoneNumber = binding.etAcMobileNumber.text.toString().trim()
                )
            )
        } else {
            checkInternet()
        }
    }

    fun isValidMobileNumber(mobileNumber: String): Boolean {
        return when {
            mobileNumber.length < 7 -> {
                showToast(getString(R.string.mobile_number_should_be_of_minimum_7_digits_long))

                false
            }
            /*
             mobileNumber.length > 15 -> {
                 showToast("Mobile number should not exceed 15 digits")
                 false
             }*/
            else -> {
                return true
                /* val mobileNumberPattern = "^[0-9]{7,15}\$".toRegex()
                 if (!mobileNumber.matches(mobileNumberPattern)) {
                     showToast("Please enter a valid mobile number")
                     false
                 } else {
                     true
                 }*/
            }
        }
    }


}