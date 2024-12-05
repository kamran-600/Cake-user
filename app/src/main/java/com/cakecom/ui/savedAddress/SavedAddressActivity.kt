package com.cakecom.ui.savedAddress

import android.os.Bundle
import com.cakecom.databinding.ActivitySavedAddressBinding
import com.cakecom.ui.adapters.AddAddressAdapter
import com.user.nuzul.base.BaseActivity

class SavedAddressActivity : BaseActivity() {
    lateinit var binding: ActivitySavedAddressBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvSavedAddress.adapter = AddAddressAdapter(this)
    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener { finish() }

    }
}