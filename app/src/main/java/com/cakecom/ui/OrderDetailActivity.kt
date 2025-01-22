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
import android.widget.Toast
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
import com.cakecom.response.OrderDetailCartItem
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
    private var orderID: String = ""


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

    private fun initAdapter(data: OrderDetaiOrderData) {
        adapter?.updateOrders(data.cartItems)
    }

    private fun observer() {
        viewModel.orderDetailResponse.observe(this) { response ->
            if (response.message == "Order fetched successfully.") {
                binding.scv.visibility = View.VISIBLE
                updateOrderStatus(response.data.status)
                setTheOrderDetail(response.data)
                initAdapter(response.data)
            } else {
                binding.scv.visibility = View.GONE
                showToast(response.message)
            }
        }

        viewModel.cancelOrderResponse.observe(this) {
            if (it.success) {
                showCancelOrderSuccess()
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
            if (data.status == 7) {
                binding.apply {
                    consTrac.isVisible = false
                    vLineRed.isVisible = false
                    btnCancelOrder.isVisible = true
                    tvPaymentMethod.isVisible = false
                    ivCard.isVisible = false
                    tvDebitCard.isVisible = false
                    btnCancelOrder.text = "Lets see you in M7"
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
            if ((data.status == 0 || data.status == 1)) {
                btnCancelOrder.isVisible = true
            }

            orderId.text = "Order ID - #${data.orderId}"
            tvDeliveryTime.text =
                Const.combinationOfDateAndTime(data.deliveryDate, data.timeSlot)
            tvRecipientName.text = data.address.recipientName
            tvPhoneNumber.text =
                "Phone Number: ${data.address.countryCode} -${data.address.mobileNumber}"
            tvAddress.text = Const.getAddressFromLatLong(
                this@OrderDetailActivity,
                data.address.latitude,
                data.address.longitude
            )
            tvToValue.text = if (data.cardMessage.to.isNullOrBlank()) "NA" else data.cardMessage.to
            tvFromValue.text =
                if (data.cardMessage.from.isNullOrBlank()) "NA" else data.cardMessage.from
            tvMessageValue.text =
                if (data.cardMessage.additionalMessage.isNullOrBlank()) "NA" else data.cardMessage.additionalMessage

            if (data.paymentOption == "COD") {
                binding.ivCard.setImageResource(R.drawable.ic_cod)
            } else {
                binding.ivCard.setImageResource(R.drawable.ic_visa_card)
            }
            tvDebitCard.text = if (data.paymentOption.isNullOrBlank()) "NA" else data.paymentOption
            tvAmount.text =
                if (data.price == null || data.price == 0.0) "NA" else "KWD ${data.price.toInt()}"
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
        val initialList = emptyList<OrderDetailCartItem>()
        adapter = OrderDeatilAdapter(initialList, object : OrderDeatilAdapter.Click {
            override fun clickItem(position: Int) {}

        })
        binding.consOrderItem.adapter = adapter
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        orderID = intent.getStringExtra("ORDER_ID") ?: ""
        getOrderDetailByID(orderID)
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
        var selectedReason: String? = null
        binding.backButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
        binding.confirmButton.setOnClickListener {
            if (selectedReason.isNullOrEmpty()) {
                // Show an error message or prompt the user to select a reason
                Toast.makeText(this, "Please select a reason", Toast.LENGTH_SHORT).show()
            } else {
                selectedReason?.let { it1 ->
                    cancelOrder(it1)
                }
                bottomSheetDialog?.dismiss()
            }
        }

        binding.reason1.setOnClickListener {
            selectedReason = "reason1"
        }
        binding.reason2.setOnClickListener {
            selectedReason = "reason2"
        }
        binding.reason3.setOnClickListener {
            selectedReason = "reason3"
        }
        binding.reason4.setOnClickListener {
            selectedReason = "reason4"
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
                orderId
            )
        } else {
            checkInternet()
        }
    }

    private fun cancelOrder(reason: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            val request = DeleteOrderRequest(reason)
            viewModel.cancelOrder(
                SharedPreference.get(this).accessToken,
                orderID,
                request
            )
        } else {
            checkInternet()
        }
    }


    private fun updateOrderStatus(status: Int) {
        val dotDrawables = listOf(
            R.drawable.ic_red_dot, // Filled dot for active statuses
            R.drawable.ic_ellipse  // Empty dot for inactive statuses
        )

        binding.apply {
            // Update dot backgrounds
            val dots = listOf(dot1, dot2, dot3, dot4)
            dots.forEach { it.setBackgroundResource(dotDrawables[1]) } // Set all to inactive
            for (i in 0 until status.coerceAtMost(dots.size)) {
                dots[i].setBackgroundResource(dotDrawables[0]) // Activate dots based on status
            }

            // Determine progress based on specific statuses
            val progress = when (status) {
                1, 3 -> 0      // Set to 0 for status 1 or 3
                5 -> 50        // Set to 50 for status 5
                7 -> 75        // Set to 75 for status 7
                else -> 0      // Default to 0 for other statuses
            }
            statusSeekBar.progress = progress

            // Update SeekBar appearance
            val progressDrawable = ContextCompat.getDrawable(
                this@OrderDetailActivity,
                R.drawable.custom_seekba
            )?.mutate()
            val progressColor =
                if (progress > 0) "#FF0000" else "#E0E0E0" // Red for active, grey for inactive
            progressDrawable?.setTint(Color.parseColor(progressColor))
            statusSeekBar.progressDrawable = progressDrawable
        }
    }
}

