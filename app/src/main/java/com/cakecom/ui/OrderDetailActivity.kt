package com.cakecom.ui

import Const
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.CancelOrderBottomBinding
import com.cakecom.databinding.OrderDetailActivityBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.databinding.RatingDialogBinding
import com.cakecom.request.DeleteOrderRequest
import com.cakecom.request.RateDeliveryBoyRequest
import com.cakecom.request.RateProductRequest
import com.cakecom.response.OrderDetaiOrderData
import com.cakecom.response.OrderDetailCartItem
import com.cakecom.ui.adapters.OrderDeatilAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showSuccessDialog
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity


class OrderDetailActivity : BaseActivity() {
    lateinit var viewModel: M5ViewModal
    var adapter: OrderDeatilAdapter? = null
    lateinit var binding: OrderDetailActivityBinding
    var dialog: BottomSheetDialog? = null
    private var orderID: String = ""
    private var status: Boolean = false

    private var deliveryPartnerId = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = OrderDetailActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    private fun initAdapter(data: OrderDetaiOrderData) {
        adapter?.updateOrders(data.cartItems, data.status, data.productRatings)
    }

    private fun observer() {
        viewModel.orderDetailResponse.observe(this) { response ->
            if (response.message == "Order fetched successfully.") {
                binding.scv.visibility = View.VISIBLE
                status = response.data.status == 7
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
//                showCancelOrderSuccess()
                showSuccessDialog(title = getString(R.string.order_cancelled_successfully)){
                    onBackPressedDispatcher.onBackPressed()
                }
            } else {
                showToast(it.message)
            }
        }

        viewModel.rateProductApiResponse.observe(this) {
            showToast(it.message.toString())
            finish()
        }

        viewModel.rateDeliveryBoyApiResponse.observe(this) {
            showToast(it.message.toString())
            finish()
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
                    consTrac.isVisible = true
                    vLineRed.isVisible = true
                    btnCancelOrder.isVisible = true
                    tvPaymentMethod.isVisible = true
                    ivCard.isVisible = false
                    tvDebitCard.isVisible = false
                    btnCancelOrder.text = getString(R.string.rate_delivery_boy)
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
                    data.deliveryBoyRating?._id?.let{
                        btnCancelOrder.isVisible = false
                        clDeliveryBoyRating.isVisible = true
                        rateBar.rating = data.deliveryBoyRating.rating?.toFloat() ?: 0f
                        tvReviews.text = data.deliveryBoyRating.review
                    }
                }
            }
            if ((data.status == 0 || data.status == 1)) {
//                btnCancelOrder.isVisible = true

            }

            orderId.text = getString(R.string.orderID_, data.orderId)
            tvDeliveryTime.text =
                Const.combinationOfDateAndTime(data.deliveryDate, data.timeSlot)
            tvRecipientName.text = data.address.recipientName

            deliveryPartnerId = data.deliveryPartnerId ?: ""

            tvPhoneNumber.text =
                getString(
                    R.string.phone_number,
                    data.address.countryCode,
                    data.address.mobileNumber
                )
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
            tvDebitCard.text = if (data.paymentOption.isNullOrBlank()) "NA" else {
                ivCard.isVisible = true
                tvDebitCard.isVisible = true
                data.paymentOption
            }
            tvAmount.text =
                if (data.price == null || data.price == 0.0) "NA" else "KWD ${data.price.toInt()}"
        }
    }


    override fun initControl() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            btnCancelOrder.setOnClickListener {
                if (binding.btnCancelOrder.text == "Cancel Order") {
                    showCancelOrderBottomSheet()
                } else { // Rate Delivery Boy
                    showRatingDialog(orderId = orderID, deliveryPartnerId = deliveryPartnerId)
                }
            }
        }
    }

    override fun initView() {
        orderID = intent.getStringExtra("ORDER_ID") ?: ""

        val initialList = emptyList<OrderDetailCartItem>()
        adapter = OrderDeatilAdapter(initialList, onRateClick = { productId ->
            showRatingDialog(orderId = orderID, productId = productId)
        }, status = status, productRatings = null)
        binding.consOrderItem.adapter = adapter
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        getOrderDetailByID(orderID)
    }


    fun showCancelOrderBottomSheet() {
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
                Toast.makeText(this, getString(R.string.please_select_a_reason), Toast.LENGTH_SHORT).show()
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
        binding.otherReason.setOnClickListener {
            selectedReason = "otherReason"
        }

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
            val dots = listOf(dot1, dot2, dot3, dot4, dot5)
            dots.forEach { it.setBackgroundResource(dotDrawables[1]) } // Set all dots to inactive

            // Determine progress level and active dots based on status
            val (progress, activeDots) = when (status) {
                0 -> Pair(0, 1) // Pending
                1, 2 -> Pair(25, 2) // Confirm or Preparing
                3, 4, 10 -> Pair(50, 3) // Prepared, Assigned, Going to Pick
                5, 6 -> Pair(75, 4) // Shipped or Picked Up
                7 -> Pair(100, 5) // Delivered
                8, 9 -> Pair(0, 0) // Cancelled or Rejected (no progress)
                else -> Pair(0, 1) // Default to Pending
            }

            //reset all status text

            binding.tvPending.setTextColor(resources.getColor(R.color.light_black, null))
            binding.tvAccepted.setTextColor(resources.getColor(R.color.light_black, null))
            binding.tvPacked.setTextColor(resources.getColor(R.color.light_black, null))
            binding.tvDispatched.setTextColor(resources.getColor(R.color.light_black, null))
            binding.tvDelivered.setTextColor(resources.getColor(R.color.light_black, null))

            // Activate dots up to the current progress level
            for (i in 0 until activeDots) {
                dots[i].setBackgroundResource(dotDrawables[0])
                if (i == 0) binding.tvPending.setTextColor(resources.getColor(R.color.black, null))
                if (i == 1) binding.tvAccepted.setTextColor(resources.getColor(R.color.black, null))
                if (i == 2) binding.tvPacked.setTextColor(resources.getColor(R.color.black, null))
                if (i == 3) binding.tvDispatched.setTextColor(resources.getColor(R.color.black, null))
                if (i == 4) binding.tvDelivered.setTextColor(resources.getColor(R.color.black, null))

            }

            // Update SeekBar progress based on active dots
            val progressPercentage = activeDots * 20 // Each dot represents 20% progress
//            statusSeekBar.progress = progressPercentage

            // Update SeekBar appearance
//            val progressDrawable = ContextCompat.getDrawable(
//                this@OrderDetailActivity,
//                R.drawable.custom_seekba
//            )?.mutate()
//            progressDrawable?.setTint(Color.parseColor(getStatusByValue(status).second))
//            statusSeekBar.progressDrawable = progressDrawable
            statusSeekBar.progress = progressPercentage
        }
    }


    // Helper method to retrieve status and color (already provided)
    fun getStatusByValue(statusValue: Int): Pair<String, String> {
        val statusMap = mapOf(
            0 to Pair("PENDING", "#D30000"), // Gray color
            1 to Pair("CONFIRMED", "#D30000"), // Green color
            2 to Pair("PREPARING", "#D30000"), // Orange color
            3 to Pair("PREPARED", "#D30000"), // A light orange-red color
            4 to Pair("ASSIGNED", "#D30000"), // Blue color
            5 to Pair("SHIPPED", "#D30000"), // Cyan color
            6 to Pair("PICKED_UP", "#D30000"), // Magenta color
            7 to Pair("DELIVERED", "#D30000"), // Green color
            8 to Pair("CANCELLED", "#D30000"), // Red color
            9 to Pair("REJECTED", "#D30000"), // Red color
            10 to Pair("GOING_TO_PICK", "#D30000") // Orange-red color
        )
        return statusMap[statusValue] ?: Pair("UNKNOWN STATUS", "#D30000") // Default to black
    }


    private fun showRatingDialog(
        orderId: String,
        productId: String = "",
        deliveryPartnerId: String = ""
    ) {
        val dialogBuilder = MaterialAlertDialogBuilder(this)
        val bindings = RatingDialogBinding.inflate(LayoutInflater.from(this))
        dialogBuilder.setView(bindings.root)
        dialogBuilder.setCancelable(true)
        var ratings = 0f
        val alertDialog = dialogBuilder.create()
//        alertDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.show()
        bindings.ivClose.setOnClickListener {
            alertDialog.dismiss()
        }

        bindings.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            ratings = rating
            bindings.ratingTxt.text = getString(R.string.rating_5, rating.toString())
        }
        bindings.btnContinue.setOnClickListener {
            when {
                ratings.toInt() == 0 -> {//|| bindings.etReason.text.toString().isEmpty()
                    showToast(getString(R.string.please_enter_area))
                }

                bindings.etReason.text.toString().isEmpty() -> {
                    showToast(getString(R.string.please_give_review))
                }

                else -> {
                    alertDialog.dismiss()
//                   "Rate and review Api Call"

                    if (deliveryPartnerId.isNotEmpty()) {
                        viewModel.rateDeliveryBoyApi(
                            SharedPreference.get(this).accessToken,
                            request = RateDeliveryBoyRequest(
                                deliveryBoyId = deliveryPartnerId,
                                orderId = orderId,
                                rating = ratings.toDouble(),
                                review = bindings.etReason.text.toString().trim()
                            )
                        )
                        return@setOnClickListener
                    }

                    viewModel.rateProductApi(
                        accessToken = SharedPreference.get(this).accessToken,
                        request = RateProductRequest(
                            orderId = orderId,
                            productId = productId,
                            rating = ratings.toDouble(),
                            review = bindings.etReason.text.toString().trim()
                        )
                    )


                }
            }
        }
    }

}

