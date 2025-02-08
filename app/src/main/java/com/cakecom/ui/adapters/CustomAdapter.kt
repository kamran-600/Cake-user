package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.ItemTicketOrderBinding


class CustomAdapter(
    var list: List<String?>?,
    var selectedName: String? = null,
    private val onItemClick: (position: Int, name: String) -> Unit,
)  : RecyclerView.Adapter<CustomAdapter.ViewHolder>()/*, Filterable */{
    class ViewHolder(val binding : ItemTicketOrderBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTicketOrderBinding.inflate(LayoutInflater.from(parent.context), parent , false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list?.size ?: 0
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list?.get(position)
        with(holder.binding) {

            tvTitle.text = item

            tvTitle.isSelected = selectedName == item

            tvTitle.setOnClickListener {
                selectedName = item
                notifyDataSetChanged()
                onItemClick(position, item ?: "")
            }

        }
    }
}