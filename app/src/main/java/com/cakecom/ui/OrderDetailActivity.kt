package com.cakecom.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.databinding.OrderDetailActivityBinding
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal


class OrderDetailActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: OrderDetailActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = OrderDetailActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initViews()
        initControll()
        observer()
    }

    private fun observer() {}

    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivFilter.setOnClickListener { showToast("working") }
        }
    }

    private fun initViews() {
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
    }
}

