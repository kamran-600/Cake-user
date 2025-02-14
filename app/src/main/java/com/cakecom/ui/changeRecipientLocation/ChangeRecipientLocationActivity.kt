package com.cakecom.ui.changeRecipientLocation

import ConstantsUtil
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityChangeRecipientLocationBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.response.CreateAddressRequest
import com.cakecom.response.RequestCalculateCharge
import com.cakecom.ui.DestinationLatLng
import com.cakecom.ui.SharedMapFragment
import com.cakecom.ui.savedAddress.AutocompleActivity
import com.cakecom.ui.savedAddress.SavedAddressActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.viewModels.AddressViewModel
import com.google.android.gms.maps.model.LatLng
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class ChangeRecipientLocationActivity : BaseActivity() {
    private var latitude=DestinationLatLng.currentLat
    private var longitude=DestinationLatLng.currentLng
    lateinit var binding: ActivityChangeRecipientLocationBinding
    lateinit var viewModel: AddressViewModel
    var type = 1
    var come = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeRecipientLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()

        if (intent.getStringExtra("comeFrom")== "savedAddress"){
            binding.checkSaveThisAddress.isChecked = true
            binding.checkSaveThisAddress.isVisible = false
            binding.mapFragment.isVisible = false
            binding.btnSelectDropAddress.isVisible = false
            binding.tvSelectFromSavedAddress.isVisible = false
            binding.tvSelectYourLocation.text = getString(R.string.personal_details)
            binding.tvRecipient.text = getString(R.string.location_details)
            latitude = intent.getDoubleExtra("latitude",0.0 )
            longitude = intent.getDoubleExtra("longitude", 0.0)

        }
    }

    override fun initView() {
        viewModel = ViewModelProvider(this)[AddressViewModel::class.java]
        //binding.rvSavedAddress.adapter = AddAddressAdapter(this)
        supportFragmentManager
            .beginTransaction()
            .replace(com.cakecom.R.id.mapFragment, SharedMapFragment(this),"map")
            .commit()


    }

    override fun initControl() {

        binding.btnSelectDropAddress.setOnClickListener {
            val intent =  Intent(this, AutocompleActivity::class.java)
            resultLauncher.launch(intent)
        }
        binding.tvSelectFromSavedAddress.setOnClickListener {
            var intent = Intent(this, SavedAddressActivity::class.java)
            startActivityForResult(intent, 110)

        }
        binding.btnHouse.setOnClickListener {
            type = 1
            updateButtonStyles(binding.btnHouse)

        }
        binding.btnApartment.setOnClickListener {
            type = 2
            updateButtonStyles(binding.btnApartment)

        }
        binding.btnOffice.setOnClickListener {
            type = 3
            updateButtonStyles(binding.btnOffice)
        }
        binding.btnConfirm.setOnClickListener {
            if (validation()) {
                viewModel.createAddress(
                    accessToken = sharedPreference.accessToken, request = CreateAddressRequest(
                        additionalInfo = binding.etAdditionalDirection.text.toString(),
                        area = binding.etArea.text.toString(),
                        houseNo = binding.etFlatNumber.text.toString(),
                        countryCode = binding.etCode.selectedCountryCodeWithPlus,
                        lat = latitude,
                        long = longitude,
                        mobileNumber = binding.etAcMobileNumber.text.toString().trim(),
                        recipientName = binding.etRecipientName.text.toString().trim(),
                        residenceNumber = binding.etAcMobileNumber.text.toString().trim(),
                        save = binding.checkSaveThisAddress.isChecked,
                        street = binding.etStreet.text.toString(),
                        type = type
                    )
                )
            } else checkInternet()

        }
        binding.mBackButton.setOnClickListener { finish() }

    }
    var resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == 111) {
            // There are no request codes
            val data: Intent? = result.data

               latitude=data?.getStringExtra("lat")?.toDouble()?:0.0
               longitude=data?.getStringExtra("lng")?.toDouble()?:0.0
               binding.btnSelectDropAddress.text=data?.getStringExtra("name")?.toString()
            val fragment=supportFragmentManager.findFragmentByTag("map")
            if (fragment is SharedMapFragment){
                fragment.removePoly(LatLng(latitude,longitude))
                fragment.drawRoute(LatLng(latitude,longitude),LatLng(DestinationLatLng.DestinationLat,DestinationLatLng.DestinationLng))
            }


        }
    }


    fun observer() {
        viewModel.createAddressResponse.observe(this) {

            if (intent.getStringExtra("comeFrom") == "savedAddress"){
                showToast(getString(R.string.new_address_added))
                finish()
                return@observe
            }

            if (come == "addAddress") {
                addAddressSuccessful()
            } else {
                val intent = Intent()
                val phone = it.data?.countryCode + " " + it?.data?.mobileNumber
                val address = it.data?.houseNo + ", " + it.data?.street + ", " + it?.data?.area
                intent.putExtra("name", it.data?.recipientName)
                intent.putExtra("phone", phone)
                intent.putExtra("addressId", it.data?._id.toString())
                intent.putExtra("address", address)
                intent.putExtra("lat", it.data?.latitude.toString())
                intent.putExtra("lng", it.data?.longitude.toString())
                setResult(110, intent)
                finish()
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

    private fun updateButtonStyles(selectedButton: TextView) {
        // Reset styles for all buttons
        val buttons = listOf(binding.btnHouse, binding.btnApartment, binding.btnOffice)
        buttons.forEach { button ->
            button.setTextColor(this.getColor(R.color.black))
            button.setBackgroundResource(R.drawable.bg_round_white_border_ea)
        }

        // Set styles for the selected button
        selectedButton.setTextColor(this.getColor(R.color.red))
        selectedButton.setBackgroundResource(R.drawable.bg_round_pink_red)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 110) {
            come = data?.getStringExtra("come").toString()
            if (data?.getStringExtra("come") == "addAddress") {
                binding.checkSaveThisAddress.isChecked = true
                binding.mapFragment.isVisible = false
                binding.btnSelectDropAddress.isVisible = false
                binding.tvSelectFromSavedAddress.isVisible = false
                binding.checkSaveThisAddress.isVisible = false
                binding.tvSelectYourLocation.text = getString(R.string.personal_details)
                binding.tvRecipient.text = getString(R.string.location_details)
            } else {
                var intent = Intent()
                intent.putExtra("name", data?.getStringExtra("name"))
                intent.putExtra("phone", data?.getStringExtra("phone"))
                intent.putExtra("address", data?.getStringExtra("address"))
                intent.putExtra("addressId", data?.getStringExtra("addressId"))
                intent.putExtra("lat", data?.getStringExtra("lat"))
                intent.putExtra("lng", data?.getStringExtra("lng"))
                setResult(110, intent)
                finish()
            }
        }
    }

    fun validation(): Boolean {
        if (binding.etRecipientName.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_recipient_name))
            return false
        } else if (binding.etAcMobileNumber.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_phone_number))
            return false
        } else if (binding.etAcMobileNumber.text?.length!! < 7) {
            showToast(getString(R.string.mobile_number_should_be_of_minimum_7_digits_long))
            return false
        } else if (binding.etFlatNumber.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_flat_number))
            return false
        } else if (binding.etStreet.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_street))
            return false
        } else if (binding.etArea.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_area))
            return false
        }
        return true

    }

    fun addAddressSuccessful() {
        val dialogBuilder = AlertDialog.Builder(this)
        var popBinding: PopupLayoutBinding =
            PopupLayoutBinding.inflate(layoutInflater)
        dialogBuilder.setView(popBinding.root)
        dialogBuilder.setCancelable(false)
        // Create and show the AlertDialog
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
        // Customize the AlertDialog's background
        popBinding.tvPermissionHeading.text = getString(R.string.new_address_added)
        popBinding.tvArabic.isVisible = false
        popBinding.popupImageView.setImageDrawable(this.getDrawable(R.drawable.success))
        Handler().postDelayed(Runnable {
            alertDialog.dismiss()
            var intent = Intent(this, SavedAddressActivity::class.java)
            startActivityForResult(intent, 110)
        }, 2000)

    }


}