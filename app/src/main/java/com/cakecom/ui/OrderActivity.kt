package com.cakecom.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.CancelOrderBottomBinding
import com.cakecom.databinding.FilterBottomBinding
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.ui.adapters.OrderAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

class OrderActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: OrderActivityBinding
    var adapter: OrderAdapter? = null

    @RequiresApi(Build.VERSION_CODES.O)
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivFilter.setOnClickListener {showBottomSheet() }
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

    @RequiresApi(Build.VERSION_CODES.O)
    fun showBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
        val binding = FilterBottomBinding.inflate(LayoutInflater.from(this))
        bottomSheetDialog.apply {
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setContentView(binding.root)
            behavior.isDraggable = true
            behavior.isHideable = false
            behavior.isFitToContents = true
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            setCanceledOnTouchOutside(false)
            show()
        }
        binding.backButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
        binding.confirmButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
    }
}







