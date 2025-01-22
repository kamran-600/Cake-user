package com.cakecom.ui.adapters

import Const
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.MyorderRcItemBinding
import com.cakecom.response.AllOrderOrderData

class OrderAdapter(private var orderList: List<AllOrderOrderData>, var click: Click) :
    RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: MyorderRcItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            MyorderRcItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return orderList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = orderList[position]
        holder.binding.apply {
            mainCl.setOnClickListener {
                click.clickItem(position, item._id)
            }
            if (item.paymentOption == "COD") {
                holder.binding.ivMastercard.setImageResource(R.drawable.ic_cod)
            } else {
                holder.binding.ivMastercard.setImageResource(R.drawable.ic_visa_card)
            }

            tvOrderNumber.text = "#${item.orderId}"
            tvDateTime.text = Const.combinationOfDateAndTime(
                inputDate = item.deliveryDate,
                inputTime = item.timeSlot
            )
            tvPaymentMethod.text = item.paymentOption
            val (statusText, statusColor) = Const.getStatusByValue(item.status)
            tvStatus.text = statusText
            tvStatus.setTextColor(Color.parseColor(statusColor))

            // Filter cartItems to exclude items with null products
            val validCartItems = item.cartItems.filter { it.product != null }

            // List of ImageViews to display product images
            val imageViews = listOf(ivThumbnail, ivThumbnail2)
            var moreProducts = 0

            // Loop through valid cart items and load their images
            for (index in imageViews.indices) {
                if (index < validCartItems.size) {
                    val product = validCartItems[index].product
                    val imageUrl = product?.images?.firstOrNull()

                    Glide.with(holder.itemView.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.home_placeholder) // Placeholder while loading
                        .error(R.drawable.home_placeholder) // Fallback if loading fails
                        .into(imageViews[index])
                } else {
                    // If no product is available for the ImageView, show placeholder
                    Glide.with(holder.itemView.context)
                        .load(R.drawable.home_placeholder)
                        .into(imageViews[index])
                }
            }

            // Count remaining products for "+ more" label
            moreProducts = if (validCartItems.size > 2) validCartItems.size - 2 else 0

            // Show or hide the "+ more" label based on remaining products
            if (moreProducts > 0) {
                tvMoreImages.visibility = View.VISIBLE
                tvMoreImages.text = "+$moreProducts more"
            } else {
                tvMoreImages.visibility = View.GONE
            }
        }
    }


    interface Click {
        fun clickItem(position: Int, orderID: String)
    }

    fun updateOrders(newOrders: List<AllOrderOrderData>) {
        // Filter the list to include only items with non-null products
        this.orderList = newOrders.filter { it.cartItems != null }
        notifyDataSetChanged()
    }

}
