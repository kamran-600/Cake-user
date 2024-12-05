package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemTimeSlotBinding
import com.cakecom.ui.adapters.AddToCartAdapter.ViewHolder

class TimeSlotAdapter(
    private val context: Context,
    //private val productList: ArrayList<ResponseGroupByCategory.Data.Product?>?,
    var onClickListener: OnClickListener
) :
    RecyclerView.Adapter<TimeSlotAdapter.ViewHolder>() {
    private var selectedItem = RecyclerView.NO_POSITION

    inner class ViewHolder(val binding: ItemTimeSlotBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemTimeSlotBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            // Set click listener
            root.setOnClickListener {
                if (selectedItem != position) {
                    val previouslySelectedItem = selectedItem
                    selectedItem = position
                    // Notify item changes to reflect selection
                    notifyItemChanged(previouslySelectedItem)
                    notifyItemChanged(selectedItem)
                    onClickListener.onClick(position,tvSlot.text.toString(), 0)
                }
            }

            // Update UI based on selection
            if (selectedItem == position) {
                tvSlot.setTextColor(context.getColor(R.color.red))
                tvSlot.setBackgroundResource(R.drawable.bg_round_pink_red)

            } else {
                // Not selected state
                tvSlot.setTextColor(context.getColor(R.color.black))
                tvSlot.setBackgroundResource(R.drawable.bg_round_white_border_ea)
            }

        }
    }
}