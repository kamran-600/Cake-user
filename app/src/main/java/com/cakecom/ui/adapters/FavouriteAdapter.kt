package com.cakecom.ui.adapters



import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.databinding.ProductSubcategoryBinding
import com.cakecom.response.WishListDataResponse


class FavouriteAdapter(private val favouriteList: List<WishListDataResponse.Data?>,var click:Click) :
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
        return favouriteList?.size?:0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.binding.apply {
            Glide.with(img).load(favouriteList?.get(position)?.images?.get(0)).into(img)
            tvName.text=favouriteList?.get(position)?.titleEn
            tvTitle.text=favouriteList?.get(position)?.descriptionEn
            price.text=favouriteList?.get(position)?.price.toString()+" KWD"

            ivFav.setOnClickListener {
                click.clickFav(position,favouriteList?.get(position)?.id?:"")
            }

        }
    }
interface  Click{
    fun clickFav(position: Int,productID:String)
}
}
