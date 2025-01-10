package com.cakecom.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.CancelOrderBottomBinding
import com.cakecom.databinding.OrderDetailActivityBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.ui.adapters.OrderDeatilAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog


class OrderDetailActivity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    var adapter: OrderDeatilAdapter? = null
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initViews() {
        val stringList = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5")
        adapter = OrderDeatilAdapter(stringList, object : OrderDeatilAdapter.Click {
            override fun clickItem(position: Int) {
                TODO("Not yet implemented")
            }

        })
        binding.consOrderItem.adapter = adapter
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
            showCancelOrderSuccess()
        }
    }


    private fun showCancelOrderSuccess() {
        val dialogBuilder = AlertDialog.Builder(this)
        val popBinding: PopupLayoutBinding = PopupLayoutBinding.inflate(layoutInflater)
        dialogBuilder.setView(popBinding.root)
        dialogBuilder.setCancelable(false)
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
        val circularBackground = GradientDrawable()
        circularBackground.shape = GradientDrawable.OVAL
        circularBackground.setColor(ContextCompat.getColor(this, R.color.white)) // Set color
        circularBackground.setStroke(2, ContextCompat.getColor(this, R.color.black)) // Optional border
        popBinding.root.background = circularBackground
        popBinding.tvPermissionHeading.text = "Order Cancelled Successfully"
        popBinding.tvArabic.isVisible = false
        popBinding.popupImageView.setImageDrawable(this.getDrawable(R.drawable.success))
        Handler().postDelayed({
            alertDialog.dismiss()
            onBackPressedDispatcher.onBackPressed()
        }, 2000)
    }
}

