package com.cakecom.ui.adapters


import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.PaintCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ProductSubcategoryBinding
import com.cakecom.response.WishListDataResponse


class FavouriteAdapter(
    private val favouriteList: List<WishListDataResponse.Data?>,
    var click: Click
) :
    RecyclerView.Adapter<FavouriteAdapter.ViewHolder>() {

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
        return favouriteList?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = favouriteList?.get(position)

        holder.binding.apply {

            if (item?.images.isNullOrEmpty().not()) {
                Glide.with(img).load(item?.images?.get(0)).into(img)
            } else {
                Glide.with(img).load(R.drawable.category_placeholder).into(img)
            }
            tvName.text = item?.titleEn
            tvTitle.text = item?.descriptionEn
            price.text = item?.discount.toString() + " KWD"
            tvPriceWithoutDiscount.text = item?.price.toString() + " KWD"
            tvPriceWithoutDiscount.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG

            ivFav.setOnClickListener {
                click.clickFav(position, item?.id ?: "")
            }

            root.setOnClickListener {
                click.onItemClick(item?.id ?: "", type = item?.type ?: "")
            }

        }
    }

    interface Click {
        fun clickFav(position: Int, productID: String)
        fun onItemClick(productID: String, type: String)
    }
}
