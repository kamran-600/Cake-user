package com.cakecom.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.RecyclerOrderDetailItemBinding
import com.cakecom.response.OrderDetailCartItem
import com.cakecom.response.OrderDetailResponse
import com.cakecom.response.ProductRating

class OrderDeatilAdapter(private var orderList: List<OrderDetailCartItem>, val onRateClick : (productId : String) -> Unit,
                         var status:Boolean, var productRatings : List<ProductRating?>?) :
    RecyclerView.Adapter<OrderDeatilAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: RecyclerOrderDetailItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RecyclerOrderDetailItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return orderList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cartItem = orderList[position] // Get the current item based on position
        holder.binding.apply {
            // Check if the product is not null and its fields are valid
            val product = cartItem.product
            if (product != null) {
                // Set product name and price only if product is not null
                tvItem1Name.text =
                    product.titleAr ?: "No Name" // Default value if the titleAr is null
                tvItem1Price.text =
                    "KWD ${product.price?.toInt() ?: 0}" // Default to 0 if price is null
                tvItem1Variant.isVisible = product.type=="cake"
                tvItem1Variant.text =
                    "${cartItem.flavour?.nameEn ?: "Unknown"}. Qty-${cartItem.quantity ?: 0}"
                ivRate.isVisible =status

                rateBar.apply {
                    val visibility = productRatings.isNullOrEmpty().not() && productRatings?.any{ it?.productId == cartItem.product._id } == true
                    rateBar.isVisible = visibility
                    if (visibility) {
                        ivRate.isVisible = false
                        rating = productRatings?.find { it?.productId == cartItem.product._id }?.rating?.toFloat() ?: 0f
                    }
                }
                ivRate.setOnClickListener {
                    onRateClick(cartItem.product._id)
                }
            }
            // Get the images list for the product
            val productImages = product.images

            if (productImages.isNotEmpty()) {
                try {
                    // Load image dynamically using the position (cyclic or sequential display logic)
                    val imageIndex = position % productImages.size // Ensure no out-of-bounds error
                    Glide.with(holder.itemView.context)
                        .load(productImages[imageIndex]) // Load the image based on the position
                        .placeholder(R.drawable.home_placeholder) // Placeholder image
                        .into(ivItem1)
                } catch (e: Exception) {
                    // Log the error (optional) or set a default image
                    ivItem1.setImageResource(R.drawable.home_placeholder)
                }
            } else {
                // If no images, show placeholder
                ivItem1.setImageResource(R.drawable.home_placeholder)
            }

            // Hide the divider line for the last item
            if (position == orderList.size - 1) {
                dividerLine.visibility = View.GONE // Assuming the divider is named 'divider'
            } else {
                dividerLine.visibility = View.VISIBLE
            }
        }
    }


    interface Click {
        fun clickItem(position: Int)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateOrders(cartItem: List<OrderDetailCartItem>, status: Int, productRatings: List<ProductRating?>?) {
        this.orderList = cartItem.filter { it.product != null }
        this.status=status==7
        this.productRatings = productRatings
        notifyDataSetChanged()
    }
}
