package com.cakecom.ui.adapters


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemViewpagerBinding
import com.cakecom.response.BannerResponse

class ViewPagerAdapterHomeScreen(var data: List<BannerResponse.Data?>?,var clickBanner: clickBanner) : RecyclerView.Adapter<ViewPagerAdapterHomeScreen.ViewHolder>() {

    inner class ViewHolder(val binding: ItemViewpagerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemViewpagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int = data?.size?:0

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        Glide.with(holder.itemView.context).load(data?.get(position)?.bannerImage).placeholder(R.drawable.home_placeholder).into(holder.binding.img)
        holder.binding.root.setOnClickListener {
            clickBanner.banner(data?.get(position)!!)
        }
    }
}

interface clickBanner{
    fun banner(data:BannerResponse.Data)
}