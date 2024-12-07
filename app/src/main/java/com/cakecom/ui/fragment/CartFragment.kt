package com.cakecom.ui.fragment

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.BottomCalenderBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.databinding.FragmentCartBinding
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.ui.AllCategoryActivity
import com.cakecom.ui.SharedMapFragment
import com.cakecom.ui.adapters.AddOnsAdapter
import com.cakecom.ui.adapters.AddToCartAdapter
import com.cakecom.ui.adapters.OnClick
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.TimeSlotAdapter
import com.cakecom.ui.cardMessage.CardMessageActivity
import com.cakecom.ui.changeRecipientLocation.ChangeRecipientLocationActivity
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.ui.promocode.PromocodeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.toFormattedDate
import com.cakecom.viewModels.CartViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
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
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale


class CartFragment : Fragment() {
    lateinit var binding: FragmentCartBinding
    lateinit var bindingBottomDate: BottomCalenderBinding
    var dialog: BottomSheetDialog? = null
    private lateinit var viewModel: CartViewModel

    @RequiresApi(Build.VERSION_CODES.O)
    private var today = LocalDate.now()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    private val selectedDates = mutableListOf<LocalDate>()
    private var categoryAdapter: AddOnsAdapter? = null
    private var categoryGroupList = ArrayList<ResponseGroupByCategory.Data?>()
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView

    var promocode = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        binding = FragmentCartBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initAdapter()
        initControl()
        observer()

    }

    fun initAdapter() {


        categoryAdapter = AddOnsAdapter(requireContext(), categoryGroupList, object : OnClick {
            override fun seeAll(position: Int) {
                startActivity(Intent(
                    requireContext(), AllCategoryActivity::class.java
                ).apply {
                    putExtra("idForSubCategory", categoryGroupList[position]?.categoryId)
                    putExtra("categoryName", categoryGroupList[position]?.categoryNameEn)
                })
            }

            override fun selectProduct(productId: String) {
                startActivity(Intent(
                    requireContext(), ProductCustomizationActivity::class.java
                ).apply {
                    putExtra("productId", productId)
                })
            }
        })
        binding.rvAddOns.adapter = categoryAdapter
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun initViews() {
        viewModel = ViewModelProvider(this)[CartViewModel::class.java]
        hitCategoryApi("ballons", "")
        binding.clDateTime.isVisible = false
        binding.clUserAddress.isVisible = false

        childFragmentManager
            .beginTransaction()
            .replace(com.cakecom.R.id.mapFragment, SharedMapFragment(requireContext()))
            .commit()

    }

    override fun onResume() {
        super.onResume()
        viewModel.getAllCartItems(SharedPreference.get(requireContext()).accessToken)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun initControl() {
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
                binding.tvApply.text = "Apply"
                binding.tvPromocode.text = ""
            }
        }
        binding.btnChange.setOnClickListener {
            var intent = Intent(requireContext(), CardMessageActivity::class.java)
            startActivityForResult(intent, 112)
        }
        binding.btnAddRecipientDetails.setOnClickListener {
            var intent = Intent(requireContext(), ChangeRecipientLocationActivity::class.java)
            startActivityForResult(intent, 110)
        }
        binding.btnUserChange.setOnClickListener {
            var intent = Intent(requireContext(), ChangeRecipientLocationActivity::class.java)
            startActivityForResult(intent, 110)
        }
        binding.btnBalloons.setOnClickListener {
            hitCategoryApi("ballons", "")
            updateButtonStyles(binding.btnBalloons)

        }
        binding.btnCandles.setOnClickListener {
            hitCategoryApi("candles", "")
            updateButtonStyles(binding.btnCandles)

        }
        binding.btnCelebration.setOnClickListener {
            hitCategoryApi("celebration", "")
            updateButtonStyles(binding.btnCelebration)
        }

    }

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

    fun observer() {
        viewModel.GetAllCartAItemResponse.observe(viewLifecycleOwner){
            binding.rvAddItem.adapter = AddToCartAdapter(requireContext(),it.data ,object : OnClickListener {
                override fun onClick(position: Int, where: String, item: Int) {
                    /*
                    when (where) {
                         "add" -> {
                             showToast("add")
                         }

                         "remove" -> {
                             showToast("remove")
                         }
                     }
                     */
                }

            })
        }
        viewModel.responseGroupByCategory.observe(viewLifecycleOwner) {
            if (it.data.isNullOrEmpty()) {
                binding.rvAddOns.isVisible = false
            } else {
                binding.rvAddOns.isVisible = true
                categoryGroupList.clear()
                categoryGroupList.addAll(it.data)
                categoryAdapter?.notifyItemRangeChanged(0, categoryGroupList.size)
            }
        }
        viewModel.progress.observe(viewLifecycleOwner) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }
        viewModel.error.observe(viewLifecycleOwner) {
            ErrorUtil.showError(requireContext(), it)
        }



    }

    private fun hitCategoryApi(type: String, search: String) {
        if (NetworkUtil.isConnectionAvailable(requireContext())) {
            viewModel.groupByCategory(
                addons = type,
                accesstoken = SharedPreference.get(requireContext()).accessToken,
            )
        } else {
            checkInternet()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111) {
            promocode = data?.getStringExtra("promocode").toString()
            binding.Discount.text = data?.getStringExtra("promocode")
            binding.tvPromocode.text = data?.getStringExtra("promocodeName")
            binding.tvApply.text = "Clear"
            //binding.clDateTime.isVisible = true
            //binding.btnAddDateTime.isVisible = false
        }
        if (requestCode == 110) {
            binding.tvUserDetails.text =
                data?.getStringExtra("address") + "\n" + data?.getStringExtra("phone")
            binding.tvUserName.text = data?.getStringExtra("name")
            binding.clUserAddress.isVisible = true
            binding.btnAddRecipientDetails.isVisible = false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun CalenderDateBottom() {
        if (dialog != null) {
            dialog?.dismiss()
        }
        var timeSlot = ""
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
            binding.clDateTime.isVisible = true
            binding.btnAddDateTime.isVisible = false
            binding.DeliveryDateTime.text =
                selectedDates[0].toString().toFormattedDate() + " | " + timeSlot
            dialog?.dismiss()


        }

        bindingBottomDate.rvTimeSlot.adapter =
            TimeSlotAdapter(requireContext(), object : OnClickListener {
                override fun onClick(position: Int, where: String, item: Int) {
                    timeSlot = where
                }

            })

    }

    @RequiresApi(Build.VERSION_CODES.O)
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

    @RequiresApi(Build.VERSION_CODES.O)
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

    @RequiresApi(Build.VERSION_CODES.O)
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
            } else if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                // Gray out Fridays if they should not be selectable
                textView.setTextColorRes(R.color.red)
                textView.background = null
                textView.isClickable = false // Prevent clicks on Fridays
            } else {
                // Normal selectable date style
                textView.setTextColor(Color.parseColor("#042437"))
                textView.background = null
                textView.isClickable = true // Allow clicks on other selectable dates
            }

        }

    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun isDateSelectable(date: LocalDate): Boolean {
        return date >= today && date.dayOfWeek != DayOfWeek.SUNDAY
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

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateTitle() {
        val isMonthMode = true
        if (isMonthMode) {
            val month = monthCalendarView.findFirstVisibleMonth()?.yearMonth ?: return
            bindingBottomDate.exOneYearText.text = month.year.toString()
            bindingBottomDate.exOneMonthText.text = month.month.displayText(short = false)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun DayOfWeek.displayText(): String {
        return this.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun Month.displayText(short: Boolean = true): String {
        val textStyle = if (short) TextStyle.SHORT else TextStyle.FULL
        return this.getDisplayName(textStyle, Locale.ENGLISH)
    }


}