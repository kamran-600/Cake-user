package com.cakecom.ui.adapters



import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.CakeFlowerTradingItemBinding

class TrendingCollectionAdapter(val imageTwo: Int) : RecyclerView.Adapter<TrendingCollectionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CakeFlowerTradingItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            CakeFlowerTradingItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = 25

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.img.setImageResource(imageTwo)
    }

}