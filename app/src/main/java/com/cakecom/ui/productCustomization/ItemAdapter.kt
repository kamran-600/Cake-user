package com.cakecom.ui.productCustomization

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemFlavourBinding
import com.cakecom.databinding.ItemsLayoutBinding
import com.cakecom.response.ResponseOrderPlace

class ItemAdapter(var arr:ArrayList<ResponseOrderPlace.Data.CartItem>):RecyclerView.Adapter<ItemAdapter.ViewHolder>() {
    class ViewHolder(var binding:ItemsLayoutBinding):RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemsLayoutBinding.inflate(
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
           name.text=arr[position].product?.titleEn.toString()
           type.text=arr[position].product?.type.toString()
           price.text="KWD "+arr[position].unitPrice.toString()
           qty.text= root.context.getString(R.string.qty)+arr[position].quantity?.toString()
           if (position==arr.size-1){
               v1.isVisible=false
           }

       }
    }
}