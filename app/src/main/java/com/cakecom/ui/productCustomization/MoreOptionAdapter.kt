package com.cakecom.ui.productCustomization

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.databinding.FlowerRecyclerBinding
import com.cakecom.databinding.MoreOptionRecyclerBinding
import com.cakecom.response.ProductByIDResponse

class MoreOptionAdapter(var arr:ArrayList<ProductByIDResponse.Data.Suggestion>,var context: Context,var onclick: onclick):RecyclerView.Adapter<MoreOptionAdapter.ViewHolder>() {
    class ViewHolder(var binding:MoreOptionRecyclerBinding):RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            MoreOptionRecyclerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    }

    override fun getItemCount(): Int {
        return arr.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            tvName.text=arr[position].titleEn.toString()
            price.text="KWD "+arr[position].price.toString()
            if (!arr[position].images.isNullOrEmpty()) {
                Glide.with(context).load(arr[position].images?.get(0)).into(img)
            }
            btnAdd.setOnClickListener {
                onclick.addItem(arr[position].id.toString())
            }
            clMain.setOnClickListener {
                onclick.selectItem(arr[position].id.toString())
            }

          //  price.text=arr[position].discount.toString()
        }
    }
}
interface onclick{
    fun addItem(id:String)
    fun selectItem(id:String)
}