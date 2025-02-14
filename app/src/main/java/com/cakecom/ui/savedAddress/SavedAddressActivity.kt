package com.cakecom.ui.savedAddress

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.ActivitySavedAddressBinding
import com.cakecom.ui.LocationActivity
import com.cakecom.ui.adapters.AddAddressAdapter
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.onClickItem
import com.cakecom.ui.changeRecipientLocation.ChangeRecipientLocationActivity
import com.cakecom.ui.changeRecipientLocation.UpdateAddressActivity
import com.cakecom.utils.showToast
import com.cakecom.viewModels.AddressViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class SavedAddressActivity : BaseActivity() {
    lateinit var viewModel: AddressViewModel
    lateinit var binding: ActivitySavedAddressBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        viewModel = ViewModelProvider(this)[AddressViewModel::class.java]
    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener { finish() }
        binding.btnAddAddress.setOnClickListener {
//            var intent = Intent(this, LocationActivity::class.java)
//            intent.putExtra("come", "addAddress")
//            startActivityForResult(intent, 110)

            startActivity(Intent(this, LocationActivity::class.java).apply {
                putExtra("comeFrom", "savedAddress")
            })


        }


    }

    override fun onResume() {
        super.onResume()
        viewModel.getAllAddress(sharedPreference.accessToken)
    }

    fun observer() {


        viewModel.deleteAddressApiResponse.observe(this){
            showToast(it.message.toString())
            viewModel.getAllAddress(sharedPreference.accessToken)
        }

        viewModel.getAllAddressResponse.observe(this) {

            binding.tvNoDataFound.isVisible = it.data.isNullOrEmpty()

            binding.rvSavedAddress.adapter =
                AddAddressAdapter(this, it.data, object : onClickItem {

                    override fun selectaddress(position: Int, where: String, item: Int) {
                        when (where) {
                            "edit" -> {
                                var intent = Intent(
                                    this@SavedAddressActivity,
                                    UpdateAddressActivity::class.java
                                ).putExtra("come", "edit")
                                    .putExtra("id", it.data?.get(position)?._id)
                                startActivityForResult(intent, 111)
                            }

                            "delete" -> {
                                viewModel.deleteAddressApi(sharedPreference.accessToken, it.data?.get(position)?._id ?: "")
                            }

                            "main" -> {


                                if(intent.hasExtra("comeFromSettings")){
                                    return
                                }

                                if (intent.hasExtra("comeForSelectAddressForHome")){

                                    val address =
                                        it.data?.get(position)?.houseNo + ", " + it.data?.get(position)?.street + ", " + it?.data?.get(
                                            position
                                        )?.area

                                    val intent = Intent().apply {
                                        putExtra("fullAddress", address)
                                        putExtra("latitude", it.data?.get(position)?.latitude.toString())
                                        putExtra("longitude", it.data?.get(position)?.longitude.toString())
                                    }

                                    setResult(Activity.RESULT_OK, intent)
                                }else {


                                    val intent = Intent()
                                    val phone =
                                        it.data?.get(position)?.countryCode + " " + it?.data?.get(
                                            position
                                        )?.mobileNumber
                                    val address =
                                        it.data?.get(position)?.houseNo + ", " + it.data?.get(position)?.street + ", " + it?.data?.get(
                                            position
                                        )?.area
                                    intent.putExtra("name", it.data?.get(position)?.recipientName)
                                    intent.putExtra("phone", phone)
                                    intent.putExtra("address", address)
                                    intent.putExtra("addressId",   it.data?.get(position)?._id.toString())
                                    intent.putExtra("lat",   it.data?.get(position)?.latitude.toString())
                                    intent.putExtra("lng",   it.data?.get(position)?.longitude.toString())

                                    setResult(110, intent)
                                }

                                finish()
                            }

                            else -> {
                                val intent = Intent()
                                val phone =
                                    it.data?.get(position)?.countryCode + " " + it?.data?.get(
                                        position
                                    )?.mobileNumber
                                val address =
                                    it.data?.get(position)?.houseNo + ", " + it.data?.get(position)?.street + ", " + it?.data?.get(
                                        position
                                    )?.area
                                intent.putExtra("name", it.data?.get(position)?.recipientName)
                                intent.putExtra("phone", phone)
                                intent.putExtra("address", address)
                                setResult(110, intent)
                                finish()
                            }

                        }

                    }
                })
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 110) {
            if (data?.getStringExtra("come") == "addAddress") {
                val mIntent = Intent().apply {
                    putExtra("come", "addAddress")
                }
                setResult(110, mIntent)
                finish()
            }
        }
        if (requestCode == 111) {
           // viewModel.getAllAddress(sharedPreference.accessToken)
        }
    }
}