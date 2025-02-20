package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemFlavourBinding
import com.cakecom.databinding.ItemShapeBinding
import com.cakecom.response.FlavoursResponse

class FlavourAdapter(
    val context: Context,
    private val flavourList: ArrayList<FlavoursResponse.Data?>?,
    private val onItemClick: (position: Int) -> Unit
) : RecyclerView.Adapter<FlavourAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemFlavourBinding) :
        RecyclerView.ViewHolder(binding.root)

     var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemFlavourBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return flavourList?.size ?: 0
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            if (!flavourList?.get(position)?.image.isNullOrEmpty()) {
                Glide.with(context).load(flavourList?.get(position)?.image ?: "")
                    .placeholder(R.drawable.home_placeholder).centerCrop().into(img)
            } else {
                Glide.with(context).load(R.drawable.home_placeholder).centerCrop().into(img)
            }

            if (selectedPosition == holder.bindingAdapterPosition) {
                clMain.setBackgroundResource(R.drawable.bg_outline_red)
            } else {
                clMain.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
            }

            tvName.text = flavourList?.get(position)?.nameEn
            price.text = "+${flavourList?.get(position)?.price.toString()} KWD"

            root.setOnClickListener {
                onItemClick(position)
                selectedPosition = holder.bindingAdapterPosition
                notifyDataSetChanged()
            }
        }
    }
}
