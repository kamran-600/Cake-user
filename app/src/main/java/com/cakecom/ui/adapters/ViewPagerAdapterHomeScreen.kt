package com.cakecom.ui.adapters


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemViewpagerBinding
import com.cakecom.ui.fragment.OnboardingFragment

class ViewPagerAdapterHomeScreen() : RecyclerView.Adapter<ViewPagerAdapterHomeScreen.ViewHolder>() {

    inner class ViewHolder(val Binding: ItemViewpagerBinding) :
        RecyclerView.ViewHolder(Binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemViewpagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int = 3

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.Binding.img.setImageDrawable(
            AppCompatResources.getDrawable(
                holder.itemView.context,
                R.drawable.birthday_cake
            )
        )
    }


}