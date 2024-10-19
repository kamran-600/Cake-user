package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityLoginBinding
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent

class LoginActivity : AppCompatActivity(), View.OnClickListener {
    lateinit var binding: ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarTransparent()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initControll()

    }

    private fun initControll() {
        binding.btnLogin.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btnLogin -> {
                if (binding.etAcMobileNumber.text.toString().isNullOrEmpty()) {
                    showToast("Enter mobile number")
                } else if (isValidMobileNumber(binding.etAcMobileNumber.text.toString().trim())) {
                    startActivity(Intent(this, OtpActivity::class.java))
                } else {
                    showToast("Enter valid mobile number")
                }
            }
        }
    }

    fun isValidMobileNumber(mobileNumber: String): Boolean {
        // Check if the mobile number is 10 digits long and starts with valid digits
        val mobileNumberPattern = "^[6-9]\\d{9}\$".toRegex()

        return mobileNumber.matches(mobileNumberPattern)
    }
}