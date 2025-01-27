package com.cakecom.ui.adapters

import Const
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.EventRecyclerviewItemBinding
import com.cakecom.response.Event


class EventAdapter(private val eventList: List<Event>, var click: Click) :
    RecyclerView.Adapter<EventAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: EventRecyclerviewItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            EventRecyclerviewItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return eventList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            val event=eventList[position]
            tvEventTypeValue.text= event.eventType
            tvTitleValue.text= event.title
            tvDateValue.text= Const.formatEventDate(event.eventDate)
            tvMessageValue.text= event.message
            btnDelete.setOnClickListener {
                click.clickDelete(position,event._id,Const.formatEventDateTODDMMYY(event.eventDate),event.eventType)
            }
            btnEdit.setOnClickListener {
                click.clickEdit(position,event._id)
            }

        }
    }

    interface Click {
        fun clickDelete(position: Int,eventId:String,eventDate:String,eventType:String)
        fun clickEdit(position: Int, _id: String)
    }
}
