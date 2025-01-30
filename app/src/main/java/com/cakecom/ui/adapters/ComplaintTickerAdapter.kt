package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.SingleLoyaltyPointsItemBinding
import com.cakecom.databinding.ViewTicketItemBinding

class ComplaintTickerAdapter  : RecyclerView.Adapter<ComplaintTickerAdapter.ViewHolder>() {
    class ViewHolder(val binding : ViewTicketItemBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewTicketItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }


}