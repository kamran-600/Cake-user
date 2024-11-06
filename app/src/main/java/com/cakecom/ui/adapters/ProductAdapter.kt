package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.CakeFlowerItemBinding
import com.cakecom.response.ResponseGroupByCategory

class ProductAdapter(private val productList: ArrayList<ResponseGroupByCategory.Data.Product?>?) :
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
        return productList?.size?:0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {

            if (productList?.get(position)?.images?.size==0){

            }else{
                Glide.with(img).load(productList?.get(position)?.images?.get(0)).placeholder(R.drawable.category_placeholder).into(img)

            }
            tvName.text=productList?.get(position)?.titleEn
            tvTitle.text=productList?.get(position)?.descriptionEn
            price.text=productList?.get(position)?.price.toString() + " KWD"


        }
    }
}
