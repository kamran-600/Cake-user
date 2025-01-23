package com.cakecom.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.FilterBottomBinding
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.response.AllOrderOrderData
import com.cakecom.ui.adapters.OrderAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils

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

    private fun observer() {
        viewModel.allUserOrders.observe(this) {
            if (it.success) {
                val cardMessages = it.data
                adapter?.updateOrders(cardMessages)
            } else {
                Toast.makeText(this@OrderActivity, "Error", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }

        viewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivFilter.setOnClickListener { showBottomSheet() }
        }
    }

    private fun initViews() {
        val initialList = emptyList<AllOrderOrderData>()
        viewModel = ViewModelProvider(this)[M5ViewModal::class.java]
        getAllOrder(null)
        adapter = OrderAdapter(initialList, object : OrderAdapter.Click {
            override fun clickItem(position: Int, orderID: String) {
                moveToActivity(OrderDetailActivity::class.java, orderID)
            }
        })
        binding.rvOrders.adapter = adapter
    }

    private fun moveToActivity(destination: Class<out Activity>, orderID: String) {
        val intent = Intent(this, destination)
        intent.putExtra("ORDER_ID", orderID)  // Pass orderID to the next activity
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
        var selectedReason: Int? = null
        binding.apply {
            // Close the bottom sheet
            backButton.setOnClickListener {
                bottomSheetDialog.dismiss()
            }
            confirmButton.setOnClickListener {
                if (selectedReason != 25) {
                    if (selectedReason == null) {
                        // Show an error message or prompt the user to select a reason
                        Toast.makeText(
                            this@OrderActivity,
                            "Please select a reason",
                            Toast.LENGTH_SHORT
                        )
                            .show()
                    } else {
                        bottomSheetDialog.dismiss()
                        selectedReason?.let {
                            getFilteredOrder(it)
                        }
                    }
                } else {
                    getAllOrder(null)
                    bottomSheetDialog.dismiss()
                }
            }
            reason1.setOnClickListener {
                selectedReason = 25
            }
            reason2.setOnClickListener {
                selectedReason = 2
            }
            reason3.setOnClickListener {
                selectedReason = 7
            }
            reason4.setOnClickListener {
                selectedReason = 8
            }
            reason6.setOnClickListener {
                selectedReason = 0
            }
            reson7.setOnClickListener {
                selectedReason = 9
            }
        }

    }


    private fun getAllOrder(status: Int?) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getAllOrders(
                SharedPreference.get(this).accessToken, status
            )
        } else {
            checkInternet()
        }
    }

    private fun getFilteredOrder(status: Int) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getAllOrders(
                SharedPreference.get(this).accessToken, status
            )
        } else {
            checkInternet()
        }
    }

    override fun onResume() {
        super.onResume()
        getAllOrder(null)
    }
}







