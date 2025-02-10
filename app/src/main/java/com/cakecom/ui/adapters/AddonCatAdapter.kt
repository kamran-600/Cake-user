package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.AddonCatRecyclerBinding
import com.cakecom.databinding.ItemCategoryBinding
import com.cakecom.response.ResponseAddOn
import com.cakecom.ui.productCustomization.onclick

class AddonCatAdapter(var arr:ArrayList<ResponseAddOn.Data>,var context: Context,var onclicks: onCLicks):RecyclerView.Adapter<AddonCatAdapter.ViewHolder>() {
    class ViewHolder(var binding:AddonCatRecyclerBinding):RecyclerView.ViewHolder(binding.root)
    var selectedPos=0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddonCatAdapter.ViewHolder {
        return ViewHolder(
            AddonCatRecyclerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    }

    override fun onBindViewHolder(holder: AddonCatAdapter.ViewHolder, position: Int) {
       holder.binding.apply {
           btnBalloons.text=arr[position].nameEn.toString().replaceFirstChar { it.uppercaseChar() }
           if (selectedPos!=position){
               btnBalloons.setTextColor(context.getColor(R.color.black))
               btnBalloons.setBackgroundResource(R.drawable.bg_round_brown)
           }
           else{
               btnBalloons.setTextColor(context.getColor(R.color.red))
               btnBalloons.setBackgroundResource(R.drawable.corner_round_white)
           }
           btnBalloons.setOnClickListener {
              selectedPos=position
               onclicks.selectCat(arr[position]._id.toString())
               notifyDataSetChanged()
           }

       }
    }

    override fun getItemCount(): Int {
     return arr.size
    }

}
interface onCLicks{
    fun selectCat(id:String)
}