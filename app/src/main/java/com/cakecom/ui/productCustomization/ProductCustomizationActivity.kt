package com.cakecom.ui.productCustomization

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityProductCustomizationBinding
import com.cakecom.databinding.LayoutChooseFileOptionBinding
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.ColourResponse
import com.cakecom.response.FlavoursResponse
import com.cakecom.response.ShapesResponse
import com.cakecom.response.ToppingsCategoryResponse
import com.cakecom.response.ToppingsResponse
import com.cakecom.response.UpdateToCartRequest
import com.cakecom.ui.HomeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.compressQualityIfNeedAndHitUploadFileApi
import com.cakecom.utils.createImageUri
import com.cakecom.utils.hasPermissionInManifest
import com.cakecom.utils.isPermissionGranted
import com.cakecom.utils.makeStrikeThrough
import com.cakecom.utils.openAppInfo
import com.cakecom.utils.setStatusBarColor
import com.cakecom.utils.showApiErrorToast
import com.cakecom.utils.showToast
import com.cakecom.viewModels.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ProductCustomizationActivity : BaseActivity(), View.OnClickListener {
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


    private var productId = ""

    private var discount = 0
    private var totalPrice = ""
    private var come = ""
    private val CAMERA_REQUEST = 111
    private var updateItemId = ""
    private var quantity = 0
    private var uploadSomethingPrint = ""

    private var combinationImage = ""

    private lateinit var imageSourceTypeDialog: BottomSheetDialog
    private var cameraImageUri: Uri? = null

    //    companion object {
    private var selectedShapeId = ""
    private var selectedFlavourId = ""
    private var selectedColorId = ""
    private var toppingListString = ArrayList<String>()

//        private var selectedToppingId = ""
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCustomizationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setStatusBarColor(R.color.status_bar_color)
        initView()
        initShapeRecycler()
        initFlavourRecycler()
        initColorRecycler()
        initToppingCategoryRecycler()
        initToppingRecycler()

        initControl()
        observer()

        binding.textView.setOnClickListener {
            Log.d("TAG", "selectedShapeId : "+selectedShapeId)
            Log.d("TAG", "selectedFlavourId : "+selectedFlavourId)
            Log.d("TAG", "selectedColorId : "+selectedColorId)
            Log.d("TAG", "selectedToppingId : "+toppingListString.joinToString(","))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("selectedShapeId", selectedShapeId)
        outState.putString("selectedColorId", selectedColorId)
        outState.putString("selectedFlavourId", selectedFlavourId)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        selectedShapeId = savedInstanceState.getString("selectedShapeId").toString()
        selectedColorId = savedInstanceState.getString("selectedColorId").toString()
        selectedFlavourId = savedInstanceState.getString("selectedFlavourId").toString()
        // Use the saved imagePath to display the image
    }

    @SuppressLint("SetTextI18n")
    override fun initView() {
        mViewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        come = intent.getStringExtra("come").toString()

        productId = intent.getStringExtra("productId").toString()

        mViewModel.getById(
            accesstoken = SharedPreference.get(this).accessToken,
            id = productId
        )

        if (come == "update") {
            quantity = intent.getIntExtra("quantity", 0)
            updateItemId = intent.getStringExtra("updateItemId").toString()
            selectedColorId = intent.getStringExtra("selectedColorId").toString()
            if (intent.getStringExtra("printOnCake").toString() != "null") {
                uploadSomethingPrint = intent.getStringExtra("printOnCake") ?: ""

                if (uploadSomethingPrint.isNotEmpty()) {
                    binding.remove.isVisible = true
                    Glide.with(this).load(uploadSomethingPrint).into(binding.ivUploadPhoto)
                    binding.tvUploadPhoto.isVisible = false
                    binding.ivUploadPhoto.isVisible = true
                }

            }
            selectedShapeId = intent.getStringExtra("selectedShapeId") ?: ""
            binding.etWriteOnTheCake.setText(intent.getStringExtra("writeOnCake")?: "")
            selectedFlavourId = intent.getStringExtra("selectedFlavourId") ?: ""
            binding.tvWroteOnCake.text = intent.getStringExtra("writeOnCake") ?: ""
            toppingListString.addAll(
                intent.getStringExtra("toppingListString")?.split(",") ?: arrayListOf()
            )
//            Log.d("TAG", "Toppings : ${intent.getStringExtra("toppingListString")}")


//            mViewModel.getById(
//                SharedPreference.get(this).accessToken,
//                intent.getStringExtra("productId").toString()
//            )
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
        }




        mViewModel.getShapes(SharedPreference.get(this).accessToken)


        binding.shapeLabel.isChecked = true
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
                    binding.tvWroteOnCake.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                }

                R.id.flavourLabel -> {
                    mViewModel.getFlavours(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = true
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.tvWroteOnCake.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                }

                R.id.colorLabel -> {
                    mViewModel.getColors(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = true
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.tvWroteOnCake.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                }

                R.id.toppingsLabel -> {
                    mViewModel.getToppingCategories(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = true
                    binding.rclToppingCategoryView.isVisible = true
                    binding.clWriteAndPrint.isVisible = false
                    binding.tvWroteOnCake.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                }

                R.id.writeAndPrintLabel -> {
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = true
                    binding.tvWroteOnCake.isVisible = !binding.tvWroteOnCake.text.isNullOrEmpty()
                    if (come == "update") {
                        binding.btnNext.text = getString(R.string.update_cart)
                    } else {
                        binding.btnNext.text = getString(R.string.add_to_cart)
                    }
                }
            }
        }

        binding.etWriteOnTheCake.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) {
                    binding.tvWroteOnCake.isVisible = false
                    binding.tvWroteOnCake.text = ""
                } else {
                    binding.tvWroteOnCake.isVisible = true
                    binding.tvWroteOnCake.text = s
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

    }


    @SuppressLint("SetTextI18n")
    override fun initControl() {
        binding.remove.setOnClickListener {
            uploadSomethingPrint = ""
            binding.ivUploadPhoto.setImageBitmap(null)
            binding.remove.isVisible = false
            binding.tvUploadPhoto.isVisible = true
            binding.ivUploadPhoto.isVisible = false

            binding.tvPrice.text = (binding.tvPrice.text.replace(Regex("KWD"), "").trim()
                .toDouble() - 14.0).roundToInt().toString() + " KWD"
            binding.tvPriceWithoutDiscount.text =
                (binding.tvPriceWithoutDiscount.text.replace(Regex("KWD"), "").trim()
                    .toDouble() - 14.0).roundToInt().toString() + " KWD"
            binding.tvPriceWithoutDiscount.makeStrikeThrough()


        }
        binding.ivBack.setOnClickListener(this)
        binding.ivAddToWishList.setOnClickListener(this)
        binding.tvUploadPhoto.setOnClickListener(this)
        binding.ivUploadPhoto.setOnClickListener(this)
        binding.btnNext.setOnClickListener(this)
    }

    @SuppressLint("SetTextI18n")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ivBack -> {
                finish()
            }

            R.id.ivAddToWishList -> {
                //Add to WishList

                mViewModel.makefavouriteUnfavourite(
                    SharedPreference.get(this).accessToken,
                    intent.getStringExtra("productId").toString()
                )


            }

            R.id.tvUploadPhoto -> {
                sheetDialog()
            }

            R.id.ivUploadPhoto -> {
                sheetDialog()
            }

            R.id.btnNext -> {
                if (binding.shapeLabel.isChecked) {
                    if (come != "update") {
                        toppingListString.clear()
                    }
                    binding.flavourLabel.isChecked = true
//                    mViewModel.getFlavours(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = true
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                } else if (binding.flavourLabel.isChecked) {
                    if (come != "update") {
                        toppingListString.clear()
                    }
                    binding.colorLabel.isChecked = true
//                    mViewModel.getColors(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = true
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                } else if (binding.colorLabel.isChecked) {
                    if (come != "update") {
                        toppingListString.clear()
                    }
                    binding.toppingsLabel.isChecked = true
//                    mViewModel.getToppingCategories(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = true
                    binding.rclToppingCategoryView.isVisible = true
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = getString(R.string.next)
                } else if (binding.toppingsLabel.isChecked) {
                    binding.writeAndPrintLabel.isChecked = true
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = true
                    if (come == "update") {
                        binding.btnNext.text = getString(R.string.update_cart)
                    } else {
                        binding.btnNext.text = getString(R.string.add_to_cart)
                    }
                } else if (binding.writeAndPrintLabel.isChecked) {


                    if (come == "update") {
                        mViewModel.updateToCart(

                            accessToken = SharedPreference.get(this).accessToken,
                            request = UpdateToCartRequest(
                                colour = selectedColorId.ifEmpty { null },
                                flavour = selectedFlavourId.ifEmpty { null }.also { Log.d("TAG", it.toString()) },
                                message = binding.etWriteAdditional.text.toString().trim(),
                                printOnCake = uploadSomethingPrint,
                                productId = productId,
                                shape = selectedShapeId,
                                toppings = toppingListString.filter { it.isNotEmpty() },
                                writeOnCake = binding.etWriteOnTheCake.text.toString().trim(),
                                quantity = quantity,
                                combinationImage = combinationImage
                            ), id = updateItemId
                        )
                    } else
                        mViewModel.addToCart(
                            accessToken = SharedPreference.get(this).accessToken,
                            request = AddToCartRequest(
                                colour = selectedColorId.ifEmpty { null },
                                flavour = selectedFlavourId.ifEmpty { null }.also { Log.d("TAG", it.toString()) },
                                message = binding.etWriteAdditional.text.toString().trim(),
                                printOnCake = uploadSomethingPrint,
                                productId = productId,
                                shape = selectedShapeId,
                                toppings = toppingListString.filter { it.isNotEmpty() },
                                writeOnCake = binding.etWriteOnTheCake.text.toString().trim(),
                                combinationImage = combinationImage
                            )
                        )

                }
            }
        }
    }


    @SuppressLint("NotifyDataSetChanged", "SetTextI18n")
    private fun observer() {

        mViewModel.makeFavouriteResponse.observe(this) {
            mViewModel.getById(
                SharedPreference.get(this).accessToken,
                intent.getStringExtra("productId").toString()
            )

            if (binding.ivAddToWishList.tag == "unchecked") {
                showToast(getString(R.string.add_to_wishlist))
            } else {
                showToast(getString(R.string.remove_from_wishlist))
            }

        }

        mViewModel.getById.observe(this) {
            binding.tvPrice.visibility = View.INVISIBLE
            binding.tvPriceWithoutDiscount.visibility = View.INVISIBLE

            if (it.data?.product?.wishlisted == true) {
                if (binding.ivAddToWishList.tag == "unchecked") {
                    binding.tvPrice.visibility = View.VISIBLE
                    binding.tvPriceWithoutDiscount.visibility = View.VISIBLE
                }
                binding.ivAddToWishList.tag = "checked"
                binding.ivAddToWishList.setImageResource(R.drawable.un_fav)
            } else {
                if (binding.ivAddToWishList.tag == "checked") {
                    binding.tvPrice.visibility = View.VISIBLE
                    binding.tvPriceWithoutDiscount.visibility = View.VISIBLE
                }
                binding.ivAddToWishList.tag = "unchecked"
                binding.ivAddToWishList.setImageResource(R.drawable.fav)
            }

            totalPrice = it?.data?.product?.price.toString()

//            binding.tvPrice.text = it?.data?.product?.discount.toString() + " KWD"  // it is discounted Price in discount key
//            binding.tvPriceWithoutDiscount.text = it?.data?.product?.price.toString() + " KWD"
            discount = (it.data?.product?.price ?: 0).minus(it.data?.product?.discount ?: 0)
            binding.tvPriceWithoutDiscount.makeStrikeThrough()


            binding.tvTitle.text = it?.data?.product?.titleEn.toString()
            binding.tvCat.text = it?.data?.product?.type.toString()
            binding.ratingBar.rating = it.data?.product?.averageRating?.toFloat() ?: 0f

            binding.tvReviews.text = (it.data?.product?.reviews?.size ?: 0).toString() + " Reviews"

        }

        mViewModel.uploadFileResponse.observe(this) {
            if (it.data.isNullOrEmpty()) {
                binding.tvUploadPhoto.isVisible = true
                binding.ivUploadPhoto.isVisible = false
            } else {
                uploadSomethingPrint = it.data[0]
                binding.tvPrice.text = (binding.tvPrice.text.replace(Regex("KWD"), "").trim()
                    .toDouble() + 14.0).roundToInt().toString() + " KWD"
                binding.tvPriceWithoutDiscount.text =
                    (binding.tvPriceWithoutDiscount.text.replace(Regex("KWD"), "").trim()
                        .toDouble() + 14.0).roundToInt().toString() + " KWD"
                binding.tvPriceWithoutDiscount.makeStrikeThrough()
                binding.remove.isVisible = true
                Glide.with(this).load(it?.data[0]).into(binding.ivUploadPhoto)
                binding.tvUploadPhoto.isVisible = false
                binding.ivUploadPhoto.isVisible = true
            }
        }

        mViewModel.getToppingCategories.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            mViewModel.getToppings(
                SharedPreference.get(this).accessToken,
                it.data[0]?.id.toString()
            )
            toppingsCategoryList.clear()
            toppingsCategoryList.addAll(it.data)
            toppingCategoryAdapter?.toppingCategoryList = toppingsCategoryList
            toppingCategoryAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getToppings.observe(this) {
            if (it.data.isNullOrEmpty()) {
                toppingList.clear()
                toppingAdapter?.toppingList = toppingList
                toppingAdapter?.notifyDataSetChanged()
                return@observe
            }

            val updatedToppingList = it.data.map { freshTopping ->
                freshTopping?.copy(selected = toppingListString.contains(freshTopping.id))
            }

//            val updatedToppingList = it.data.map { newTopping ->
//                val isSelected = toppingList.any { it?.id == newTopping?.id && it?.selected == true }
//                newTopping?.copy(selected = isSelected)
//            }
            toppingList.clear()
            toppingList.addAll(updatedToppingList)

            toppingAdapter?.toppingList = toppingList
            toppingAdapter?.notifyDataSetChanged()
        }

        mViewModel.getColors.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            colorList.clear()
            colorList.addAll(it.data)
            if (!colorList.isNullOrEmpty() && selectedColorId.isNullOrEmpty()) {
                selectedColorId = colorList[0]?.id.toString()
            }
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
            if (selectedColorId.isNotEmpty()) {
                colorAdapter?.selectedPosition =
                    colorList.indexOf(colorList.find { it?.id == selectedColorId })
                colorAdapter?.notifyDataSetChanged()
            }
            colorAdapter?.notifyDataSetChanged()
        }

        mViewModel.getShapes.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            if (!it.data.isNullOrEmpty() && selectedShapeId.isNullOrEmpty()) {
                selectedShapeId = it.data[0]?.id.toString()
            }

            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
            shapeList.clear()
            shapeList.addAll(it.data)
            if (selectedShapeId.isNotEmpty()) {
                shapeAdapter?.selectedPosition =
                    shapeList.indexOf(shapeList.find { it?.id == selectedShapeId })
            }

            shapeAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getFlavours.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            flavourList.clear()
            flavourList.addAll(it.data)
            if (!it.data.isNullOrEmpty() && selectedFlavourId.isNullOrEmpty()) {
                selectedFlavourId = it.data[0]?.id.toString()
            }
            if (selectedFlavourId.isNotEmpty()) {
                flavourAdapter?.selectedPosition =
                    flavourList.indexOf(flavourList.find { it?.id == selectedFlavourId })
//                flavourAdapter?.notifyDataSetChanged()
            }
            flavourAdapter?.notifyDataSetChanged()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
            Log.d("TAG","getFlavours" )
        }

        mViewModel.combinationImage.observe(this) {

            Glide.with(this)
                .load(it.data?.imageUrl.toString())
                .placeholder(R.drawable.home_placeholder)
                .into(binding.cakeImage)

            combinationImage = it.data?.imageUrl.toString()
            binding.tvPrice.text = it.data?.combinedPrice?.roundToInt()
                ?.plus(if (uploadSomethingPrint.isNotEmpty()) 14 else 0).toString() + " KWD"
            binding.tvPriceWithoutDiscount.text = (it.data?.combinedPrice
                ?: 0.0).plus(discount.toDouble() + (if (uploadSomethingPrint.isNotEmpty()) 14 else 0))
                .roundToInt().toString() + " KWD"
            binding.tvPriceWithoutDiscount.makeStrikeThrough()

            binding.tvPrice.isVisible = true
            binding.tvPriceWithoutDiscount.isVisible = true
        }

        mViewModel.addToCartResponse.observe(this) {
            showToast(it.message.toString())
            startActivity(Intent(this, HomeActivity::class.java).putExtra("come", "cart"))
            finishAffinity()
        }

        mViewModel.updateToCartResponse.observe(this) {
            showToast(it.message.toString())
            startActivity(Intent(this, HomeActivity::class.java).putExtra("come", "cart"))
            finishAffinity()
        }

        mViewModel.progress.observe(this) {
            if (it) ProgressDialogUtils.getInstance().showProgress(this, false)
            else ProgressDialogUtils.getInstance().hideProgress()
        }

        mViewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
        mViewModel.errorCombinationImage.observe(this) {
            val errorMessage = showApiErrorToast(it, showToast = true)
            if (errorMessage.contains("No combination found for the given options", ignoreCase = true)) {

                when {
                    binding.rclShapeView.isVisible -> {
                        selectedShapeId = ""
                        shapeAdapter?.selectedPosition = -1
                        shapeAdapter?.notifyDataSetChanged()
                    }
                    binding.rclFlavourView.isVisible -> {
                        selectedFlavourId = ""
                        flavourAdapter?.selectedPosition = -1
                        flavourAdapter?.notifyDataSetChanged()
                    }
                    binding.rclColorView.isVisible -> {
                        selectedColorId = ""
                        colorAdapter?.selectedPosition = -1
                        colorAdapter?.notifyDataSetChanged()
                    }
                    binding.rclToppingView.isVisible -> {
                        toppingListString.clear()
                        toppingAdapter?.toppingList?.forEach { it?.selected = false }
                        toppingAdapter?.notifyDataSetChanged()
                    }
                }

                mViewModel.combinationImage(
                    SharedPreference.get(this).accessToken,
                    id = productId,
                    shape = selectedShapeId,
                    flavour = selectedFlavourId,
                    colour = selectedColorId,
                    toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
                )

            }
        }
    }


    private fun initShapeRecycler() {

        shapeAdapter = ShapeAdapter(this, shapeList, onItemClick = { position ->
            selectedShapeId = shapeList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
        })

        binding.rclShapeView.adapter = shapeAdapter

    }

    private fun initFlavourRecycler() {
        flavourAdapter = FlavourAdapter(this, flavourList, onItemClick = { position ->
            selectedFlavourId = flavourList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
        })
        binding.rclFlavourView.adapter = flavourAdapter

    }

    private fun initColorRecycler() {
        colorAdapter = ColorAdapter(this, colorList, onItemClick = { position ->
            selectedColorId = colorList[position]?.id.toString()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                id = productId,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
            )
        })
        binding.rclColorView.adapter = colorAdapter

    }

    private fun initToppingRecycler() {

        toppingAdapter = ToppingAdapter(this, toppingList, object : selectTop {
            override fun clickSelection(id: String) {

                if (toppingListString.contains(id)) {
                    toppingListString.remove(id)
//                    selectedToppingId = ""
                } else {
//                    selectedToppingId = id
                    toppingListString.add(id)
                }
                mViewModel.combinationImage(
                    SharedPreference.get(this@ProductCustomizationActivity).accessToken,
                    id = productId,
                    shape = selectedShapeId,
                    flavour = selectedFlavourId,
                    colour = selectedColorId,
//                    toppings = selectedToppingId
                    toppings = toppingListString.filter { it.isNotEmpty() }.joinToString(",")
                )
            }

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


    private fun sheetDialog() {
        imageSourceTypeDialog = BottomSheetDialog(this)
        val binding = LayoutChooseFileOptionBinding.inflate(layoutInflater)
        imageSourceTypeDialog.setContentView(binding.root)
        imageSourceTypeDialog.show()
        binding.mTakeFromDeviceGallery.setOnClickListener {
            launchGallery()
        }
        binding.mCaptureViaDevice.setOnClickListener {
            if (hasPermissionInManifest(Manifest.permission.CAMERA) && !isPermissionGranted(Manifest.permission.CAMERA)) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                launchCamera()
            }

        }
        binding.closeBottomSheet.setOnClickListener { imageSourceTypeDialog.dismiss() }
    }

    private fun launchCamera() {
        imageSourceTypeDialog.dismiss()
        cameraImageUri = createImageUri()
        cameraImageUri?.let {
            cameraLauncher.launch(cameraImageUri!!)
        }
    }

    private fun launchGallery() {
        imageSourceTypeDialog.dismiss()
        galleryLauncher.launch("image/*")

    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            lifecycleScope.launch {
                compressQualityIfNeedAndHitUploadFileApi(
                    cameraImageUri!!,
                    key = "images",
                    onSuccess = { filePart ->
                        filePart?.let {
                            mViewModel.uploadFileApi(sharedPreference.accessToken, filePart)
                        }
                        cameraImageUri = null
                    })
            }

        }
    }

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) {
            it?.let { uri ->

                lifecycleScope.launch {
                    compressQualityIfNeedAndHitUploadFileApi(
                        uri,
                        key = "images",
                        onSuccess = { filePart ->
                            filePart?.let {
                                mViewModel.uploadFileApi(sharedPreference.accessToken, filePart)
                            }
                        })
                }

            }


        }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) {
                imageSourceTypeDialog.dismiss()
                launchCamera()
            } else {
                showToast(getString(R.string.please_allow_camera_permission_to_capture_photos))

                if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                    return@registerForActivityResult
                }
                imageSourceTypeDialog.dismiss()
                openAppInfo()

            }
        }


}