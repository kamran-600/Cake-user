package com.cakecom.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.CakeFlowerItemBinding
import com.cakecom.response.ResponseCategoryByType

class ProductAdapter(
    private val context: Context,
    var productList: ArrayList<ResponseCategoryByType.Data>,
    private var click: click, var type:Int?=null
) :
    RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CakeFlowerItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            CakeFlowerItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return productList?.size ?: 0
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            if (type!=null){
                tvPriceWithoutDiscount.isVisible=false
            }
            mainL.setOnClickListener {
                click.onClick(position)
            }
            if (!productList?.get(position)?.images.isNullOrEmpty()) {
                Glide.with(context).load(productList?.get(position)?.images?.get(0) ?: "")
                    .placeholder(R.drawable.home_placeholder).into(img)
            } else {
                Glide.with(context).load(R.drawable.home_placeholder).into(img)
            }
            tvName.text = productList?.get(position)?.titleEn ?: ""
            tvTitle.text = productList?.get(position)?.type ?: ""
            val discountedPrice = productList?.get(position)?.discount ?: 0
//            val totalAmount = productList?.get(position)?.price?.toIntOrNull() ?: 0
//            price.text = "${totalAmount - discount} KWD"
            price.text = "$discountedPrice KWD"
            tvPriceWithoutDiscount.text = "${productList?.get(position)?.price.toString()} KWD"
            tvPriceWithoutDiscount.paintFlags = tvPriceWithoutDiscount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG

        }
    }
}
interface click{
    fun onClick(position: Int)
}
