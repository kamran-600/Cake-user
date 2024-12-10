package com.cakecom.ui.productCustomization

import ConstantsUtil
import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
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
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityProductCustomizationBinding
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.ColourResponse
import com.cakecom.response.FlavoursResponse
import com.cakecom.response.ShapesResponse
import com.cakecom.response.ToppingsCategoryResponse
import com.cakecom.response.ToppingsResponse
import com.cakecom.response.UpdateToCartRequest
import com.cakecom.ui.HomeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast
import com.cakecom.viewModels.ProductViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import java.io.File
import java.io.FileOutputStream

class ProductCustomizationActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityProductCustomizationBinding

    private lateinit var mViewModel: ProductViewModel
    private var shapeList = ArrayList<ShapesResponse.Data?>()
    private var flavourList = ArrayList<FlavoursResponse.Data?>()
    private var colorList = ArrayList<ColourResponse.Data?>()
    private var toppingList = ArrayList<ToppingsResponse.Data?>()
    private var toppingListString = ArrayList<String>()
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
    private var productId = ""

    private var totalPrice = ""
    private var come = ""
    private var updateItemId = ""
    private var quantity = 0
    private var uploadSomethingPrint =
        "https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/User/1733484130556_WhatsApp_Image_2024-03-19_at_10.23.35_PM_1-resized_1_100.jpg"

    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>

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

    @SuppressLint("SetTextI18n")
    private fun initViews() {
        mViewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        come = intent.getStringExtra("come").toString()
        if (come == "update") {
            quantity = intent.getIntExtra("quantity", 0)
            updateItemId = intent.getStringExtra("updateItemId").toString()
            selectedColorId = intent.getStringExtra("selectedColorId").toString()
            selectedFlavourId = intent.getStringExtra("selectedFlavourId").toString()
            selectedShapeId = intent.getStringExtra("selectedShapeId").toString()
            binding.tvWroteOnCake.text = intent.getStringExtra("writeOnCake").toString()
            toppingListString.add(intent.getStringExtra("toppingListString").toString())
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = intent.getStringExtra("toppingListString").toString()
            )
        }

        mViewModel.getShapes(SharedPreference.get(this).accessToken)
        productId = intent.getStringExtra("productId").toString()
        mViewModel.getById(
            SharedPreference.get(this).accessToken,
            intent.getStringExtra("productId").toString()
        )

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
                    binding.btnNext.text = "Next"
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
                    binding.btnNext.text = "Next"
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
                    binding.btnNext.text = "Next"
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
                    binding.btnNext.text = "Next"
                }

                R.id.writeAndPrintLabel -> {
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = true
                    binding.tvWroteOnCake.isVisible = !binding.tvWroteOnCake.text.isNullOrEmpty()
                    binding.btnNext.text = "Add to Cart"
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

        permissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    pickImageFromGallery()
                } else {
                    Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
                }
            }

        imagePickerLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val imageUri: Uri? = result.data?.data
                    imageUri?.let { uri ->
                        val tempFile = createTempFileFromUri(uri)
                        tempFile?.let {
                            // showToast("Under Development")
                            mViewModel.uploadFileApi(
                                SharedPreference.get(this).accessToken,
                                it
                            )
                        }
                    }
                }
            }
    }

    private fun initControl() {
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
            }

            R.id.tvUploadPhoto -> {
                requestGalleryPermission()
            }

            R.id.ivUploadPhoto -> {
                requestGalleryPermission()
            }

            R.id.btnNext -> {
                if (binding.shapeLabel.isChecked) {
                    toppingListString.clear()
                    binding.flavourLabel.isChecked = true
                    mViewModel.getFlavours(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = true
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = "Next"
                } else if (binding.flavourLabel.isChecked) {
                    toppingListString.clear()
                    binding.colorLabel.isChecked = true
                    mViewModel.getColors(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = true
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = "Next"
                } else if (binding.colorLabel.isChecked) {
                    toppingListString.clear()
                    binding.toppingsLabel.isChecked = true
                    mViewModel.getToppingCategories(SharedPreference.get(this).accessToken)
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = true
                    binding.rclToppingCategoryView.isVisible = true
                    binding.clWriteAndPrint.isVisible = false
                    binding.btnNext.text = "Next"
                } else if (binding.toppingsLabel.isChecked) {
                    toppingListString.clear()
                    binding.writeAndPrintLabel.isChecked = true
                    binding.rclShapeView.isVisible = false
                    binding.rclColorView.isVisible = false
                    binding.rclFlavourView.isVisible = false
                    binding.rclToppingView.isVisible = false
                    binding.rclToppingCategoryView.isVisible = false
                    binding.clWriteAndPrint.isVisible = true
                    binding.btnNext.text = "Add to Cart"
                } else if (binding.writeAndPrintLabel.isChecked) {
                    toppingListString.add(selectedToppingId)
                    if (binding.etWriteOnTheCake.text.toString().isEmpty())
                        showToast("Please write something on the cake")
                    else if (uploadSomethingPrint.isEmpty())
                        showToast("Please upload something to print")
                    else if (binding.etWriteAdditional.text.toString().isEmpty())
                        showToast("Please write something additional")
                    else {
                        if (come == "update") {
                            mViewModel.updateToCart(
                                url = ConstantsUtil.urlBase + ConstantsUtil.updateToCart + updateItemId,
                                accessToken = SharedPreference.get(this).accessToken,
                                request = UpdateToCartRequest(
                                    colour = selectedColorId,
                                    flavour = selectedFlavourId,
                                    message = binding.etWriteAdditional.text.toString().trim(),
                                    printOnCake = uploadSomethingPrint,
                                    productId = productId,
                                    shape = selectedShapeId,
                                    toppings = toppingListString,
                                    writeOnCake = binding.etWriteOnTheCake.text.toString().trim(),
                                    quantity = quantity
                                )
                            )
                        } else
                            mViewModel.addToCart(
                                accessToken = SharedPreference.get(this).accessToken,
                                request = AddToCartRequest(
                                    colour = selectedColorId,
                                    flavour = selectedFlavourId,
                                    message = binding.etWriteAdditional.text.toString().trim(),
                                    printOnCake = uploadSomethingPrint,
                                    productId = productId,
                                    shape = selectedShapeId,
                                    toppings = toppingListString,
                                    writeOnCake = binding.etWriteOnTheCake.text.toString().trim(),
                                )
                            )
                    }
                }
            }
        }
    }

    //var productImage = ""

    @SuppressLint("NotifyDataSetChanged", "SetTextI18n")
    private fun observer() {
        mViewModel.getById.observe(this) {
            totalPrice = it?.data?.product?.price.toString()
            binding.tvPrice.text = it?.data?.product?.discount.toString() + " KWD"
            binding.tvPriceWithoutDiscount.text = it?.data?.product?.price.toString() + " KWD"
            binding.tvPriceWithoutDiscount.paintFlags =
                binding.tvPriceWithoutDiscount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvTitle.text = it?.data?.product?.titleEn.toString()
            binding.tvCat.text = it?.data?.product?.type.toString()
            binding.ratingBar.rating = it.data?.product?.averageRating ?: 0f
            binding.tvReviews.text = (it.data?.product?.ratings?.size ?: 0).toString() + " Reviews"

            if (it.data?.product?.images.isNullOrEmpty()) return@observe
            //productImage = it?.data?.product?.images?.get(0).toString()
            //Glide.with(this).load(it?.data?.product?.images?.get(0)).into(binding.cakeImage)
        }

        mViewModel.uploadFileResponse.observe(this) {
            if (it.files.isNullOrEmpty()) {
                binding.tvUploadPhoto.isVisible = true
                binding.ivUploadPhoto.isVisible = false
            } else {
                Glide.with(this).load(it?.files[0].toString()).into(binding.ivUploadPhoto)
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

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun requestGalleryPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        permissionLauncher.launch(permission)
    }

    private fun createTempFileFromUri(uri: Uri): File? {
        return try {
            // Get a valid file name or default to "temp_image"
            val fileName = getFileName(uri)?.replace(Regex("[^a-zA-Z0-9._-]"), "_") ?: "temp_image"

            // Force the .jpg extension
            val tempFile = File.createTempFile(fileName.substringBeforeLast('.'), ".jpg", cacheDir)

            // Copy the content from the URI to the temp file
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)

                }
                binding.ivUploadPhoto.isVisible = true
                Glide.with(this).load(tempFile).into(binding.ivUploadPhoto)
                Log.d("Image", "createTempFileFromUri:$tempFile ")
            }
            tempFile


        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getFileName(uri: Uri): String? {
        return try {
            var name: String? = null
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        name = cursor.getString(nameIndex)
                    }
                }
            }
            name
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}