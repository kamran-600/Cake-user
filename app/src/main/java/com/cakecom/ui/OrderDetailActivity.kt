package com.cakecom.ui

import Const
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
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
import com.cakecom.request.DeleteOrderRequest
import com.cakecom.response.OrderDetaiOrderData
import com.cakecom.ui.adapters.OrderDeatilAdapter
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
        initAdapter()
    }

    private fun initAdapter() {
    }

    private fun observer() {
        updateOrderStatus(1)
        viewModel.orderDetailResponse.observe(this) {
            if (it.message == "Order fetched successfully.") {
                setTheOrderDetail(it.data)
            } else {
                showToast(it.message)
            }
        }

        viewModel.cancelOrderResponse.observe(this) {
            if (it.success) {
                showCancelOrderSuccess()
                onBackPressedDispatcher.onBackPressed()
            } else {
                showToast(it.message)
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

    private fun setTheOrderDetail(data: OrderDetaiOrderData) {
        binding.apply {
            if (data.status == 2) {
                binding.apply {
                    consTrac.isVisible = false
                    tvPaymentMethod.isVisible = false
                    ivCard.isVisible = false
                    tvDebitCard.isVisible = false
                    btnCancelOrder.text = "Rate Delivery Boy"
                    btnCancelOrder.setTextColor(
                        ContextCompat.getColor(
                            this@OrderDetailActivity,
                            R.color.white
                        )
                    )
                    btnCancelOrder.setBackgroundColor(
                        ContextCompat.getColor(
                            this@OrderDetailActivity,
                            R.color.red
                        )
                    )
                }
            }
            if (data.status == 8) {
                btnCancelOrder.isVisible = false
            }
            orderId.text = "Order ID - #${data.orderId}"
            tvDeliveryTime.text = Const.combinationOfDateAndTime(data.deliveryDate, data.timeSlot)
            tvRecipientName.text = data.address.recipientName
            tvPhoneNumber.text =
                "Phone Number: ${data.address.countryCode} -${data.address.mobileNumber}"
            tvAddress.text = Const.getAddressFromLatLong(
                this@OrderDetailActivity,
                data.address.latitude,
                data.address.longitude
            )
            tvToValue.text = data.cardMessage.to
            tvFromValue.text = data.cardMessage.from
            tvMessageValue.text = data.cardMessage.additionalMessage
            tvMessageValue.text = data.cardMessage.additionalMessage
            tvDebitCard.text = data.paymentOption
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            btnCancelOrder.setOnClickListener {
                if (binding.btnCancelOrder.text == "Cancel Order") {
                    showBottomSheet()
                } else {
                    showToast("opening Rating bottom sheet")
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initViews() {
        val stringList = listOf("Item 1", "Item 2")
        adapter = OrderDeatilAdapter(stringList, object : OrderDeatilAdapter.Click {
            override fun clickItem(position: Int) {
                TODO("Not yet implemented")
            }

        })
        binding.consOrderItem.adapter = adapter
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        getOrderDetailByID("67723a1959715d64b5eef3fc")
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun showBottomSheet() {
        val bottomSheetDialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
        val binding = CancelOrderBottomBinding.inflate(LayoutInflater.from(this))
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
            cancelOrder()
            bottomSheetDialog?.dismiss()
        }
    }


    private fun showCancelOrderSuccess() {
        val dialogBuilder = AlertDialog.Builder(this)
        val popBinding: PopupLayoutBinding = PopupLayoutBinding.inflate(layoutInflater)
        val frameLayout = FrameLayout(this)
        frameLayout.setPadding(40, 40, 40, 40)
        frameLayout.addView(popBinding.root)
        dialogBuilder.setView(frameLayout)
        dialogBuilder.setCancelable(false)
        val alertDialog = dialogBuilder.create()
        alertDialog.window?.setBackgroundDrawableResource(R.drawable.bg_outline_grey_with_large_radius)
        alertDialog.show()
        popBinding.tvPermissionHeading.text = "Order Cancelled Successfully"
        popBinding.tvArabic.isVisible = false
        popBinding.popupImageView.setImageDrawable(this.getDrawable(R.drawable.success))
        Handler().postDelayed({
            alertDialog.dismiss()
            onBackPressedDispatcher.onBackPressed()
        }, 1000)
    }

    private fun getOrderDetailByID(orderId: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getOrderByID(
                SharedPreference.get(this).accessToken,
                "675bdfb99077cb821c73bb4d"
            )
        } else {
            checkInternet()
        }
    }

    private fun cancelOrder() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            val request = DeleteOrderRequest("changes my mind")
            viewModel.cancelOrder(
                SharedPreference.get(this).accessToken,
                "67724f0759715d64b5eef86d",
                request
            )
        } else {
            checkInternet()
        }
    }



    fun updateOrderStatus(status: Int) {
        val dotDrawables = listOf(
            R.drawable.ic_red_dot, // Filled dot for active statuses
            R.drawable.ic_ellipse  // Empty dot for inactive statuses
        )

        binding.apply {
            // Reset all dots to inactive
            val dots = listOf(dot1, dot2, dot3, dot4)
            dots.forEach { it.setBackgroundResource(dotDrawables[1]) }

            // Activate dots based on the status
            for (i in 0 until status) {
                dots[i].setBackgroundResource(dotDrawables[0])
            }

            // Update SeekBar progress based on the status
            // Assuming 4 total statuses and status is 1-indexed (1 to 4)
            val progress = when (status) {
                1 -> 25 // 25% for 1st status
                2 -> 50 // 50% for 2nd status
                3 -> 75 // 75% for 3rd status
                4 -> 100 // 100% for 4th status
                else -> 0 // Default to 0 if no valid status
            }
            statusSeekBar.progress = progress

            // Update SeekBar progress color dynamically
            val progressDrawable = ContextCompat.getDrawable(this@OrderDetailActivity, R.drawable.custom_seekba)?.mutate()
            val progressColor = if (status > 0) "#FF0000" else "#E0E0E0" // Red for active, grey for inactive
            progressDrawable?.setTint(Color.parseColor(progressColor))
            statusSeekBar.progressDrawable = progressDrawable
        }
    }



}

