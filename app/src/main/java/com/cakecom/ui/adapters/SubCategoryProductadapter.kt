package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ProductSubcategoryBinding
import com.cakecom.response.ProductBySubCategory
class SubCategoryProductAdapter(
    private val productList: ArrayList<ProductBySubCategory.Data.Product>,
    private var click: Click
) : RecyclerView.Adapter<SubCategoryProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ProductSubcategoryBinding) : RecyclerView.ViewHolder(binding.root)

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
        return productList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = productList[position]
        holder.binding.apply {
            // Display the correct icon based on wishListed status
            ivFav.setImageResource(if (product.wishlisted == true) R.drawable.liked else R.drawable.unlike)
            if (!product.images.isNullOrEmpty()) {
                Glide.with(img).load(product.images?.get(0)).into(img)
            }
            tvName.text = product.titleEn
            tvTitle.text = product.type
            price.text = "${product.discount} KWD"
            tvPriceWithoutDiscount.text = "${product.price} KWD"
            tvPriceWithoutDiscount.paintFlags = tvPriceWithoutDiscount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG

            ivFav.setOnClickListener {
                click.addToWishList(position, product.id ?: "")
            }

            root.setOnClickListener {
                click.onClickProduct(position, product.id ?: "")
            }
        }
    }

    // Function to update the liked status of all products based on the response
    fun updateAllProductsWishlistedStatus(wishlistedIds: List<String?>?) {
        productList.forEach { product ->
            product.wishlisted = wishlistedIds?.contains(product.id)
        }
        notifyDataSetChanged() // Refresh the entire list
    }

    interface Click {
        fun addToWishList(position: Int, productId: String)
        fun onClickProduct(position: Int, productId: String)
    }
}
