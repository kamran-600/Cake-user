package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemColorBinding
import com.cakecom.response.ColourResponse

class ColorAdapter(
    val context: Context,
    private val colorList: ArrayList<ColourResponse.Data?>?,
    private val onItemClick: (position: Int) -> Unit
) : RecyclerView.Adapter<ColorAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemColorBinding) :
        RecyclerView.ViewHolder(binding.root)

     var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemColorBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return colorList?.size ?: 0
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            cvColorCard.setCardBackgroundColor(Color.parseColor(colorList?.get(position)?.colourCode))

            if (selectedPosition == holder.absoluteAdapterPosition) {
                ivColorSelected.isVisible = true
            } else {
                ivColorSelected.isVisible = false
            }

            root.setOnClickListener {
                onItemClick(position)
                selectedPosition = holder.absoluteAdapterPosition
                notifyDataSetChanged()
            }
        }
    }
}
