package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemAddToCartBinding
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.utils.showCustomDialog

class AddToCartAdapter(
    private val context: Context,
    var list: List<GetAllCartAItemResponse.Data?>?,
    var onClickListener: OnClickListener
) :
    RecyclerView.Adapter<AddToCartAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemAddToCartBinding) : RecyclerView.ViewHolder(binding.root)



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemAddToCartBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            var maxItem = list?.get(position)?.product?.skuLimit ?: 0
            var item = list?.get(position)?.quantity?:0
            tvCakesName.text = list?.get(position)?.product?.titleEn.toString()
            if(list?.get(position)?.product?.type!="cake"){
                tvCakesName.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0) // Hides the drawable icon
            }
            else{
                tvCakesName.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.editt, 0) // Displays the drawable icon
            }
            tvItemNo.text = list?.get(position)?.quantity.toString()
//            price.text = list?.get(position)?.product?.price?.minus(list?.get(position)?.product?.discount ?: 0.0).toString()+" KWD"

            price.text = list?.get(position)?.unitPrice.toString()+" KWD"
            if (list?.get(position)?.product?.images.isNullOrEmpty().not()){
                Glide.with(context).load(list?.get(position)?.product?.images?.get(0)).into(ivCake)
            }else{
                Glide.with(context).load(R.drawable.category_placeholder).into(ivCake)
            }
            tvTitle.text = list?.get(position)?.product?.type
//            price.text = list?.get(position)?.totalPrice.toString()+" KWD"
            ivRemove.setOnClickListener {
                if (item >=0) {
                    tvItemNo.text = (--item).toString()
//                    price.text = (list?.get(position)?.unitPrice?.times(item)).toString()+" KWD"
                    onClickListener.changeQty(position, "remove", item,list?.get(position)!!, list!![position]?._id.toString())
                }
            }
            ivAdd.setOnClickListener {
                if (maxItem > item) {
                    tvItemNo.text = (++item).toString()
//                    price.text =(list?.get(position)?.unitPrice?.times(item)).toString()+" KWD"
                    onClickListener.changeQty(position, "add", item, list?.get(position)!!,list!![position]?._id.toString())

                } else showCustomDialog(context, context.getString(R.string.max_limit_reached))
            }
            tvCakesName.setOnClickListener {
                onClickListener.changeQty(position, "edit", item,list?.get(position)!!)
            }
        }


    }

    override fun getItemCount(): Int {
        return list?.size ?: 0
    }
}

interface OnClickListener {
    fun onClick(position: Int, where: String, item: Int = 0)
    fun changeQty(position: Int, where: String, item: Int = 0,data:GetAllCartAItemResponse.Data?=null,cartId:String?=null)
}