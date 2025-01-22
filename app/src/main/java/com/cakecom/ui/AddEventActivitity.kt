package com.cakecom.ui

import Const
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListPopupWindow
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.PopupWindow
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.menu.MenuPopupHelper
import androidx.core.view.children
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.AddEventActivityBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.request.EventRequest
import com.cakecom.response.EventResponseByID
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class AddEventActivitity : AppCompatActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: AddEventActivityBinding
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView
    private val selectedDates = mutableListOf<LocalDate>()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    private var isFromEdit: Boolean = false // Global variable
    private var eventKey: String = "" // Global variable
    private var eventDate: String = "" // Global variable

    @RequiresApi(Build.VERSION_CODES.O)
    private var today = LocalDate.now()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AddEventActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        isFromEdit = intent.getBooleanExtra("isFromEdit", false)
        eventKey = intent.getStringExtra("eventID").toString()
        initViews()
        initControll()
        observer()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun observer() {
        viewModel.createEventResponse.observe(this) {
            it.data?.let {
                showToast("Event created successfully")
                onBackPressedDispatcher.onBackPressed()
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


        viewModel.updateEventResponse.observe(this) {
            it.data?.let {
                showToast("Event updated successfully")
                onBackPressedDispatcher.onBackPressed()
            }
        }

        viewModel.eventResponseByID.observe(this) { response ->
            response?.let {
                eventDate=Const.formatEventDateTODDMMYY(it.data.eventDate)
                setTheEventDetail(it)
            } ?: showToast(response.message)
        }

    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setTheEventDetail(event: EventResponseByID) {
        monthCalendarView = binding.exOneCalendar
        customCalender()
        if (isFromEdit) {
            if (eventDate.isNotEmpty()) {
                val parsedDate = LocalDate.parse(eventDate) // Parse the date string to LocalDate
                selectedDates.clear()
                selectedDates.add(parsedDate)
                val eventYearMonth = YearMonth.of(parsedDate.year, parsedDate.month)
                monthCalendarView.scrollToMonth(eventYearMonth)
            }
        }
        binding.apply {
            etEventType.setText(event.data.eventType)
            etEventName.setText(event.data.title)
            otherReasonEditText.setText(event.data.message)
        }
    }

    @SuppressLint("RestrictedApi", "MissingInflatedId")
    private fun initControll() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }

        binding.etEventType.setOnClickListener {
            // Create a custom layout for the popup
            val popupLayout = LayoutInflater.from(this).inflate(R.layout.custom_popup_layout, null)

            // Create a PopupWindow with the custom layout
            val popupWindow = PopupWindow(popupLayout, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            // Set background color of PopupWindow (white)
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.WHITE))

            // Show the PopupWindow
            popupWindow.showAsDropDown(binding.etEventType)

            // Get the ListView or RecyclerView inside the custom layout
            val listView: ListView = popupLayout.findViewById(R.id.customPopupList)

            // Prepare the list of items
            val items = listOf(
                "Anniversary",
                "Birthday",
                "Party",
                "Special Celebration",
                "Social & Casual Gatherings",
                "Seasonal Events",
                "Festivals & Religious Events"
            )

            // Set an adapter for the list
            val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
            listView.adapter = adapter

            // Set item click listener to change the EditText text when an item is selected
            listView.setOnItemClickListener { _, _, position, _ ->
                binding.etEventType.setText(items[position])
                popupWindow.dismiss()  // Dismiss the popup after selection
            }
        }

        binding.confirmButton.setOnClickListener {
            if (!isFromEdit) {
                val eventType = binding.etEventType.text.toString().trim()
                val eventName = binding.etEventName.text.toString().trim()
                val message =
                    binding.otherReasonEditText.text.toString().trim().takeIf { it.isNotEmpty() }
                        ?: " "
                if (selectedDates.isNullOrEmpty()) {
                    showToast("Please select at least one date")
                    return@setOnClickListener
                }

                // Check if the event type is empty
                if (eventType.isEmpty()) {
                    showToast("Please select an event type")
                    return@setOnClickListener
                }

                // Check if the event name is empty or too short
                if (eventName.isEmpty()) {
                    showToast("Please enter the event name")
                    return@setOnClickListener
                }
                if (eventName.length < 3) {
                    showToast("Event name must be at least 3 characters long")
                    return@setOnClickListener
                }

                // Check if dates are selected
                val createEventBody = EventRequest(
                    eventDate = selectedDates[0].toString(),
                    eventType = eventType,
                    title = eventName,
                    message = message,
                    recurring = null,
                    recurrencePattern = null
                )
                viewModel.createEvent(SharedPreference.get(this).accessToken, createEventBody)
            } else {
                val eventType = binding.etEventType.text.toString().trim()
                val eventName = binding.etEventName.text.toString().trim()
                val message =
                    binding.otherReasonEditText.text.toString().trim().takeIf { it.isNotEmpty() }
                        ?: "-"
                if (selectedDates.isNullOrEmpty()) {
                    showToast("Please select at least one date")
                    return@setOnClickListener
                }

                // Check if the event type is empty
                if (eventType.isEmpty()) {
                    showToast("Please select an event type")
                    return@setOnClickListener
                }

                // Check if the event name is empty or too short
                if (eventName.isEmpty()) {
                    showToast("Please enter the event name")
                    return@setOnClickListener
                }
                if (eventName.length < 3) {
                    showToast("Event name must be at least 3 characters long")
                    return@setOnClickListener
                }

                // Check if dates are selected
                val updateRequest = EventRequest(
                    eventDate = selectedDates[0].toString(),
                    eventType = eventType,
                    title = eventName,
                    message = message,
                    recurring = null,
                    recurrencePattern = null
                )
                viewModel.updateEvent(
                    SharedPreference.get(this).accessToken,
                    eventKey,
                    updateRequest
                )
            }
        }

    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun initViews() {
        binding.tvScreenName.text = if (isFromEdit) "Edit Event" else "Add Event"
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        monthCalendarView = binding.exOneCalendar
        customCalender()
        if (isFromEdit) {
            if (eventDate.isNotEmpty()) {
                val parsedDate = LocalDate.parse(eventDate) // Parse the date string to LocalDate
                selectedDates.clear()
                selectedDates.add(parsedDate)
                val eventYearMonth = YearMonth.of(parsedDate.year, parsedDate.month)
                monthCalendarView.scrollToMonth(eventYearMonth)
            }
        }
        getEventByID()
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
        val intent = Intent(this, destination)
        startActivity(intent)
    }

    private fun getEventByID() {
        viewModel.getEventByID(
            accessToken = SharedPreference.get(this).accessToken,
            eventId = eventKey,
        )
    }
}
