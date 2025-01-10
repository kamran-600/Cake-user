package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.MyorderRcItemBinding


class OrderAdapter(private val favouriteList: List<String>, var click: Click) :
    RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: MyorderRcItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            MyorderRcItemBinding.inflate(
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
            tvOrderNumber.text = favouriteList[position]
            mainCl.setOnClickListener {
                click.clickItem(position)
            }

        }
    }

    interface Click {
        fun clickItem(position: Int)
    }
}