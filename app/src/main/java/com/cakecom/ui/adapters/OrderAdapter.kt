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

class OrderAdapter(private var orderList: List<AllOrderOrderData>, var click: Click, var isFromOngoing: Boolean) :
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

            // Set payment method icon
            if (item.paymentOption == "COD") {
                ivMastercard.setImageResource(R.drawable.ic_cod)
            } else {
                ivMastercard.setImageResource(R.drawable.ic_visa_card)
            }

            // Set order details
            tvOrderNumber.text = "#${item.orderId}"
            tvDateTime.text = Const.combinationOfDateAndTime(
                inputDate = item.deliveryDate,
                inputTime = item.timeSlot
            )
            tvPaymentMethod.text = item.paymentOption
            val (statusText, statusColor) = Const.getStatusByValueUpdatedInLast(item.status)
            tvStatus.text = statusText
            tvStatus.setTextColor(Color.parseColor(statusColor))

            // Filter cartItems to exclude items with null products
            val validCartItems = item.cartItems.filter { it.product != null }

            // ImageViews for the product images
            val imageViews = listOf(ivThumbnail, ivThumbnail2)

            // Handle the images based on the number of validCartItems
            when (validCartItems.size) {
                0 -> {
                    ivThumbnail.visibility = View.GONE
                    ivThumbnail2.visibility = View.INVISIBLE
                }
                1 -> {
                    // Only show the second image with the first image gone
                    val imageUrl = validCartItems[0].product?.images?.firstOrNull()
                    if (!imageUrl.isNullOrEmpty()) {
                        Glide.with(holder.itemView.context)
                            .load(imageUrl)
                            .into(ivThumbnail2)
                        ivThumbnail2.visibility = View.VISIBLE
                    } else {
                        ivThumbnail2.visibility = View.INVISIBLE
                    }
                    ivThumbnail.visibility = View.GONE
                }
                else -> {
                    // Show both images
                    for (index in imageViews.indices) {
                        val product = validCartItems[index].product
                        val imageUrl = product?.images?.firstOrNull()

                        if (!imageUrl.isNullOrEmpty()) {
                            Glide.with(holder.itemView.context)
                                .load(imageUrl)
                                .into(imageViews[index])
                            imageViews[index].visibility = View.VISIBLE
                        } else {
                            Glide.with(holder.itemView.context)
                                .load(R.drawable.home_placeholder)
                                .into(imageViews[index])
                            imageViews[index].visibility = View.VISIBLE
                        }
                    }
                }
            }

            val moreProducts = if (validCartItems.size > 2) validCartItems.size - 2 else 0
            if (moreProducts > 0) {
                tvMoreImages.visibility = View.VISIBLE
                tvMoreImages.text = root.context.getString(R.string.more, moreProducts)
            } else {
                tvMoreImages.visibility = View.GONE
            }
        }
    }




    interface Click {
        fun clickItem(position: Int, orderID: String)
    }

    fun updateOrders(newOrders: List<AllOrderOrderData>, isFromOngoing: Boolean) {
        // Filter the list to include only items with non-null products
        this.orderList = newOrders.filter { it.cartItems != null }
        this.isFromOngoing=isFromOngoing
        notifyDataSetChanged()
    }
}
