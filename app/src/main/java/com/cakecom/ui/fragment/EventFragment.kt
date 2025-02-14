package com.cakecom.ui.fragment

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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.EventFragmentBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.response.Event
import com.cakecom.ui.AddEventActivitity
import com.cakecom.ui.adapters.EventAdapter
import com.cakecom.ui.dialogues.CustomDialogWithButtons
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.showToast
import com.cakecom.viewModels.M5ViewModal
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.TimeZone

class EventFragment : Fragment() {
    lateinit var binding: EventFragmentBinding
    private lateinit var viewModel: M5ViewModal
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView
    private val selectedDates = mutableListOf<LocalDate>()
    private val eventList: ArrayList<Event> = ArrayList()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    var adapter: EventAdapter? = null
    var dialog: CustomDialogWithButtons? = null


    private var today = LocalDate.now()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = EventFragmentBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initControl()
        observer()

    }

    private fun observer() {
        viewModel.eventResponse.observe(viewLifecycleOwner) {
            val events = it.data ?: emptyList()
            if (events.isNotEmpty()) {
                binding.tvdate.text = getString(R.string.here_s_your_event_s)
                eventList.clear()
                events.sortedBy { getTimestampFromIsoDate(it.createdAt) }
                eventList.addAll(events)
                initAdapter()
            } else {
                binding.tvdate.text = getString(R.string.no_events_found)
                eventList.clear()
                initAdapter()
            }
        }

        viewModel.deleteEventResponse.observe(viewLifecycleOwner) {
            if (it.message == "Event deleted successfully") {
                getAllEvent()
                showToast(getString(R.string.event_deleted_successfully))
            } else {
                showToast(it.message)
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


    private fun initControl() {
        binding.apply {
            ivaddEvent.setOnClickListener {

                refreshScreenLauncher.launch(
                    Intent(
                        requireContext(),
                        AddEventActivitity::class.java
                    )
                )

//                moveToActivity(
//                    AddEventActivitity::class.java,
//                    false,
//                    ""
//                )
            }
        }
    }

    private fun initAdapter() {
        adapter = EventAdapter(eventList, object : EventAdapter.Click {
            override fun clickDelete(
                position: Int,
                eventId: String,
                eventDate: String,
                eventType: String
            ) {
                openDeleteEventPopup(eventId = eventId)
            }

            override fun clickEdit(position: Int, eventId: String) {

//                moveToActivity(AddEventActivitity::class.java, true, eventId)

                refreshScreenLauncher.launch(
                    Intent(
                        requireContext(),
                        AddEventActivitity::class.java
                    ).apply {
                        putExtra("isFromEdit", true)
                        putExtra("eventID", eventId)
                    }
                )
            }

        })
        binding.rcEvent.adapter = adapter
    }


    private fun initViews() {
        viewModel = ViewModelProvider(this)[M5ViewModal::class.java]
        monthCalendarView = binding.exOneCalendar
        customCalender()
        getAllEvent()
    }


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


    fun setupMonthCalendar(
        startMonth: YearMonth,
        endMonth: YearMonth,
        currentMonth: YearMonth,
        daysOfWeek: List<DayOfWeek>,
    ) {
        class DayViewContainer(view: View) : ViewContainer(view) {
            lateinit var day: CalendarDay
            val textView = Example1CalendarDayBinding.bind(view).exOneDayText

            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate && isDateSelectable(day.date)) {
                        handleDateSelection(day.date)
                        val dateString = day.date.format(formatter)

                        viewModel.getEvent(
                            SharedPreference.get(requireContext()).accessToken,
                            dateString
                        )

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


    fun updateTitle() {
        val isMonthMode = true
        if (isMonthMode) {
            val month = monthCalendarView.findFirstVisibleMonth()?.yearMonth ?: return
            binding.exOneYearText.text = month.year.toString()
            binding.exOneMonthText.text = month.month.displayText(short = false)
        }
    }


    fun Month.displayText(short: Boolean = true): String {
        val textStyle = if (short) TextStyle.SHORT else TextStyle.FULL
        return this.getDisplayName(textStyle, Locale.ENGLISH)
    }


    fun DayOfWeek.displayText(): String {
        return this.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }

    private fun moveToActivity(
        destination: Class<out Activity>,
        isFromEdit: Boolean,
        eventKey: String
    ) {
        val intent = Intent(requireContext(), destination).apply {
            putExtra("isFromEdit", isFromEdit)
            putExtra("eventID", eventKey)
        }
        startActivity(intent)
    }


    private fun openDeleteEventPopup(
        eventId: String,
    ) {
        dialog = CustomDialogWithButtons(
            object : CustomDialogWithButtons.OnPermissionCheck {
                override fun notAllowPermission(isPermissonAllow: String) {
                }

                override fun tAllowPermission(isPermissonAllow: String) {
                    viewModel.deleteEvent(
                        accessToken = SharedPreference.get(requireContext()).accessToken,
                        eventId = eventId,
                    )
                }
            }
        )
        dialog?.show(childFragmentManager, "CustomDialogFragment")

    }


    private fun getAllEvent() {
        if (NetworkUtil.isConnectionAvailable(requireContext())) {
            viewModel.getEvent(SharedPreference.get(requireContext()).accessToken)
        } else {
            checkInternet()
        }
    }

    override fun onResume() {
        super.onResume()
//        getAllEvent()
    }

    fun getTimestampFromIsoDate(dateString: String): Long {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Ensure UTC timezone
            val date = inputFormat.parse(dateString) // Parse the string into a Date object
            date?.time ?: 0L // Return the timestamp, or 0 if parsing fails
        } catch (e: Exception) {
            e.printStackTrace()
            0L // Return 0 if an exception occurs
        }
    }

    private val refreshScreenLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                if (it.data?.hasExtra("refreshPage") == true) {
                    getAllEvent()
                }
            }
        }

}