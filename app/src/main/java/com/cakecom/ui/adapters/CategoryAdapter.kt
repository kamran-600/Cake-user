package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemCategoryBinding
import com.cakecom.response.ResponseGroupByCategory

class CategoryAdapter(
    private val context: Context,
    private val categoryList: List<ResponseGroupByCategory.Data?>,
    private var onClick: OnClick
) :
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
            tvValentineCollection.text = categoryItem?.categoryName ?: context.getString(R.string.unknown_category)
            rvProduct.adapter =
                ProductAdapter(context, categoryItem?.products?: arrayListOf(), object :click {
                    override fun onClick(position: Int) {
                        onClick.selectProduct(categoryItem?.products?.get(position)?._id ?: "")
                    }


                })
            tvSeeAllVC.setOnClickListener {
                onClick.seeAll(position)
            }
        }
    }


}
interface OnClick {
    fun seeAll(position: Int)
    fun selectProduct(productId: String)
}
