package com.cakecom.ui.fragment

import CustomDialogFragment
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.view.children
import androidx.fragment.app.Fragment
import com.cakecom.R
import com.cakecom.databinding.EventFragmentBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.ui.AddEventActivitity
import com.cakecom.ui.adapters.EventAdapter
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.showToast
import com.cakecom.viewModels.CartViewModel
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class EventFragment : Fragment() {
    lateinit var binding: EventFragmentBinding
    private lateinit var viewModel: CartViewModel
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView
    private val selectedDates = mutableListOf<LocalDate>()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    var adapter: EventAdapter? = null
    var dialog: CustomDialogFragment? = null


    @RequiresApi(Build.VERSION_CODES.O)
    private var today = LocalDate.now()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        binding = EventFragmentBinding.inflate(layoutInflater, container, false)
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

    private fun observer() {
    }

    private fun initControl() {
        binding.apply {
            ivaddEvent.setOnClickListener { moveToActivity(AddEventActivitity::class.java) }
        }
    }

    private fun initAdapter() {
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initViews() {
        val stringList = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5")
        adapter = EventAdapter(stringList, object : EventAdapter.Click {
            override fun clickDelete(position: Int) {
                openDeleteEventPopup()
            }

            override fun clickEdit(position: Int) {
                moveToActivity(AddEventActivitity::class.java)
            }

        })
        binding.rcEvent.adapter = adapter
        monthCalendarView = binding.exOneCalendar
        customCalender()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun customCalender() {/*   if (sharedPreference.language.contentEquals("ar")) {
               binding.ivBack.rotation = 180F
               bindingBottomRescheduleVisit.previousMonthButton.rotation = 180F
               bindingBottomRescheduleVisit.nextMonthButton.rotation = 180F
           }*/
        val daysOfWeek = daysOfWeek()

        val legendLinearLayout =
            binding.legendLayout.root.findViewById<LinearLayout>(R.id.legendLinearLayout)
        legendLinearLayout.children.map { it as TextView }.forEachIndexed { index, textView ->
            textView.text = daysOfWeek[index].displayText()
            if (daysOfWeek[index].name == "SUNDAY") textView.setTextColorRes(R.color.red)
            else textView.setTextColorRes(R.color.black)
        }

        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(100)
        val endMonth = currentMonth.plusMonths(100)
        setupMonthCalendar(startMonth, endMonth, currentMonth, daysOfWeek)
        binding.previousMonthButton.setOnClickListener {
            monthCalendarView.findFirstVisibleMonth()?.let {
                monthCalendarView.smoothScrollToMonth(it.yearMonth.minusMonths(1))
            }
        }

        binding.nextMonthButton.setOnClickListener {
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

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateTitle() {
        val isMonthMode = true
        if (isMonthMode) {
            val month = monthCalendarView.findFirstVisibleMonth()?.yearMonth ?: return
            binding.exOneYearText.text = month.year.toString()
            binding.exOneMonthText.text = month.month.displayText(short = false)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun Month.displayText(short: Boolean = true): String {
        val textStyle = if (short) TextStyle.SHORT else TextStyle.FULL
        return this.getDisplayName(textStyle, Locale.ENGLISH)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun DayOfWeek.displayText(): String {
        return this.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }

    private fun moveToActivity(destination: Class<out Activity>) {
        val intent = Intent(requireContext(), destination)
        startActivity(intent)
    }

    private fun openDeleteEventPopup() {
        dialog = CustomDialogFragment(
            R.drawable.delete_account,
            "Do you want to delete the event?",
            "This action cannot be undone. Do you want to delete the event?",
            object : CustomDialogFragment.OnPermissionCheck {
                override fun notAllowPermission(isPermissonAllow: String) {
                    showToast("Permission not allowed")
                }

                override fun tAllowPermission(isPermissonAllow: String) {
                    showToast("Permission allowed")
                }
            }
        )
        dialog?.show(childFragmentManager, "CustomDialogFragment")

    }


}