package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.CakeFlowerItemBinding
import com.cakecom.databinding.ItemCategoryBinding
import com.cakecom.response.ResponseGroupByCategory

class AddOnsAdapter(
    private val context: Context,
    private val categoryList: ArrayList<ResponseGroupByCategory.Data?>,
    private var onClick: OnClick
) :
    RecyclerView.Adapter<AddOnsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val categoryItem = categoryList[position]
        holder.binding.apply {
            tvValentineCollection.isVisible=false
            tvSeeAllVC.isVisible=false
          //  rvProduct.adapter =
               /* ProductAdapter(context, categoryItem?.products, onItemClick = { position ->
                    onClick.selectProduct(categoryItem?.products?.get(position)?.id ?: "")
                })*/
        }
    }
}