package com.cakecom.ui.fragment

import ConstantsUtil
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.BottomCalenderBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.databinding.FragmentCartBinding
import com.cakecom.databinding.ShowImageBottomSheetBinding
import com.cakecom.request.DeleteMultipleCartItemsRequest
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.response.RequestCalculateCharge
import com.cakecom.response.RequestPlaceOrder
import com.cakecom.response.ResponseCategoryByType
import com.cakecom.response.UpdateToCartRequest
import com.cakecom.ui.DestinationLatLng
import com.cakecom.ui.SharedMapFragment
import com.cakecom.ui.adapters.AddToCartAdapter
import com.cakecom.ui.adapters.AddonCatAdapter
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.ProductAdapter
import com.cakecom.ui.adapters.TimeSlotAdapter
import com.cakecom.ui.adapters.click
import com.cakecom.ui.adapters.onCLicks
import com.cakecom.ui.cardMessage.CardMessageActivity
import com.cakecom.ui.changeRecipientLocation.ChangeRecipientLocationActivity
import com.cakecom.ui.paymentMethod.PaymentMethodActivity
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.ui.promocode.PromocodeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.showToast
import com.cakecom.utils.toFormattedDate
import com.cakecom.viewModels.CartViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale


class CartFragment : Fragment() {
    lateinit var binding: FragmentCartBinding
    lateinit var bindingBottomDate: BottomCalenderBinding
    var dialog: BottomSheetDialog? = null
    private lateinit var viewModel: CartViewModel
    private var addressId = ""
    val timeSlotList = listOf(
        "10:00 AM-11:00 AM",
        "11:00 AM-12:00 PM",
        "12:00 PM-01:00 PM",
        "01:00 PM-02:00 PM",
        "02:00 PM-03:00 PM",
        "03:00 PM-04:00 PM",
        "04:00 PM-05:00 PM",
        "05:00 PM-06:00 PM",
        "06:00 PM-07:00 PM",
        "07:00 PM-08:00 PM",
        "08:00 PM-09:00 PM",
        "09:00 PM-10:00 PM"
    )


    private var today = LocalDate.now()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    private val selectedDates = mutableListOf<LocalDate>()
    private var categoryAdapter: ProductAdapter? = null
    private var categoryGroupList = ArrayList<ResponseCategoryByType.Data>()
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView
    private var latitude = 0.0
    private var longitude = 0.0
    var promocode = ""
    private var cartId = ""
    private var totalAmout = ""
    var quantity = 0

    private lateinit var cartAdapter: AddToCartAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        binding = FragmentCartBinding.inflate(layoutInflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initAdapter()
        initControl()
        observer()

    }

    fun initAdapter() {

        categoryAdapter =
            ProductAdapter(requireContext(), categoryGroupList ?: arrayListOf(), object : click {
                override fun onClick(position: Int) {
                    viewModel.addToCart(
                        accessToken = SharedPreference.get(requireContext()).accessToken,
                        request = AddToCartRequest(
                            colour = null,
                            flavour = null,
                            message = null,
                            printOnCake = null,
                            productId = categoryGroupList[position]._id.toString(),
                            shape = null,
//                            toppings = arrayListOf(),
                            toppings = null,
                            writeOnCake = null,
                            combinationImage = null
                        )
                    )

                }
            }, 1)
        binding.rvAddOns.adapter = categoryAdapter
    }


    fun initViews() {
        viewModel = ViewModelProvider(this)[CartViewModel::class.java]
        //   hitCategoryApi("ballons", "")
        binding.clDateTime.isVisible = false
        binding.clUserAddress.isVisible = false
        binding.clMain.isVisible = false
        binding.btnContinue.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#6D6D6D"))
        viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)
        childFragmentManager
            .beginTransaction()
            .replace(R.id.mapFragment, SharedMapFragment(requireContext()), "map")
            .commit()


    }


    fun initControl() {
        viewModel.httpCalculateDeliveryCharge(
            SharedPreference.get(requireContext()).accessToken,
            RequestCalculateCharge(null, binding.ivAvailablePoints.isChecked, null)
        )
        binding.ivAvailablePoints.setOnCheckedChangeListener { buttonView, isChecked ->
            if (buttonView.isPressed) {

                viewModel.httpCalculateDeliveryCharge(
                    SharedPreference.get(requireContext()).accessToken,
                    RequestCalculateCharge(addressId, isChecked, null)
                )

            }
        }
        binding.btnAddDateTime.setOnClickListener {
            CalenderDateBottom()
        }
        binding.btnChangeDeliveryDateTime.setOnClickListener {
            CalenderDateBottom()
        }
        binding.tvApply.setOnClickListener {
            if (promocode.isNullOrEmpty()) {
                var intent = Intent(requireContext(), PromocodeActivity::class.java)
                startActivityForResult(intent, 111)
            } else {
                promocode = ""
                binding.tvApply.text = context?.getString(R.string.apply)
                binding.tvPromocode.text = ""
            }
        }
        binding.btnAddCardMsg.setOnClickListener {
            var intent = Intent(requireContext(), CardMessageActivity::class.java)
            startActivityForResult(intent, 112)
        }
        binding.btnAddRecipientDetails.setOnClickListener {
            val intent = Intent(requireContext(), ChangeRecipientLocationActivity::class.java)
            resultLauncher.launch(intent)
        }
        binding.btnUserChange.setOnClickListener {

            val intent = Intent(requireContext(), ChangeRecipientLocationActivity::class.java)
            resultLauncher.launch(intent)

        }
        /*   binding.btnBalloons.setOnClickListener {
             //  hitCategoryApi("ballons", "")
               updateButtonStyles(binding.btnBalloons)

           }
           binding.btnCandles.setOnClickListener {
            //   hitCategoryApi("candles", "")
               updateButtonStyles(binding.btnCandles)

           }
           binding.btnCelebration.setOnClickListener {
            //   hitCategoryApi("celebration", "")
               updateButtonStyles(binding.btnCelebration)
           }*/

        binding.btnContinue.setOnClickListener {

            if (::cartAdapter.isInitialized) {
                if (cartAdapter?.list?.any { it?.product?.titleEn.isNullOrEmpty() || it?.product?.isDeleted == true || it?.product?.inStock == false } == true) {

                    val unavailableCartItems = cartAdapter?.list?.filter {
                        it?.product?.titleEn.isNullOrEmpty() ||
                                it?.product?.isDeleted == true ||
                                it?.product?.inStock == false
                    }?.map { it?._id }


                    val dialogBuilder = MaterialAlertDialogBuilder(requireContext())
                    dialogBuilder.setMessage(getString(R.string.unable_to_place_order_because_some_items_are_unavailable))
                    dialogBuilder.setPositiveButton(
                        getString(R.string.remove_unavailable_items)
                    ) { dialog, _ ->
                        dialog.dismiss()
                        viewModel.deleteMultipleCartItemsApi(
                            accessToken = SharedPreference.get(requireContext()).accessToken,
                            request = DeleteMultipleCartItemsRequest(items = unavailableCartItems)
                        )
                    }
                    val dialog = dialogBuilder.create()

                    // After the dialog is created, you can access the message TextView and change the font
                    dialog.setOnShowListener {
                        // Change the font of the message TextView
                        val messageTextView = dialog.findViewById<TextView>(android.R.id.message)
                        messageTextView?.typeface =
                            ResourcesCompat.getFont(requireContext(), R.font.nunitosansbold)

                        // Change the font of the positive button
                        val positiveButton = dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                        positiveButton?.setTextColorRes(R.color.red)
                        positiveButton?.typeface =
                            ResourcesCompat.getFont(requireContext(), R.font.nunitosanssemibold)
                    }

                    dialog.show()



//                    showToast(getString(R.string.unable_to_place_order_because_some_items_are_unavailable))
                    return@setOnClickListener
                }
            }
            if (validation()) {
                var model = RequestPlaceOrder(
                    addressId,
                    RequestPlaceOrder.CardMessage(
                        binding.tvMessage.text.toString(),
                        binding.tvFromName.text.toString(),
                        binding.tvToName.text.toString(),
                    ),
                    binding.DeliveryDateTime.text.toString().split("|")[0].trim(),
                    "0",
                    promocode,
                    binding.DeliveryDateTime.text.toString().split("|")[1].trim(),
                    "",
                    binding.ivAvailablePoints.isChecked
                )
                PaymentMethodActivity.modelData = model
                startActivity(
                    Intent(requireContext(), PaymentMethodActivity::class.java)
                        .putExtra("amount", totalAmout.toString())
                )
            }
        }

    }


    /*
        private fun updateButtonStyles(selectedButton: TextView) {
            // Reset styles for all buttons
            val buttons = listOf(binding.btnBalloons, binding.btnCandles, binding.btnCelebration)
            buttons.forEach { button ->
                button.setTextColor(requireContext().getColor(R.color.black))
                button.setBackgroundResource(R.drawable.bg_round_brown)
            }

            // Set styles for the selected button
            selectedButton.setTextColor(requireContext().getColor(R.color.red))
            selectedButton.setBackgroundResource(R.drawable.corner_round_white)
        }
    */


    var resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == 110) {
                // There are no request codes
                val data: Intent? = result.data
                if (!data?.getStringExtra("address").isNullOrEmpty()) {
                    binding.tvUserDetails.text =
                        data?.getStringExtra("address") + "\n" + data?.getStringExtra("phone")
                    binding.tvUserName.text = data?.getStringExtra("name")
                    binding.clUserAddress.isVisible = true

                    if (binding.clUserAddress.isVisible && binding.clDateTime.isVisible) {
                        binding.btnContinue.backgroundTintList =
                            ColorStateList.valueOf(Color.parseColor("#D30000"))
                    }

                    binding.btnAddRecipientDetails.isVisible = false
                    addressId = data?.getStringExtra("addressId").toString()
                    viewModel.httpCalculateDeliveryCharge(
                        SharedPreference.get(requireContext()).accessToken,
                        RequestCalculateCharge(addressId, binding.ivAvailablePoints.isChecked, null)
                    )
                    latitude = data?.getStringExtra("lat").toString().toDouble()
                    longitude = data?.getStringExtra("lng").toString().toDouble()
                    var fragment = childFragmentManager.findFragmentByTag("map")
                    if (fragment is SharedMapFragment) {
                        fragment.removePoly(LatLng(latitude, longitude))
                        fragment.drawRoute(
                            LatLng(latitude, longitude),
                            LatLng(
                                DestinationLatLng.DestinationLat,
                                DestinationLatLng.DestinationLng
                            )
                        )
                    }
                }
            }
        }

    fun observer() {
        viewModel.responseAddon.observe(viewLifecycleOwner) {
            binding.rvAddon.adapter =
                AddonCatAdapter(it.data ?: arrayListOf(), requireContext(), object : onCLicks {
                    override fun selectCat(id: String) {
                        hitCategoryApi(id)
                    }

                })
            if (it.data != null) {
                hitCategoryApi(it.data?.get(0)?._id.toString())
            }
        }
        viewModel.addToCartResponse.observe(viewLifecycleOwner) {

            viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)

        }
        viewModel.responseCalculateCharge.observe(viewLifecycleOwner) {
            binding.DeliveryFee.text = "KWD " + it.data?.deliveryFee.toString()

            if (it.data?.availableLoyaltyPoints?.toDouble()?.toInt() == 0) {
                binding.ivAvailablePoints.isEnabled = false
            }
            binding.tvAvailablePoints.text =
                getString(
                    R.string.available_points_,
                    it.data?.availableLoyaltyPoints?.toDouble()?.toInt()
                        ?.minus(it.data?.loyaltyPointsUsedValue?.toDouble()?.toInt() ?: 0)
                        .toString()
                )
            binding.Discount.text = "- KWD " + it.data?.promoDiscount.toString()
            if ((it.data?.promoDiscount?.toDouble() ?: 0.0) > 0) {
                binding.Discount.isVisible = true
                binding.tvDiscount.isVisible = true
            } else {
                binding.Discount.isVisible = false
                binding.tvDiscount.isVisible = false
            }
            binding.TotalAmount.text = "KWD " + ((it.data?.totalPrice?.toDouble()
                ?: 0.0) + (it.data?.deliveryFee?.toDouble() ?: 0.0)).toString()
            binding.tvTotalCharge.text = "KWD " + ((it.data?.totalPrice?.toDouble()
                ?: 0.0) + (it.data?.deliveryFee?.toDouble() ?: 0.0)).toString()
            totalAmout =
                ((it.data?.totalPrice?.toDouble() ?: 0.0) + (it.data?.deliveryFee?.toDouble()
                    ?: 0.0)).toString()
        }
        viewModel.GetAllCartAItemResponse.observe(viewLifecycleOwner) {

            viewModel.httpAddon(SharedPreference.get(requireContext()).accessToken)
            viewModel.httpCalculateDeliveryCharge(
                SharedPreference.get(requireContext()).accessToken,
                RequestCalculateCharge(addressId, binding.ivAvailablePoints.isChecked, promocode)
            )
            if (it.data.isNullOrEmpty()) {
                binding.clMain.isVisible = false
                binding.empty.isVisible = true
                binding.btnContinue.setTextColor(
                    ContextCompat.getColorStateList(
                        requireContext(),
                        R.color.darkgrey
                    )
                )
            } else {
                binding.clMain.isVisible = true
                binding.empty.isVisible = false
//                binding.btnContinue.backgroundTintList = ColorStateList.valueOf(requireContext().getColor(R.color.red))


                binding.SubTotal.text =
                    "KWD " + (it.data?.map { it?.totalPrice?.toDouble() ?: 0.0 }?.sum()).toString()
                viewModel.httpGetLoyaltyPoints(SharedPreference.get(requireContext()).accessToken)


                cartAdapter = AddToCartAdapter(requireContext(), it.data,
                    object : OnClickListener {
                        override fun onClick(position: Int, where: String, item: Int) {

                        }


                        override fun changeQty(
                            position: Int,
                            where: String,
                            item: Int,
                            data: GetAllCartAItemResponse.Data?,
                            cartId: String?
                        ) {
                            quantity = item
                            when (where) {
                                "add" -> {
                                    viewModel.updateToCart(
                                        accessToken = SharedPreference.get(requireContext()).accessToken,
                                        request = UpdateToCartRequest(
                                            colour = null,
                                            flavour = null,
                                            message = null,
                                            printOnCake = null,
//                                            productId = data?.product?._id.toString(),
                                            productId = null,
                                            shape = null,
                                            toppings = null,
                                            writeOnCake = null,
                                            quantity = item,
                                            combinationImage = null
                                        ), id = cartId
                                    )
                                }

                                "remove" -> {
                                    if (item == 0) {
                                        viewModel.deleteToCartID(
                                            url = ConstantsUtil.urlBase + ConstantsUtil.deleteToCartID + "/" + it.data?.get(
                                                position
                                            )?._id.toString(),
                                            SharedPreference.get(requireContext()).accessToken
                                        )
                                    } else {
                                        viewModel.updateToCart(
                                            accessToken = SharedPreference.get(requireContext()).accessToken,
                                            request = UpdateToCartRequest(
                                                colour = null,
                                                flavour = null,
                                                message = null,
                                                printOnCake = null,
//                                                productId = data?.product?._id.toString(),
                                                productId = null,
                                                shape = null,
                                                toppings = null,
                                                writeOnCake = null, quantity = item,
                                                combinationImage = null
                                            ), id = cartId
                                        )

                                    }
                                }

                                "edit" -> {
                                    var toppingListString = it.data?.get(position)?.toppings
                                    startActivity(Intent(
                                        requireContext(),
                                        ProductCustomizationActivity::class.java
                                    ).apply {
                                        putExtra(
                                            "productId",
                                            it.data?.get(position)?.product?._id
                                        )
                                        putExtra(
                                            "selectedColorId",
                                            it.data?.get(position)?.colour?._id
                                        )
                                        putExtra(
                                            "selectedFlavourId",
                                            it.data?.get(position)?.flavour?._id
                                        )
                                        putExtra(
                                            "selectedShapeId",
                                            it.data?.get(position)?.shape?._id
                                        )
                                        putExtra(
                                            "toppingListString",
                                            it.data?.get(position)?.toppings?.map { it?._id }
                                                ?.joinToString(",")
                                        )
                                        putExtra(
                                            "writeOnCake",
                                            it.data?.get(position)?.writeOnCake
                                        )
                                        putExtra("updateItemId", it.data?.get(position)?._id)


                                        putExtra(
                                            "printOnCake",
                                            it.data?.get(position)?.printOnCake
                                        )
                                        putExtra("come", "update")
                                        putExtra("quantity", quantity)
                                    })
                                    EditCart.quantity = quantity
                                }
                            }
                        }

                    },
                    onPrintPhotoClick = { printImageUrl ->
                        showPrintImage(printImageUrl)
                    })


                binding.rvAddItem.adapter = cartAdapter


            }
        }
        viewModel.updateToCartResponse.observe(viewLifecycleOwner) {
            viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)
        }
        viewModel.responseCategoryByType.observe(viewLifecycleOwner) {
            categoryGroupList.clear()
            if (it.data.isNullOrEmpty()) {
                binding.rvAddOns.isVisible = false
            } else {
                binding.rvAddOns.isVisible = true
                categoryGroupList.clear()
                categoryGroupList.addAll(it.data)
                categoryAdapter?.productList = categoryGroupList
                categoryAdapter?.notifyDataSetChanged()
            }

        }
        viewModel.responseDeleteToCartID.observe(viewLifecycleOwner) {
            showToast(getString(R.string.product_removed))
            viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)
        }
        viewModel.responseLoyalty.observe(viewLifecycleOwner) {
//            binding.tvAvailablePoints.text = it.data.toString()
            binding.tvAvailablePointsWeUse.text =
                getString(
                    R.string.user_can_use_points_as_kwd,
                    it.data?.maxRedeem.toString(),
                    it.data?.pointValue.toString()
                )
        }

        viewModel.deleteMultipleCartItemsResponse.observe(viewLifecycleOwner) {
            showToast(getString(R.string.unavailable_items_are_removed_from_cart))
            viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)
        }

        viewModel.error.observe(viewLifecycleOwner) {
            ErrorUtil.showError(requireContext(), it)
        }

        viewModel.progress.observe(viewLifecycleOwner) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }

    }

    private fun hitCategoryApi(type: String) {
        if (NetworkUtil.isConnectionAvailable(requireContext())) {
            viewModel.httpCategoryByType(

                accessToken = SharedPreference.get(requireContext()).accessToken,
                categiryId = type
            )
        } else {
            checkInternet()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 112) {
            if (!data?.getStringExtra("data").isNullOrEmpty()) {
                binding.tvMessage.isVisible = true
                binding.tvFromName.isVisible = true
                binding.tvMessage.text =
                    getString(R.string.message_) + data?.getStringExtra("message")
                if (binding.tvMessage.text.isNotEmpty() || binding.tvFromName.text.isNotEmpty() || binding.tvToName.text.isNotEmpty()) {
                    binding.btnAddCardMsg.text = getString(R.string.change_)
                }
                binding.tvToName.text = getString(R.string.to_) + data?.getStringExtra("to")
                binding.tvFromName.text = getString(R.string.from_) + data?.getStringExtra("from")
            }

        }
        if (requestCode == 111) {
            if (!data?.getStringExtra("promocode").isNullOrEmpty()) {
                promocode = data?.getStringExtra("promocodeName").toString()
                binding.tvPromocode.text = data?.getStringExtra("promocode")

                binding.tvApply.text = getString(R.string.clear)
                viewModel.httpCalculateDeliveryCharge(
                    SharedPreference.get(requireContext()).accessToken,
                    RequestCalculateCharge(
                        addressId,
                        true,
                        data?.getStringExtra("promocodeName").toString()
                    )
                )

            }
        }

    }


    fun getAvailableTimeSlots(timeSlotList: List<String>): List<String> {
        val currentTime = LocalTime.now() // Get current time
        val formatter = DateTimeFormatter.ofPattern(
            "hh:mm a",
            Locale.ENGLISH
        ) // Formatter for 12-hour time format
        val availableSlots = mutableListOf<String>()

        for (slot in timeSlotList) {
            // Split the time slot into start and end time
            val times = slot.split("-")

            if (times.isNotEmpty()) {
                val startTime = LocalTime.parse(times[0].trim(), formatter) // Parse start time

                // Compare current time with start time
                if (startTime.isAfter(currentTime)) {
                    availableSlots.add(slot) // Add future slots to the list
                }
            }
        }

        return availableSlots
    }


    fun CalenderDateBottom() {
        if (dialog != null) {
            dialog?.dismiss()
        }
        var timeSlot = ""
        val timeSlotList = getAvailableTimeSlots(timeSlotList)

        dialog = BottomSheetDialog(requireContext(), R.style.AppBottomSheetDialogTheme)
        bindingBottomDate = BottomCalenderBinding.inflate(LayoutInflater.from(requireContext()))
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.setContentView(bindingBottomDate.root)
        dialog?.behavior?.isDraggable = true
        dialog?.behavior?.isHideable = false
        dialog?.behavior?.isFitToContents = true
        dialog?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.show()
        monthCalendarView = bindingBottomDate.exOneCalendar
        bindingBottomDate.closeDrawer.setOnClickListener {
            dialog?.dismiss()
        }
        customCalender()
        bindingBottomDate.btnConfirm.setOnClickListener {
            if (selectedDates.size != 0 && timeSlot.isNotEmpty()) {
                binding.clDateTime.isVisible = true
                if (binding.clUserAddress.isVisible && binding.clDateTime.isVisible) {
                    binding.btnContinue.backgroundTintList =
                        ColorStateList.valueOf(Color.parseColor("#D30000"))
                }

                binding.btnAddDateTime.isVisible = false
                binding.DeliveryDateTime.text =
                    selectedDates[0].toString().toFormattedDate() + " | " + timeSlot
                dialog?.dismiss()
            } else if (selectedDates.size == 0) {
                showToast(getString(R.string.please_select_date))
            } else {
                showToast(getString(R.string.please_select_time))
            }


        }

        bindingBottomDate.rvTimeSlot.adapter =
            TimeSlotAdapter(requireContext(), timeSlotList, object : OnClickListener {
                override fun onClick(position: Int, where: String, item: Int) {
                    timeSlot = where
                }

                override fun changeQty(
                    position: Int,
                    where: String,
                    item: Int,
                    data: GetAllCartAItemResponse.Data?,
                    cartId: String?
                ) {

                }

            })

    }


    fun customCalender() {/*   if (sharedPreference.language.contentEquals("ar")) {
               binding.ivBack.rotation = 180F
               bindingBottomRescheduleVisit.previousMonthButton.rotation = 180F
               bindingBottomRescheduleVisit.nextMonthButton.rotation = 180F
           }*/
        val daysOfWeek = daysOfWeek()

        val legendLinearLayout =
            bindingBottomDate.legendLayout.root.findViewById<LinearLayout>(R.id.legendLinearLayout)
        legendLinearLayout.children.map { it as TextView }.forEachIndexed { index, textView ->
            textView.text = daysOfWeek[index].displayText()
            if (daysOfWeek[index].name == "SUNDAY") textView.setTextColorRes(R.color.red)
            else textView.setTextColorRes(R.color.black)
        }

        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(100)
        val endMonth = currentMonth.plusMonths(100)
        setupMonthCalendar(startMonth, endMonth, currentMonth, daysOfWeek)
        bindingBottomDate.previousMonthButton.setOnClickListener {
            monthCalendarView.findFirstVisibleMonth()?.let {
                monthCalendarView.smoothScrollToMonth(it.yearMonth.minusMonths(1))
            }
        }

        bindingBottomDate.nextMonthButton.setOnClickListener {
            monthCalendarView.findFirstVisibleMonth()?.let {
                monthCalendarView.smoothScrollToMonth(it.yearMonth.plusMonths(1))
            }
        }


    }


    fun setupMonthCalendar(
        startMonth: YearMonth,
        endMonth: YearMonth,
        currentMonth: YearMonth,
        daysOfWeek: List<DayOfWeek>,
    ) {
        class DayViewContainer(view: View) : ViewContainer(view) {
            lateinit var day: CalendarDay
            val textView = Example1CalendarDayBinding.bind(view).exOneDayText

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate && isDateSelectable(day.date)) {
                        handleDateSelection(day.date)
                    }
                }
            }
        }

        monthCalendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                bindDate(data.date, container.textView, data.position == DayPosition.MonthDate)
            }
        }

        monthCalendarView.monthScrollListener = { updateTitle() }
        monthCalendarView.setup(startMonth, endMonth, daysOfWeek.first())
        monthCalendarView.scrollToMonth(currentMonth)
    }


    fun bindDate(date: LocalDate, textView: TextView, isSelectable: Boolean) {
        textView.text = date.dayOfMonth.toString()

        if (!isSelectable || date.isBefore(today)) {
            // Gray out non-selectable dates and dates before today
            textView.setTextColorRes(R.color.inactive_text_color)
            textView.background = null
            textView.isClickable = false
        } else {
            if (autoSelectedDates.contains(date)) {
                // Highlight auto-selected dates and prevent user from deselecting
                textView.setTextColorRes(R.color.white)
                textView.setBackgroundResource(R.drawable.add_bg)
                textView.isClickable = false
            } else if (selectedDates.contains(date)) {
                // Highlight manually selected dates
                textView.setTextColorRes(R.color.white)
                textView.setBackgroundResource(R.drawable.add_bg)
                textView.isClickable = true // Allow clicks to deselect
            } else if (today == date) {
                // Highlight today's date
                textView.setTextColorRes(R.color.red)
                textView.setBackgroundResource(R.drawable.bg_round_pink_red)
                //textView.setTextColor(Color.parseColor("#00B19A"))
                textView.background = null
                textView.isClickable = true // Allow clicks on today's date if selectable
            }
            /* else if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                 // Gray out Fridays if they should not be selectable
                 textView.setTextColorRes(R.color.red)
                 textView.background = null
                 textView.isClickable = false // Prevent clicks on Fridays
             }*/ else {
                // Normal selectable date style
                textView.setTextColor(Color.parseColor("#042437"))
                textView.background = null
                textView.isClickable = true // Allow clicks on other selectable dates
            }

        }

    }


    fun isDateSelectable(date: LocalDate): Boolean {
        return date >= today
    }

    fun handleDateSelection(date: LocalDate) {
        // Single date selection mode
        selectedDates.clear()
        selectedDates.add(date)
        refreshCalendarView()
    }

    fun refreshCalendarView() {
        //autoSelectedDates.clear()
        monthCalendarView.notifyCalendarChanged()
    }


    fun updateTitle() {
        val isMonthMode = true
        if (isMonthMode) {
            val month = monthCalendarView.findFirstVisibleMonth()?.yearMonth ?: return
            bindingBottomDate.exOneYearText.text = month.year.toString()
            bindingBottomDate.exOneMonthText.text = month.month.displayText(short = false)
        }
    }


    fun DayOfWeek.displayText(): String {
        return this.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }


    fun Month.displayText(short: Boolean = true): String {
        val textStyle = if (short) TextStyle.SHORT else TextStyle.FULL
        return this.getDisplayName(textStyle, Locale.ENGLISH)
    }


    private fun getDirectionURL(): String {
        return "https://maps.googleapis.com/maps/api/directions/json?origin=${DestinationLatLng.currentLat},${DestinationLatLng.currentLng}&destination=${DestinationLatLng.DestinationLat},${DestinationLatLng.DestinationLng}&key=AIzaSyA4L_dBeJDWuqtBT9ZOOUhjigbh6Lxi43s"
    }

    private fun validation(): Boolean {
        if (addressId.isNullOrEmpty()) {
            showToast(getString(R.string.please_select_address))
            return false
        } else if (binding.DeliveryDateTime.text.isNullOrEmpty()) {
            showToast(getString(R.string.please_select_delivery_date_time))
            return false
        } else {
            return true
        }
    }


    private fun showPrintImage(url: String) {
        val dialogBuilder = BottomSheetDialog(requireContext())
        val sheetBinding =
            ShowImageBottomSheetBinding.inflate(LayoutInflater.from(requireContext()))
        Glide.with(requireContext()).load(url).placeholder(R.drawable.logo_language)
            .into(sheetBinding.image)
        dialogBuilder.setContentView(sheetBinding.root)
        dialogBuilder.setCanceledOnTouchOutside(true)
        dialogBuilder.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogBuilder.apply {
            create()
            show()
        }
    }


}

object EditCart {
    var productId: String = ""
    var quantity: Int = 0
    var updateItemId: String = ""
    var selectedColorId: String = ""
    var selectedFlavourId: String = ""
    var selectedShapeId: String = ""
    var writeOnCake: String = ""
    var toppingListString: String = ""
    var come: String = ""
}
