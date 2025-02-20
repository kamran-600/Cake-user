package com.cakecom.ui.adapters

import android.content.res.ColorStateList
import android.content.res.Resources
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ViewTicketItemBinding
import com.cakecom.response.GetComplaintsResponse
import com.cakecom.utils.formatDate
import com.cakecom.utils.toDateAndTimeFormat

class ComplaintTickerAdapter :
    PagingDataAdapter<GetComplaintsResponse.Data.Data, ComplaintTickerAdapter.ViewHolder>(diffUtil) {
    class ViewHolder(val binding: ViewTicketItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ViewTicketItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)

        with(holder.binding) {

            tvOrderId.text = "#" + item?.orderId
            tvTicketId.text = "#" + item?.ticketId

//            tvDateAndTime.text = item?.createdAt?.toDateAndTimeFormat()
            tvDateAndTime.text = item?.createdAt?.formatDate()
            tvQuery.text = item?.query

            when(item?.status){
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
        private val diffUtil = object : DiffUtil.ItemCallback<GetComplaintsResponse.Data.Data>() {
            override fun areItemsTheSame(
                oldItem: GetComplaintsResponse.Data.Data,
                newItem: GetComplaintsResponse.Data.Data
            ): Boolean {
                return oldItem.ticketId == newItem.ticketId
            }

            override fun areContentsTheSame(
                oldItem: GetComplaintsResponse.Data.Data,
                newItem: GetComplaintsResponse.Data.Data
            ): Boolean {
                return oldItem == newItem
            }

        }
    }




}