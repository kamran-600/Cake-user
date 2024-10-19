package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.CakeFlowerItemBinding

class AnniversaryCollectionAdapter(val imageTwo: Int) :
    RecyclerView.Adapter<AnniversaryCollectionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CakeFlowerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            CakeFlowerItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = 20

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.img.setImageResource(imageTwo)
    }

}