package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.CakeFlowerItemBinding
import com.cakecom.databinding.ItemCategoryBinding
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.ui.adapters.CategoryAdapter.OnClick

class AddOnsAdapter(
    private val context: Context,
   // private val categoryList: ArrayList<ResponseGroupByCategory.Data?>,
    private var onClick: OnClickListener
) :
    RecyclerView.Adapter<AddOnsAdapter.ViewHolder>() {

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
        return 6//categoryList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
      //  val categoryItem = categoryList[position]
        holder.binding.apply {
           /* if (!productList?.get(position)?.images.isNullOrEmpty()) {
                Glide.with(context).load(productList?.get(position)?.images?.get(0) ?: "")
                    .placeholder(R.drawable.home_placeholder).into(img)
            } else {
                Glide.with(context).load(R.drawable.home_placeholder).into(img)
            }

            tvName.text = productList?.get(position)?.titleEn ?: ""
            tvTitle.text = productList?.get(position)?.type ?: ""
            price.text = "${productList?.get(position)?.discount.toString()} KWD"
            tvPriceWithoutDiscount.text = "${productList?.get(position)?.price.toString()} KWD"
            tvPriceWithoutDiscount.paintFlags = tvPriceWithoutDiscount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG

            root.setOnClickListener {
                onItemClick(position)
            }*/
        }
    }
}