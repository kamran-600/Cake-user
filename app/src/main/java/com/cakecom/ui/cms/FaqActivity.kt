package com.cakecom.ui.cms

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.cakecom.R
import com.cakecom.databinding.ActivityFaqBinding
import com.cakecom.ui.adapters.FaqAdapter
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class FaqActivity : BaseActivity() {

    private lateinit var binding : ActivityFaqBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarTransparent()
        binding = ActivityFaqBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvFaq.adapter = FaqAdapter()
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }


}