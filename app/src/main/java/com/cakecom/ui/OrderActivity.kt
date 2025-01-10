package com.cakecom.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.ui.adapters.OrderAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal

class OrderActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: OrderActivityBinding
    var adapter: OrderAdapter? = null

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
        val stringList = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5")
        adapter = OrderAdapter(stringList, object : OrderAdapter.Click {
            override fun clickItem(position: Int) {
                moveToActivity(OrderDetailActivity::class.java)            }
        })
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        binding.rvOrders.adapter = adapter
    }
    private fun moveToActivity(destination: Class<out Activity>) {
        val intent = Intent(this, destination)
        startActivity(intent)
    }
}







