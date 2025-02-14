package com.cakecom.ui.productCustomization

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.databinding.FlowerRecyclerBinding
import com.cakecom.databinding.MoreOptionRecyclerBinding
import com.cakecom.response.GetProductByIdResponse
import com.cakecom.response.ProductByIDResponse

class MoreOptionAdapter(var arr:List<GetProductByIdResponse.Data.SuggestedProduct?>,var context: Context,var onclick: onclick):RecyclerView.Adapter<MoreOptionAdapter.ViewHolder>() {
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
        return arr?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item  = arr[position] ?: return

        holder.binding.apply {
            tvName.text=item.titleEn.toString()
            price.text="KWD "+item.price.toString()
            if (!item.images.isNullOrEmpty()) {
                Glide.with(context).load(item.images?.get(0)).into(img)
            }
            btnAdd.setOnClickListener {
                onclick.addItem(item._id.toString())
            }
            clMain.setOnClickListener {
                onclick.selectItem(item._id.toString())
            }

          //  price.text=item.discount.toString()
        }
    }
}
interface onclick{
    fun addItem(id:String)
    fun selectItem(id:String)
}