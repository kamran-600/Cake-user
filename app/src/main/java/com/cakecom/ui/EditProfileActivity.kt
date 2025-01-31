package com.cakecom.ui

import android.os.Bundle
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityEditProfileBinding
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class EditProfileActivity  : BaseActivity() {

    private lateinit var binding : ActivityEditProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {
        Glide.with(this).load(sharedPreference.profileImage).placeholder(R.drawable.profile_r).into(binding.profileImage)
        binding.name.text = sharedPreference.firstName+" " + sharedPreference.lastName
        binding.phoneNumber.text = if (sharedPreference.countryCode.isNotEmpty()) {
            sharedPreference.countryCode+"-" +sharedPreference.phoneNo
        }else sharedPreference.phoneNo
        binding.emailAddress.text = sharedPreference.email
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}