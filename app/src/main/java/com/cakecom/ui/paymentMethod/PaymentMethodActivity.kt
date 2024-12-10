package com.cakecom.ui.paymentMethod

import android.os.Bundle
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityPaymentMethodBinding
import com.user.nuzul.base.BaseActivity

class PaymentMethodActivity : BaseActivity() {
    lateinit var binding: ActivityPaymentMethodBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()

    }

    override fun initView() {
        binding.mBackButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.rgPaymentMethod.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.rbCard -> {
                    binding.clCard.isVisible = true
                }

                R.id.rbWallet -> {
                    binding.clCard.isVisible = false
                }

                R.id.rbCOD -> {
                    binding.clCard.isVisible = false
                }
            }

        }
    }

    override fun initControl() {
    }
}