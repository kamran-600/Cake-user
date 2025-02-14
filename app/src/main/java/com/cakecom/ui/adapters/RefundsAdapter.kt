package com.cakecom.ui.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.RefundsItemBinding
import com.cakecom.databinding.ViewTicketItemBinding
import com.cakecom.response.GetComplaintsResponse
import com.cakecom.response.RefundsResponse
import com.cakecom.utils.formatDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RefundsAdapter :
    ListAdapter<RefundsResponse.Data, RefundsAdapter.ViewHolder>(diffUtil) {
    class ViewHolder(val binding: RefundsItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RefundsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)

        with(holder.binding) {

            tvOrderId.text = "#" + item?.orderId?.orderId

//            tvDateAndTime.text = item?.createdAt?.toDateAndTimeFormat()
            tvDateAndTime.text = item?.createdAt?.convertMillisToDateFormat()
            tvAmount.text = "KWD ${item?.amount}"


            when(item?.status?.toIntOrNull()){
                0 -> {
                    status.text = root.context.getString(R.string.pending)
                    status.backgroundTintList = ColorStateList.valueOf(root.context.getColor(R.color.red))
                }
                1 ->{
                    status.text = root.context.getString(R.string.processing)
                    status.backgroundTintList = ColorStateList.valueOf(root.context.getColor(R.color.orange))
                }
                2 ->{
                    status.text = root.context.getString(R.string.completed)
                    status.backgroundTintList = ColorStateList.valueOf(root.context.getColor(R.color.green))
                }
            }

        }
    }

    companion object {
        private val diffUtil = object : DiffUtil.ItemCallback<RefundsResponse.Data>() {
            override fun areItemsTheSame(
                oldItem: RefundsResponse.Data,
                newItem: RefundsResponse.Data
            ): Boolean {
                return oldItem._id == newItem._id
            }

            override fun areContentsTheSame(
                oldItem: RefundsResponse.Data,
                newItem: RefundsResponse.Data
            ): Boolean {
                return oldItem == newItem
            }

        }
    }


    fun Long?.convertMillisToDateFormat(): String {
        if (this == null) return "null"
        // Create a SimpleDateFormat instance with the desired format
        val format = SimpleDateFormat("dd MMM yyyy | h a", Locale.ENGLISH)

        // Create a Date object from the milliseconds
        val date = Date(this)

        // Return the formatted date string
        return format.format(date)
    }



}