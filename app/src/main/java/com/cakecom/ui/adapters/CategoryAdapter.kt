package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.ItemCategoryBinding
import com.cakecom.response.ResponseGroupByCategory

class CategoryAdapter(private val categoryList: ArrayList<ResponseGroupByCategory.Data?>,var click:Click) :
    RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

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
            // Assuming 'name' is a property of your category item
            tvValentineCollection.text = categoryItem?.categoryName ?: "Unknown Category"
            rvProduct.adapter=ProductAdapter(categoryItem?.products)
            tvSeeAllVC.setOnClickListener {
                click.onClickSeeAll(position,categoryItem?.categoryId?:"")
            }
        }
    }

    interface Click{
        fun onClickSeeAll(position: Int,id:String)
    }

}
