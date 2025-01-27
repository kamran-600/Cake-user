package com.cakecom.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemnameBinding
import com.cakecom.response.getSubCategoryByCategoryResponse

class NameCategoryAdapter(
    private val context: Context,
    private val categoryNameList: ArrayList<getSubCategoryByCategoryResponse.Data?>?,
    private var click: Click
) :
    RecyclerView.Adapter<NameCategoryAdapter.ViewHolder>() {
    private var selectedPosition = 0

    inner class ViewHolder(val binding: ItemnameBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemnameBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return categoryNameList?.size ?: 0
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            itemName.text = categoryNameList?.get(holder.bindingAdapterPosition)?.nameEn
            if (selectedPosition == holder.bindingAdapterPosition) {
                itemName.setBackgroundResource(R.drawable.bg_round_white)
                itemName.setTextColor(Color.parseColor("#D30000"))
            } else {
                itemName.setTextColor(Color.parseColor("#000000"))
                itemName.setBackgroundColor(Color.parseColor("#FDF2F2"))
            }

            holder.itemView.setOnClickListener {
                click.onClickCat(position, categoryNameList?.get(position)?.id ?: "")
                selectedPosition = position
                notifyDataSetChanged()
            }
        }
    }

    interface Click {
        fun onClickCat(position: Int, id: String)
    }
}
