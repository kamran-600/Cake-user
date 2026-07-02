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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.FilterBottomBinding
import com.cakecom.databinding.OrderActivityBinding
import com.cakecom.response.AllOrderOrderData
import com.cakecom.ui.adapters.OrderAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class OrderActivity : BaseActivity() {
    lateinit var viewModel: M5ViewModal
    private var lastSelectedReasonForFilter: Int? = null
    lateinit var binding: OrderActivityBinding
    var adapter: OrderAdapter? = null
    private var allOrders: List<AllOrderOrderData> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = OrderActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    private fun observer() {
        viewModel.allUserOrders.observe(this) {
            if (it.data.isNullOrEmpty().not()) {
                allOrders = it.data
                adapter?.updateOrders(allOrders, false)
            } else {
                binding.noData.isVisible = true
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


    override fun initControl() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivFilter.setOnClickListener {
                showBottomSheet()
            }
        }
    }

    override fun initView() {
        val initialList = emptyList<AllOrderOrderData>()
        viewModel = ViewModelProvider(this)[M5ViewModal::class.java]
//        getAllOrder(null)
        adapter = OrderAdapter(initialList, object : OrderAdapter.Click {
            override fun clickItem(position: Int, orderID: String) {
                moveToActivity(OrderDetailActivity::class.java, orderID)
            }
        }, false)
        binding.rvOrders.adapter = adapter
    }

    private fun moveToActivity(destination: Class<out Activity>, orderID: String) {
        val intent = Intent(this, destination)
        intent.putExtra("ORDER_ID", orderID)  // Pass orderID to the next activity
        startActivity(intent)
    }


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
                        showToast("Please select any")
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
                lastSelectedReasonForFilter = 1
            }
            reason2.setOnClickListener {
                selectedReason = 2
                lastSelectedReasonForFilter = 2
            }
            reason3.setOnClickListener {
                selectedReason = 7
                lastSelectedReasonForFilter = 3
            }
            reason4.setOnClickListener {
                selectedReason = 8
                lastSelectedReasonForFilter = 4
            }
            reson7.setOnClickListener {
                selectedReason = 9
                lastSelectedReasonForFilter = 5
            }
        }
    }

    private fun filterData(type: Int) {
        val isTypeTwoSelected = type == 2
        val filteredOrders = when (type) {
            0 -> {
                // Type 0: Return all orders
                allOrders
            }

            2 -> {
                // Type 2: Filter orders with statuses 0-6
                val validStatuses = listOf(0, 1, 2, 3, 4, 5, 6)
                allOrders.filter { order -> validStatuses.contains(order.status) }
            }

            3 -> {
                // Type 3: Filter orders with status 7
                allOrders.filter { order -> order.status == 7 }
            }

            4 -> {
                // Type 4: Filter orders with status 8
                allOrders.filter { order -> order.status == 8 }
            }

            5 -> {
                // Type 5: Filter orders with status 9
                allOrders.filter { order -> order.status == 9 }
            }

            else -> {
                // Default case: Return an empty list
                emptyList()
            }
        }
        adapter?.updateOrders(filteredOrders, isTypeTwoSelected)
        updateNoDataFoundTxt()
        binding.noData.isVisible = filteredOrders.isEmpty()

    }

    private fun updateNoDataFoundTxt() {
        binding.noData.text = when (lastSelectedReasonForFilter) {
            1 -> {
                getString(R.string.no_order_found)
            }

            2 -> {
                getString(R.string.no_ongoing_order_found)
            }

            3 -> {
                getString(R.string.no_delivered_order_found)
            }

            4 -> {
                getString(R.string.no_cancelled_order_found)
            }

            5 -> {
                getString(R.string.no_rejected_order_found)
            }

            else -> {
                getString(R.string.no_order_found)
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







