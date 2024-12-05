package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.ItemAddAddressBinding

class AddAddressAdapter(
    val context: Context,
) :
    RecyclerView.Adapter<AddAddressAdapter.ViewHolder>() {
    private var selectedItem = RecyclerView.NO_POSITION

    inner class ViewHolder(val binding: ItemAddAddressBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemAddAddressBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {


        }
    }
}