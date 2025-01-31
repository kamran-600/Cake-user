package com.cakecom.ui.cms

import android.os.Bundle
import com.cakecom.databinding.ActivityTnCBinding
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class TnCActivity : BaseActivity() {

    private lateinit var binding : ActivityTnCBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTnCBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {
        if (intent.hasExtra("forPrivacyPolicy")){
            binding.title.text =  "Privacy Policy"
        }

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}