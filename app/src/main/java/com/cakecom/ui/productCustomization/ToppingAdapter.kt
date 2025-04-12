package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemFlavourBinding
import com.cakecom.response.ToppingsResponse

class ToppingAdapter(
    val context: Context,
    var toppingList: ArrayList<ToppingsResponse.Data?>?,
    var selectTop: selectTop

) : RecyclerView.Adapter<ToppingAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemFlavourBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemFlavourBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return toppingList?.size ?: 0
    }

    @SuppressLint("SetTextI18n", "NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            if (!toppingList?.get(holder.absoluteAdapterPosition)?.image.isNullOrEmpty()) {
                Glide.with(context)
                    .load((toppingList?.get(holder.absoluteAdapterPosition)?.image ?: "").trim())
                    .placeholder(R.drawable.home_placeholder).into(img)
            } else {
                Glide.with(context).load(R.drawable.home_placeholder).into(img)
            }

            if (toppingList?.get(position)?.selected == true) {
                clMain.setBackgroundResource(R.drawable.bg_outline_red)
            } else {
                clMain.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
            }

            tvName.text = toppingList?.get(holder.absoluteAdapterPosition)?.nameEn
            price.text =
                "+${toppingList?.get(holder.absoluteAdapterPosition)?.price.toString()} KWD"

            root.setOnClickListener {
                toppingList?.get(position)?.selected = toppingList?.get(position)?.selected?.not()
                selectTop.clickSelection(toppingList?.get(position)?.id.toString())
                notifyDataSetChanged()
            }
        }
    }
}

interface selectTop {
    fun clickSelection(id: String)
}
