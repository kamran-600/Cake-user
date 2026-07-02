package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemShapeBinding
import com.cakecom.response.ShapesResponse

class ShapeAdapter(
    val context: Context,
    private val shapeList: ArrayList<ShapesResponse.Data?>?,
    private val onItemClick: (position: Int) -> Unit
) : RecyclerView.Adapter<ShapeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemShapeBinding) :
        RecyclerView.ViewHolder(binding.root)

     var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemShapeBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return shapeList?.size ?: 0
    }

    @SuppressLint("SetTextI18n", "NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            if (!shapeList?.get(position)?.image.isNullOrEmpty()) {
                Glide.with(context).load(shapeList?.get(position)?.image ?: "")
                    .placeholder(R.drawable.home_placeholder).into(img)
            } else {
                Glide.with(context).load(R.drawable.home_placeholder).into(img)
            }

            if (selectedPosition == holder.bindingAdapterPosition) {
                clMain.setBackgroundResource(R.drawable.bg_outline_red)
            } else {
                clMain.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
            }

            tvName.text = shapeList?.get(position)?.nameEn
            tvPeople.text = "Good for ${shapeList?.get(position)?.people.toString()} People"
            tvSizeAndWeight.text =
                "${shapeList?.get(position)?.weight} KG | ${
                    shapeList?.get(position)?.dimensions?.length
                }x${
                    shapeList?.get(position)?.dimensions?.width
                }x${
                    shapeList?.get(position)?.dimensions?.height
                }"

            price.text = "+${shapeList?.get(position)?.price.toString()} KWD"

            root.setOnClickListener {
                onItemClick(position)
                selectedPosition = holder.bindingAdapterPosition
                Log.d("TAG", selectedPosition.toString())
                notifyDataSetChanged()
            }
        }
    }
}
