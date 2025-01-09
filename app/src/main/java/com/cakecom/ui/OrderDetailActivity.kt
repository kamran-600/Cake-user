package com.cakecom.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.BottomCalenderBinding
import com.cakecom.databinding.CancelOrderBottomBinding
import com.cakecom.databinding.OrderDetailActivityBinding
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.time.LocalDate


class OrderDetailActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: OrderDetailActivityBinding
    var dialog: BottomSheetDialog? = null
    lateinit var bindingBottomDate: CancelOrderBottomBinding

    @RequiresApi(Build.VERSION_CODES.O)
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivFilter.setOnClickListener { showToast("working") }
            btnCancelOrder.setOnClickListener { showBottomSheet() }
        }
    }

    private fun initViews() {
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun showBottomSheet() {
        // Initialize the BottomSheetDialog
        val bottomSheetDialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
        val binding = CancelOrderBottomBinding.inflate(LayoutInflater.from(this))

        // Configure the dialog properties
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

        // Close button functionality
        binding.backButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        // Confirm button functionality
        binding.confirmButton.setOnClickListener {
            showToast("working")
            bottomSheetDialog.dismiss()
        }
    }


}

