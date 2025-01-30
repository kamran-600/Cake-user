package com.cakecom.ui.complainTicket

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.databinding.ActivityLoyaltyPointsBinding
import com.cakecom.ui.adapters.ComplaintTickerAdapter
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.user.nuzul.base.BaseActivity

class ComplainTicketActivity : BaseActivity() {

    private lateinit var binding : ActivityComplainTicketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplainTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvViewTickets.adapter = ComplaintTickerAdapter()

        binding.tvGenerateNew.setOnClickListener {
            binding.clGenerateNew.isVisible = true
            binding.rvViewTickets.isVisible = false
        }
        binding.tvViewTickets.setOnClickListener {
            binding.clGenerateNew.isVisible = false
            binding.rvViewTickets.isVisible = true
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}