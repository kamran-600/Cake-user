package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.SingleLoyaltyPointsItemBinding
import io.reactivex.Single

class LoyaltyPointAdapter : RecyclerView.Adapter<LoyaltyPointAdapter.ViewHolder>() {
    class ViewHolder(val binding : SingleLoyaltyPointsItemBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = SingleLoyaltyPointsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }


}