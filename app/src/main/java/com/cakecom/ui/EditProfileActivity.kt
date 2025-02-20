package com.cakecom.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityEditProfileBinding
import com.cakecom.databinding.ImagechooserdailogBinding
import com.cakecom.request.UpdateProfileRequest
import com.cakecom.utils.compressQualityIfNeedAndHitUploadFileApi
import com.cakecom.utils.createImageUri
import com.cakecom.utils.hasPermissionInManifest
import com.cakecom.utils.isPermissionGranted
import com.cakecom.utils.openAppInfo
import com.cakecom.utils.openKeyboard
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import kotlinx.coroutines.launch

class EditProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel by viewModels<M5ViewModal>()

    private lateinit var imageSourceTypeDialog: AlertDialog
    private var cameraImageUri: Uri? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }


    override fun initView() {
        Glide.with(this).load(sharedPreference.profileImage).placeholder(R.drawable.profile_r)
            .into(binding.profileImage)
        binding.name.text = sharedPreference.firstName + " " + sharedPreference.lastName
        binding.phoneNumber.text = if (sharedPreference.countryCode.isNotEmpty()) {
            sharedPreference.countryCode + "-" + sharedPreference.phoneNo
        } else sharedPreference.phoneNo
        binding.emailAddress.setText(sharedPreference.email)

        viewModel.getProfileApi(sharedPreference.accessToken)



        binding.editPhoneNo.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java).apply {
                putExtra("forUpdatePhoneNo", true)
            })
        }


        binding.editEmail.setOnClickListener {
            binding.emailAddress.isEnabled = true
            binding.emailAddress.openKeyboard()
            binding.emailAddress.setSelection(binding.emailAddress.text.toString().length)
        }

        binding.emailAddress.setOnEditorActionListener { _, _, _ ->
            if (validateEmail()) {
                viewModel.updateProfileApi(
                    sharedPreference.accessToken,
                    request = UpdateProfileRequest(
                        email = binding.emailAddress.text.toString().trim()
                    )
                )
                binding.emailAddress.clearFocus()
                true
            } else false
        }



        binding.profileImage.setOnClickListener {
            selectImageGalleryDialog(this)
        }
    }

    private fun validateEmail(): Boolean {
        when {
            binding.emailAddress.text.isNullOrBlank() -> {
                showToast(getString(R.string.please_enter_email))
            }

            Patterns.EMAIL_ADDRESS.matcher(binding.emailAddress.text.toString().trim()).matches()
                .not() -> {
                showToast(getString(R.string.please_enter_valid_email))
            }

            else -> {
                return true
            }
        }
        return false
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {

        viewModel.getProfileApiResponse.observe(this) {

            Glide.with(this).load(it.data?.profileImg).placeholder(R.drawable.profile_r)
                .into(binding.profileImage)
            binding.name.text = it.data?.firstName + " " + it.data?.lastName
            binding.phoneNumber.text = if (it.data?.countryCode.isNullOrEmpty().not()) {
                it.data?.countryCode + "-" + it.data?.phoneNumber
            } else it.data?.phoneNumber
            binding.emailAddress.setText(it.data?.email)

            sharedPreference.notification = it.data?.notification == true
            sharedPreference.countryCode = it.data?.countryCode ?: ""
            sharedPreference.firstName = it.data?.firstName ?: ""
            sharedPreference.lastName = it.data?.lastName ?: ""
            sharedPreference.email = it.data?.email ?: ""
            sharedPreference.profileImage = it.data?.profileImg ?: ""

        }

        viewModel.updateProfileApiResponse.observe(this) {

            if (sharedPreference.email != it.data?.email ){
                showToast(getString(R.string.email_updated_successfully))
            }
            else if(sharedPreference.profileImage != it.data?.profileImg ){
                showToast(getString(R.string.profile_image_updated_successfully))
            }else{
                showToast(getString(R.string.profile_updated_successfully))
            }


            Glide.with(this).load(it.data?.profileImg)
                .into(binding.profileImage)
            binding.name.text = it.data?.firstName + " " + it.data?.lastName
            binding.phoneNumber.text = if (it.data?.countryCode.isNullOrEmpty().not()) {
                it.data?.countryCode + "-" + it.data?.phoneNumber
            } else it.data?.phoneNumber
            binding.emailAddress.setText(it.data?.email)

            sharedPreference.countryCode = it.data?.countryCode ?: ""
            sharedPreference.firstName = it.data?.firstName ?: ""
            sharedPreference.lastName = it.data?.lastName ?: ""
            sharedPreference.email = it.data?.email ?: ""
            sharedPreference.profileImage = it.data?.profileImg ?: ""

            binding.emailAddress.isEnabled = false

        }


        viewModel.uploadFileResponse.observe(this){

            if (it.data.isNullOrEmpty().not()) {
                val image = it.data?.get(0) ?: ""

                Glide.with(this).load(image)
                    .into(binding.profileImage)

                viewModel.updateProfileApi(
                    sharedPreference.accessToken,
                    request = UpdateProfileRequest(
                        profileImg = image
                    ),
                )
            }
        }

        viewModel.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }

        viewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }


    private fun selectImageGalleryDialog(context: Context) {
        val binding = ImagechooserdailogBinding.inflate(LayoutInflater.from(context))
        imageSourceTypeDialog = MaterialAlertDialogBuilder(context).setView(binding.root).create()
        imageSourceTypeDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        imageSourceTypeDialog.setCancelable(true)
        imageSourceTypeDialog.show()
        binding.llCamera.setOnClickListener {
            if (hasPermissionInManifest(Manifest.permission.CAMERA) && !isPermissionGranted(Manifest.permission.CAMERA)) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                launchCamera()
            }
        }
        binding.llGallery.setOnClickListener {
            launchGallery()
        }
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
                            viewModel.uploadFileApi(sharedPreference.accessToken, filePart)
                        }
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
                                viewModel.uploadFileApi(sharedPreference.accessToken, filePart)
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