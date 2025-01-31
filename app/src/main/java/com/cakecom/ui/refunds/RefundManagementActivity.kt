package com.cakecom.ui.refunds

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.databinding.ActivityRefundManagementBinding
import com.cakecom.ui.adapters.ComplaintTickerAdapter
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class RefundManagementActivity  : BaseActivity() {

    private lateinit var binding : ActivityRefundManagementBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRefundManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvRefunds.adapter = ComplaintTickerAdapter()


    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}