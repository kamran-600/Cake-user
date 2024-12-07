package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.ItemAddToCartBinding
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.utils.showCustomDialog

class AddToCartAdapter(
    private val context: Context,
    var list: List<GetAllCartAItemResponse.Data?>?,
    var onClickListener: OnClickListener
) :
    RecyclerView.Adapter<AddToCartAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemAddToCartBinding) : RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddToCartAdapter.ViewHolder {
        return ViewHolder(
            ItemAddToCartBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: AddToCartAdapter.ViewHolder, position: Int) {
        holder.binding.apply {
            var item = 1
            ivRemove.setOnClickListener {
                if (item > 1) {
                    tvItemNo.text = (--item).toString()
                    onClickListener.onClick(position, "remove", item)
                }
            }
            ivAdd.setOnClickListener {
                if (10 > item) {
                    tvItemNo.text = (++item).toString()
                    onClickListener.onClick(position, "add", item)
                } else showCustomDialog(context, "Max limit reached")
            }
        }


    }

    override fun getItemCount(): Int {
        return list?.size ?: 0
    }
}

interface OnClickListener {
    fun onClick(position: Int, where: String, item: Int = 0)
}