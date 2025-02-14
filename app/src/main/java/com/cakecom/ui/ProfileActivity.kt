package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityProfileBinding
import com.cakecom.request.completeProfileRequest
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.LoginViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class ProfileActivity : BaseActivity(), View.OnClickListener {
    lateinit var viewModel: LoginViewModel
    lateinit var binding: ActivityProfileBinding
    var isCheckBoxChecked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }



    private fun observer() {
        viewModel.completeProfileResponse.observe(this) {
            SharedPreference.get(this).profileComplete = "true"
            showToast(getString(R.string.registered_successfully))


            SharedPreference.get(this).loginIN = "true"
            sharedPreference.email= binding.etvEmail.text.toString().trim()
            sharedPreference.firstName = binding.etvFirstName.text.toString().trim()
            sharedPreference.lastName =  binding.etvLastName.text.toString().trim()

            SharedPreference.get(this)?.accessToken = it.data?.accessToken.toString()
            startActivity(Intent(this@ProfileActivity, HomeActivity::class.java))
            finishAffinity()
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

    override fun initControl() {
        binding.tvSubmit.setOnClickListener(this)
        binding.ivCheckBox.setOnClickListener(this)
        binding.ivBack.setOnClickListener(this)
    }

    override fun initView() {
        viewModel = ViewModelProvider(this).get(LoginViewModel::class.java)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivBack -> {
                finish()
            }

            R.id.ivCheckBox -> {
                isCheckBoxChecked = !isCheckBoxChecked
                binding.ivCheckBox.setImageResource(if (isCheckBoxChecked) R.drawable.checked else R.drawable.unchecked)
            }

            R.id.tvSubmit -> {
                if (validateForm()) {
                    hitProfileApi()

                }
            }
        }

    }

    private fun hitProfileApi() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.completeProfile(
                request = completeProfileRequest(
                    email = binding.etvEmail.text.toString().trim(),
                    firstName = binding.etvFirstName.text.toString(),
                    lastName = binding.etvLastName.text.toString()
                ), accesstoken = SharedPreference.get(this).accessToken ?: ""
            )
        } else {
            checkInternet()
        }
    }

    // Validation function
    fun validateForm(): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        // val emailRegex = Regex("^[_A-Za-z0-9-\\\\+]+(\\\\.[_A-Za-z0-9-]+)*@\" + \"[A-Za-z0-9-]+(\\\\.[A-Za-z0-9]+)*(\\\\.[A-Za-z]{2,})\$")

        if (binding.etvFirstName.text.toString().isEmpty()) {
            showToast(getString(R.string.first_name_is_required))
            //binding.etvFirstName.error = "First Name is required"
            // binding.etvFirstName.requestFocus()
            return false
        }
        if (binding.etvFirstName.text.toString().length < 2) {
            showToast(getString(R.string.first_name_should_be_more_than_2_digit))
            //binding.etvFirstName.error = "First Name is required"
            // binding.etvFirstName.requestFocus()
            return false
        }

        if (binding.etvLastName.text.toString().isEmpty()) {
            showToast(getString(R.string.last_name_is_required))

            /*binding.etvLastName.error = "Last Name is required"
            binding.etvLastName.requestFocus()
            */
            return false
        }

        if (binding.etvLastName.text.toString().length < 2) {
            showToast(getString(R.string.last_name_should_be_more_than_2_digit))
            //binding.etvFirstName.error = "First Name is required"
            // binding.etvFirstName.requestFocus()
            return false
        }

        if (binding.etvEmail.text.toString().isEmpty()) {
            showToast(getString(R.string.email_is_required))
            /*      binding.etvEmail.error = "Email is required"
                  binding.etvEmail.requestFocus()
            */
            return false
        } else if (!emailRegex.matches(binding.etvEmail.text.toString().trim())) {
            showToast(getString(R.string.please_enter_a_valid_email_address))
            return false
        }


        if (!isCheckBoxChecked) {
            Toast.makeText(this,
                getString(R.string.please_accept_the_terms_and_conditions), Toast.LENGTH_SHORT)
                .show()
            return false
        }

        return true
    }

}