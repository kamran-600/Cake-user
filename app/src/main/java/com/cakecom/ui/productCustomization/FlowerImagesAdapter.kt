package com.cakecom.ui.productCustomization

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.databinding.FlowerRecyclerBinding
import com.cakecom.databinding.ItemFlavourBinding

class FlowerImagesAdapter(var arr:ArrayList<String>,var context: Context):RecyclerView.Adapter<FlowerImagesAdapter.ViewHolder>() {
    class ViewHolder(var binding:FlowerRecyclerBinding):RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FlowerImagesAdapter.ViewHolder {
        return ViewHolder(
            FlowerRecyclerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    }

    override fun onBindViewHolder(holder: FlowerImagesAdapter.ViewHolder, position: Int) {
        holder.binding.apply {
            Glide.with(context).load(arr[position]).into(imgs)
        }
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}