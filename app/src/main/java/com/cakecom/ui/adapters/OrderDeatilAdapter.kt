package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.RecyclerOrderDetailItemBinding

class OrderDeatilAdapter(private val favouriteList: List<String>, var click: Click) :
    RecyclerView.Adapter<OrderDeatilAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: RecyclerOrderDetailItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RecyclerOrderDetailItemBinding.inflate(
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
            tvItem1Name.text = favouriteList[position]
            dividerLine.isVisible = position != favouriteList.size-1
        }
    }

    interface Click {
        fun clickItem(position: Int)
    }
}
