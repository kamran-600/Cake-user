package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.EventRecyclerviewItemBinding


class EventAdapter(private val favouriteList: List<String>, var click: Click) :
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
        return favouriteList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {
            tvEventTypeValue.text= favouriteList[position]
            btnDelete.setOnClickListener {
                click.clickDelete(position)
            }
            btnEdit.setOnClickListener {
                click.clickEdit(position)
            }

        }
    }

    interface Click {
        fun clickDelete(position: Int)
        fun clickEdit(position: Int)
    }
}
