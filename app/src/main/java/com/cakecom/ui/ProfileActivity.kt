package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityProfileBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent

class ProfileActivity : AppCompatActivity(), View.OnClickListener {
    lateinit var binding: ActivityProfileBinding
    var isCheckBoxChecked = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initViews()
        initControll()
    }

    private fun initControll() {
        binding.tvSubmit.setOnClickListener(this)
        binding.ivCheckBox.setOnClickListener(this)
        binding.ivBack.setOnClickListener(this)
    }

    private fun initViews() {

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
                    SharedPreference.get(this).profileComplete = "true"
                    startActivity(Intent(this@ProfileActivity, HomeActivity::class.java))
                }
            }
        }

    }

    // Validation function
    fun validateForm(): Boolean {
        if (binding.etvFirstName.text.toString().isEmpty()) {
            showToast("First Name is required")
            //binding.etvFirstName.error = "First Name is required"
            // binding.etvFirstName.requestFocus()
            return false
        }

        if (binding.etvLastName.text.toString().isEmpty()) {
            showToast("Last Name is required")

            /*binding.etvLastName.error = "Last Name is required"
            binding.etvLastName.requestFocus()
            */
            return false
        }

        if (binding.etvEmail.text.toString().isEmpty()) {
            showToast("Email is required")
            /*      binding.etvEmail.error = "Email is required"
                  binding.etvEmail.requestFocus()
            */
            return false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(binding.etvEmail.text.toString().trim())
                .matches()
        ) {
            showToast("Please enter a valid email address")
            return false
        }


        if (!isCheckBoxChecked) {
            Toast.makeText(this, "Please accept the terms and conditions", Toast.LENGTH_SHORT)
                .show()
            return false
        }

        return true
    }

}