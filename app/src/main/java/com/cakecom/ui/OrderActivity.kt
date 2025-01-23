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
    private var allOrders: List<AllOrderOrderData> = mutableListOf()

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
                allOrders = it.data
                adapter?.updateOrders(allOrders)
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
            ivFilter.setOnClickListener {
                showBottomSheet()
            }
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
                when (selectedReason) {
                    null -> {
                        // Show an error message if no reason is selected
                        Toast.makeText(
                            this@OrderActivity,
                            "Please select a reason",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    2 -> {
                        // ongoing
                        // Handle the specific case for reason 2
                        //getAllOrder(null)
                        filterData(2)
                        bottomSheetDialog.dismiss()
                    }

                    25 -> {
                        // Handle the specific case for reason 25
                        getAllOrder(null)
                        bottomSheetDialog.dismiss()
                    }
                       //delivered
                    7 -> {
                        filterData(3)
                        bottomSheetDialog.dismiss()
                    }
                       //cancelled
                    8 -> {
                        filterData(4)
                        bottomSheetDialog.dismiss()
                    }
                    //Rejected
                    9 -> {
                        filterData(5)
                        bottomSheetDialog.dismiss()
                    }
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
            reson7.setOnClickListener {
                selectedReason = 9
            }
        }
    }

    private fun filterData(type: Int) {
        val filteredOrders =
            when(type){
                0-> {
                    allOrders
                }
                2-> {
                    allOrders.filter { order ->
                        (order.status == 0 || order.status == 1 || order.status == 2 || order.status == 3 || order.status == 4 || order.status == 5 || order.status == 6)
                    }
                }
                3->{
                        allOrders.filter { order ->
                            (order.status==7)
                }
            }
                4->{
                    allOrders.filter { order ->
                        (order.status==8)
                    }
                }
                5->{
                    allOrders.filter { order ->
                        (order.status==9)
                    }
                }
                else -> {
                    arrayListOf<AllOrderOrderData>()
                }
            }
        adapter?.updateOrders(filteredOrders)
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







