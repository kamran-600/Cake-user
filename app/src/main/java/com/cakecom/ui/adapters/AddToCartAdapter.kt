package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ItemAddToCartBinding
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.utils.showCustomDialog

class AddToCartAdapter(
    private val context: Context,
    var list: List<GetAllCartAItemResponse.Data?>?,
    var onClickListener: OnClickListener,
    private val onPrintPhotoClick : (printImageUrl : String) -> Unit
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

        val singleItem = list?.get(position)

        holder.binding.apply {
            var maxItem = singleItem?.product?.skuLimit ?: 0
            var item = singleItem?.quantity?:0

            tvCakesName.text = singleItem?.product?.titleEn.toString()

            if (singleItem?.product?.titleEn.isNullOrEmpty() || singleItem?.product?.isDeleted == true || singleItem?.product?.inStock == false){
                tvUnavailable.isVisible = true
                ivAdd.isEnabled = false

            }else{
                tvUnavailable.isVisible = false
                ivAdd.isEnabled = true
            }


            if(singleItem?.product?.type !="cake"){
                tvCakesName.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0) // Hides the drawable icon
                if (singleItem?.product?.images.isNullOrEmpty().not()){
                    Glide.with(context).load(singleItem?.product?.images?.get(0)).into(ivCake)
                }else{
                    Glide.with(context).load(R.drawable.category_placeholder).into(ivCake)
                }
            }
            else{
                tvCakesName.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.editt, 0) // Displays the drawable icon

                if (singleItem?.combinationImage.isNullOrEmpty().not()){
                    Glide.with(context).load(singleItem?.combinationImage).into(ivCake)
                }else{
                    Glide.with(context).load(R.drawable.category_placeholder).into(ivCake)
                }
            }
            tvItemNo.text = singleItem?.quantity.toString()
//            price.text = singleItem?.product?.price?.minus(singleItem?.product?.discount ?: 0.0).toString()+" KWD"

            price.text = singleItem?.unitPrice.toString()+" KWD"

            tvTitle.text = singleItem?.product?.type
//            price.text = singleItem?.totalPrice.toString()+" KWD"

            if (singleItem?.writeOnCake.isNullOrEmpty()){
                tvWriteOnCakeAndPrintOnCake.text = null
            }else{
                tvWriteOnCakeAndPrintOnCake.text =
                    context.getString(R.string.message_write_on_cake, singleItem?.writeOnCake)
            }
            if (singleItem?.printOnCake.isNullOrEmpty()){
                tvWriteOnCakeAndPrintOnCake.setCompoundDrawablesWithIntrinsicBounds(0,0,0,0)
            }else{
                tvWriteOnCakeAndPrintOnCake.setOnClickListener {
                    onPrintPhotoClick(singleItem?.printOnCake.toString())
                }
                tvWriteOnCakeAndPrintOnCake.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.print_photo, 0)
            }





            ivRemove.setOnClickListener {
                if (item >=0) {
                    tvItemNo.text = (--item).toString()
//                    price.text = (singleItem?.unitPrice?.times(item)).toString()+" KWD"
                    onClickListener.changeQty(position, "remove", item,singleItem!!, list!![position]?._id.toString())
                }
            }
            ivAdd.setOnClickListener {
                if (maxItem > item) {
                    tvItemNo.text = (++item).toString()
//                    price.text =(singleItem?.unitPrice?.times(item)).toString()+" KWD"
                    onClickListener.changeQty(position, "add", item, singleItem!!,list!![position]?._id.toString())

                } else showCustomDialog(context, context.getString(R.string.max_limit_reached))
            }
            tvCakesName.setOnClickListener {
                onClickListener.changeQty(position, "edit", item,singleItem!!)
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