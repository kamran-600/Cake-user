package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.databinding.ProductSubcategoryBinding
import com.cakecom.response.ProductBySubCategory


class SubCategoryProductadapter(private val productList: ArrayList<ProductBySubCategory.Data.Product?>?) :
    RecyclerView.Adapter<SubCategoryProductadapter.ViewHolder>() {

    inner class ViewHolder(val binding: ProductSubcategoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ProductSubcategoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return productList?.size?:0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {
            Glide.with(img).load(productList?.get(position)?.images?.get(0)).into(img)
            tvName.text=productList?.get(position)?.titleEn
            tvTitle.text=productList?.get(position)?.descriptionEn
            price.text=productList?.get(position)?.price.toString()+" KWD"

        }
    }

}
