package com.cakecom.ui.loyaltyPoints

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.cakecom.R
import com.cakecom.databinding.ActivityLoyaltyPointsBinding
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class LoyaltyPointsActivity : BaseActivity() {

    private lateinit var binding : ActivityLoyaltyPointsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoyaltyPointsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvPoints.adapter = LoyaltyPointAdapter()
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}