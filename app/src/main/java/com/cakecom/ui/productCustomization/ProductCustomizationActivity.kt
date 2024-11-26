package com.cakecom.ui.productCustomization

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityProductCustomizationBinding
import com.cakecom.response.ColourResponse
import com.cakecom.response.FlavoursResponse
import com.cakecom.response.ShapesResponse
import com.cakecom.response.ToppingsCategoryResponse
import com.cakecom.response.ToppingsResponse
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.viewModels.ProductViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import okhttp3.internal.notifyAll
import java.util.ArrayList

class ProductCustomizationActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityProductCustomizationBinding

    private lateinit var mViewModel: ProductViewModel
    private var shapeList = ArrayList<ShapesResponse.Data?>()
    private var flavourList = ArrayList<FlavoursResponse.Data?>()
    private var colorList = ArrayList<ColourResponse.Data?>()
    private var toppingList = ArrayList<ToppingsResponse.Data?>()
    private var toppingsCategoryList = ArrayList<ToppingsCategoryResponse.Data?>()

    private var shapeAdapter: ShapeAdapter? = null
    private var flavourAdapter: FlavourAdapter? = null
    private var colorAdapter: ColorAdapter? = null
    private var toppingAdapter: ToppingAdapter? = null
    private var toppingCategoryAdapter: ToppingCategoryAdapter? = null

    private var selectedShapeId = ""
    private var selectedFlavourId = ""
    private var selectedColorId = ""
    private var selectedToppingId = ""

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCustomizationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)

        initShapeRecycler()
        initFlavourRecycler()
        initColorRecycler()
        initToppingCategoryRecycler()
        initToppingRecycler()
        initViews()
        initControl()
        observer()
    }

    private fun initViews() {
        mViewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        mViewModel.getShapes(SharedPreference.get(this).accessToken)

        binding.staticOptions.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.shapeLabel -> {
                    mViewModel.getShapes(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = true
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                }

                R.id.flavourLabel -> {
                    mViewModel.getFlavours(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = true
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                }

                R.id.colorLabel -> {
                    mViewModel.getColors(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = true
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                }

                R.id.toppingsLabel -> {
                    mViewModel.getToppingCategories(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = true
                    binding.rclToppingCategoryView.isVisible = true
                    binding.clWriteAndPrint.isVisible = false
                }

                R.id.writeAndPrintLabel -> {
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = true
                }
            }
        }
    }

    private fun initControl() {
        binding.ivBack.setOnClickListener(this)
        binding.ivAddToWishList.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ivBack -> {
                finish()
            }

            R.id.ivAddToWishList -> {
                // Add to WishList
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observer() {
        mViewModel.getToppingCategories.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            mViewModel.getToppings(
                SharedPreference.get(this).accessToken,
                it.data[0]?.id.toString()
            )
            toppingsCategoryList.clear()
            toppingsCategoryList.addAll(it.data)
            toppingCategoryAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getToppings.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            toppingList.clear()
            toppingList.addAll(it.data)
            toppingAdapter?.notifyDataSetChanged()
        }

        mViewModel.getColors.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            colorList.clear()
            colorList.addAll(it.data)
            colorAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getShapes.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = it.data[0]?.id.toString(),
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
            shapeList.clear()
            shapeList.addAll(it.data)
            shapeAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getFlavours.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            flavourList.clear()
            flavourList.addAll(it.data)
            flavourAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.combinationImage.observe(this) {
            Glide.with(this)
                .load(it.data?.imageUrl.toString())
                .placeholder(R.drawable.home_placeholder)
                .into(binding.cakeImage)
        }

        mViewModel.progress.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            if (it) ProgressDialogUtils.getInstance().showProgress(this, false)
            else ProgressDialogUtils.getInstance().hideProgress()
        }

        mViewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }

    private fun initShapeRecycler() {
        shapeAdapter = ShapeAdapter(this, shapeList, onItemClick = { position ->
            selectedShapeId = shapeList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
        })
        binding.rclShapeView.adapter = shapeAdapter
    }

    private fun initFlavourRecycler() {
        flavourAdapter = FlavourAdapter(this, flavourList, onItemClick = { position ->
            selectedFlavourId = flavourList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
        })
        binding.rclFlavourView.adapter = flavourAdapter
    }

    private fun initColorRecycler() {
        colorAdapter = ColorAdapter(this, colorList, onItemClick = { position ->
            selectedColorId = colorList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
        })
        binding.rclColorView.adapter = colorAdapter
    }

    private fun initToppingRecycler() {
        toppingAdapter = ToppingAdapter(this, toppingList, onItemClick = { position ->
            selectedToppingId = toppingList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
        })
        binding.rclToppingView.adapter = toppingAdapter
    }

    private fun initToppingCategoryRecycler() {
        toppingCategoryAdapter =
            ToppingCategoryAdapter(this, toppingsCategoryList, onItemClick = { position ->
                mViewModel.getToppings(
                    SharedPreference.get(this).accessToken,
                    toppingsCategoryList[position]?.id.toString()
                )
            })
        binding.rclToppingCategoryView.adapter = toppingCategoryAdapter
    }
}