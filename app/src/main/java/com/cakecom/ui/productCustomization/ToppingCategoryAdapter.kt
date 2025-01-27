package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemToppingCategoryBinding
import com.cakecom.response.ToppingsCategoryResponse

class ToppingCategoryAdapter(
    val context: Context,
    private val toppingCategoryList: ArrayList<ToppingsCategoryResponse.Data?>?,
    private val onItemClick: (position: Int) -> Unit
) : RecyclerView.Adapter<ToppingCategoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemToppingCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemToppingCategoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return toppingCategoryList?.size ?: 0
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            itemName.text = toppingCategoryList?.get(holder.bindingAdapterPosition)?.nameEn

            if (selectedPosition == holder.bindingAdapterPosition) {
                itemName.setBackgroundResource(R.drawable.bg_outline_red)
                itemName.setTextColor(Color.parseColor("#D30000"))
            } else {
                itemName.setTextColor(Color.parseColor("#000000"))
                itemName.setBackgroundResource(R.drawable.bg_round_white)
            }

            root.setOnClickListener {
                onItemClick(holder.bindingAdapterPosition)
                selectedPosition = holder.bindingAdapterPosition
                notifyDataSetChanged()
            }
        }
    }
}
