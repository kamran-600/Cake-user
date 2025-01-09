package com.cakecom.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal

class OrderActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: OrderActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = OrderActivityBinding.inflate(layoutInflater)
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







