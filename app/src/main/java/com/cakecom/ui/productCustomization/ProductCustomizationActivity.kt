package com.cakecom.ui.productCustomization

import ConstantsUtil
import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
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
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast
import com.cakecom.viewModels.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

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


    private var productId = ""

    private var totalPrice = ""
    private var come = ""
    private val CAMERA_REQUEST = 111
    private var updateItemId = ""
    private var quantity = 0
    private var uploadSomethingPrint =""

    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var imagePickerLauncher: ActivityResultLauncher<String>
    companion object{
        private var selectedShapeId = ""
        private var selectedFlavourId = ""
        private var selectedColorId = ""
        private var selectedToppingId = ""
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCustomizationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        }
        initViews()
        initShapeRecycler()
        initFlavourRecycler()
        initColorRecycler()
        initToppingCategoryRecycler()
        initToppingRecycler()

        initControl()
        observer()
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
    private fun initViews() {
        mViewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        come = intent.getStringExtra("come").toString()
        if (come == "update") {
            quantity = intent.getIntExtra("quantity", 0)
            updateItemId = intent.getStringExtra("updateItemId").toString()
            selectedColorId = intent.getStringExtra("selectedColorId").toString()
            if (intent.getStringExtra("printOnCake").toString()!="null") {
                uploadSomethingPrint = intent.getStringExtra("printOnCake").toString()
                binding.remove.isVisible=true
                Glide.with(this).load(uploadSomethingPrint).into(binding.ivUploadPhoto)
                binding.tvUploadPhoto.isVisible = false
                binding.ivUploadPhoto.isVisible = true
            }
            selectedShapeId = intent.getStringExtra("selectedShapeId").toString()
            binding.etWriteOnTheCake.setText( intent.getStringExtra("writeOnCake").toString())
            selectedFlavourId = intent.getStringExtra("selectedFlavourId").toString()
            binding.tvWroteOnCake.text = intent.getStringExtra("writeOnCake").toString()
            toppingListString.addAll(intent.getStringExtra("toppingListString")?.split(",")?: arrayListOf())


//            mViewModel.getById(
//                SharedPreference.get(this).accessToken,
//                intent.getStringExtra("productId").toString()
//            )
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = intent.getStringExtra("toppingListString").toString()
            )
        }


        mViewModel.getById(
            SharedPreference.get(this).accessToken,
            intent.getStringExtra("productId").toString()
        )

        mViewModel.getShapes(SharedPreference.get(this).accessToken)
        productId = intent.getStringExtra("productId").toString()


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
                    }
                    else{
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

        permissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    pickImageFromGallery()
                } else {
                    Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show()
                }
            }
        imagePickerLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) {imageUri ->

                imageUri?.let { uri ->

                    lifecycleScope.launch {
                        compressQualityIfNeedAndHitUploadFileApi(
                            uri,
                            key = "images",
                            onSuccess = { filePart ->
                                filePart?.let {
                                    mViewModel.uploadFileApi(SharedPreference.get(this@ProductCustomizationActivity).accessToken, filePart)
                                }
                            })
                    }

                }
//                    if (imageUri != null) {
//                        val requestBody =  getPath(imageUri)?.let { File(it) }?.asRequestBody("image/jpeg".toMediaTypeOrNull())
//                        val multipartBody = MultipartBody.Part.createFormData("images", getPath(imageUri)?.let { File(it) }?.name, requestBody!!)
//                        mViewModel.uploadFileApi(SharedPreference.get(this).accessToken,
//                            multipartBody)
//                    }
            }
    }
    val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->


            /* val imageUri: Uri? = result?.data?.data
             if (imageUri != null) {
                 val requestBody =  getPath(imageUri)?.let { File(it) }?.asRequestBody("image/jpeg".toMediaTypeOrNull())
                 val multipartBody = MultipartBody.Part.createFormData("images", getPath(imageUri)?.let { File(it) }?.name, requestBody!!)
                 mViewModel.uploadFileApi(SharedPreference.get(this).accessToken,
                     multipartBody)
             }*/
            if (result.resultCode == -1) {
                try {
                    val imageBitmap = result.data?.extras?.get("data") as Bitmap


                    var file = bitmapToFile(imageBitmap)
                    val requestBody =  file?.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    val multipartBody = MultipartBody.Part.createFormData("images", file?.name, requestBody!!)
                    mViewModel.uploadFileApi(SharedPreference.get(this).accessToken,
                        multipartBody)

                } catch (e: IOException) {
                    e.printStackTrace()
                }


            }
        }


    private fun bitmapToFile(bitmap: Bitmap): File {
        val filesDir = applicationContext.filesDir
        val imageFile = File(filesDir, "image.png")
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        imageFile.writeBytes(byteArray)
        return imageFile
    }

    private fun getPath(uri: Uri?): String? {
        val projection = arrayOf<String>(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri!!, projection, null, null, null) ?: return null
        val column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
        cursor.moveToFirst()
        val s = cursor.getString(column_index)
        cursor.close()
        return s
    }

    private fun initControl() {
        binding.remove.setOnClickListener {
            uploadSomethingPrint=""
            binding.ivUploadPhoto.setImageBitmap(null)
            binding.remove.isVisible=false
            binding.tvUploadPhoto.isVisible = false
            binding.ivUploadPhoto.isVisible = true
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
                    mViewModel.getFlavours(SharedPreference.get(this).accessToken)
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
                    mViewModel.getColors(SharedPreference.get(this).accessToken)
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
                    mViewModel.getToppingCategories(SharedPreference.get(this).accessToken)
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
                    }
                    else{
                        binding.btnNext.text = getString(R.string.add_to_cart)
                    }
                }
                else if (binding.writeAndPrintLabel.isChecked) {


                        if (come == "update") {
                            mViewModel.updateToCart(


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
                                ), id = updateItemId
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

    //var productImage = ""

    @SuppressLint("NotifyDataSetChanged", "SetTextI18n")
    private fun observer() {

        mViewModel.makeFavouriteResponse.observe(this) {
            mViewModel.getById(
                SharedPreference.get(this).accessToken,
                intent.getStringExtra("productId").toString()
            )

            if (binding.ivAddToWishList.tag == "unchecked"){
                showToast(getString(R.string.add_to_wishlist))
            }else{
                showToast(getString(R.string.remove_from_wishlist))
            }

        }

        mViewModel.getById.observe(this) {
            if (it.data?.product?.wishlisted == true) {
                binding.ivAddToWishList.tag = "checked"
                binding.ivAddToWishList.setImageResource(R.drawable.un_fav)
            } else {
                binding.ivAddToWishList.tag = "unchecked"
                binding.ivAddToWishList.setImageResource(R.drawable.heart)
            }

//            67443aabad431152c77fd053&flavour=67443b63ad431152c77fd09c&colour=67443c7bad431152c77fd136&toppings=


            totalPrice = it?.data?.product?.price.toString()
            binding.tvPrice.text = it?.data?.product?.discount.toString() + " KWD"  // it is discounted Price in discount key

            binding.tvPriceWithoutDiscount.text = it?.data?.product?.price.toString() + " KWD"
          //  binding.tvPriceWrite.text=
            binding.tvPriceWithoutDiscount.paintFlags =
                binding.tvPriceWithoutDiscount.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvTitle.text = it?.data?.product?.titleEn.toString()
            binding.tvCat.text = it?.data?.product?.type.toString()
            binding.ratingBar.rating = it.data?.product?.averageRating?.toFloat() ?: 0f

            Log.d("TAG", it.data?.product?.reviews.toString())
            Log.d("TAG", it.data?.product?.reviews?.size.toString())

            binding.tvReviews.text = (it.data?.product?.reviews?.size ?: 0).toString() + " Reviews"

            if (it.data?.product?.images.isNullOrEmpty()) return@observe
        }

        mViewModel.uploadFileResponse.observe(this) {
            if (it.data.isNullOrEmpty()) {
                binding.tvUploadPhoto.isVisible = true
                binding.ivUploadPhoto.isVisible = false
            } else {
                uploadSomethingPrint=it.data[0]
                binding.remove.isVisible=true
                Glide.with(this).load(it?.data[0].toString()).into(binding.ivUploadPhoto)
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
            if (!colorList.isNullOrEmpty() && selectedColorId.isNullOrEmpty()) {
                selectedColorId = colorList[0]?.id.toString()
            }
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
            if (selectedColorId.isNotEmpty()){
                colorAdapter?.selectedPosition=colorList.indexOf(colorList.find { it?.id==selectedColorId })
                colorAdapter?.notifyDataSetChanged()
            }
            colorAdapter?.notifyDataSetChanged()
        }

        mViewModel.getShapes.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            if (!it.data.isNullOrEmpty()&& selectedShapeId.isNullOrEmpty()) {
                selectedShapeId = it.data[0]?.id.toString()
            }

            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
            shapeList.clear()
            shapeList.addAll(it.data)
            if (selectedShapeId.isNotEmpty()){
                shapeAdapter?.selectedPosition=shapeList.indexOf(shapeList.find { it?.id==selectedShapeId })
            }

            shapeAdapter?.notifyItemRangeChanged(0, it.data.size)
        }

        mViewModel.getFlavours.observe(this) {
            if (it.data.isNullOrEmpty()) return@observe
            flavourList.clear()
            flavourList.addAll(it.data)
            if (!it.data.isNullOrEmpty()&&selectedFlavourId.isNullOrEmpty()) {
                selectedFlavourId = it.data[0]?.id.toString()
            }
            if (selectedFlavourId.isNotEmpty()){
                flavourAdapter?.selectedPosition=flavourList.indexOf(flavourList.find { it?.id==selectedFlavourId })
                flavourAdapter?.notifyDataSetChanged()
            }
            flavourAdapter?.notifyDataSetChanged()
            mViewModel.combinationImage(
                SharedPreference.get(this).accessToken,
                shape = selectedShapeId,
                flavour = selectedFlavourId,
                colour = selectedColorId,
                toppings = selectedToppingId
            )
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
        if (toppingListString.isNotEmpty()){
            toppingListString.forEach {data->
                if (toppingList.map { it?.id }.contains(data)){
                    toppingList.find { it?.id==data }?.selected=true
                }
            }
        }
        toppingAdapter = ToppingAdapter(this, toppingList,object :selectTop{
            override fun clickSelection(id: String) {

                if (toppingListString.contains(id)){
                    toppingListString.remove(id)
                    selectedToppingId = ""
                }
                else{
                    selectedToppingId = id
                    toppingListString.add(id)
                }
                mViewModel.combinationImage(
                    SharedPreference.get(this@ProductCustomizationActivity).accessToken,
                    shape = selectedShapeId,
                    flavour = selectedFlavourId,
                    colour = selectedColorId,
                    toppings = selectedToppingId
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

    private fun pickImageFromGallery() {
//        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
//        val galleryIntent = Intent(Intent.ACTION_GET_CONTENT)
//        galleryIntent.type = "image/*"
        imagePickerLauncher.launch("image/*")
    }

    private fun requestGalleryPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        permissionLauncher.launch(permission)
    }
    private fun checkPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED)
        } else {
            return (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED  || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED)
        }
    }
    private fun requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
                ),
                111
            )
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                111
            )
        }
    }

    private fun sheetDialog() {
        val dialog = BottomSheetDialog(this)
        val binding = LayoutChooseFileOptionBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.show()
        binding.mTakeFromDeviceGallery.setOnClickListener {
            if (!checkPermissions()) {
                requestPermissions()
            } else {
                openGallery()
                dialog.dismiss()
            }
        }
        binding.mCaptureViaDevice.setOnClickListener {
            if (!checkPermissions()) {
                requestPermissions()
            } else {
                openCamera()
                dialog.dismiss()
            }

        }
        binding.closeBottomSheet.setOnClickListener { dialog.dismiss() }
    }
    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(cameraIntent)
    }
    private fun openGallery() {
//        val galleryIntent = Intent(Intent.ACTION_PICK)
//        galleryIntent.type = "image/*"
//        imagePickerLauncher.launch(galleryIntent)
//        val galleryIntent = Intent(Intent.ACTION_GET_CONTENT)
//        galleryIntent.type = "image/*"
        imagePickerLauncher.launch("image/*")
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