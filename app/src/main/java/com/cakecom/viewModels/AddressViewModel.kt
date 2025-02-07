package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.response.CreateAddressRequest
import com.cakecom.response.CreateAddressResponse
import com.cakecom.response.GetAddressByIdResponse
import com.cakecom.response.GetAllAddressResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class AddressViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()

    //create Address
    var createAddressResponse = MutableLiveData<CreateAddressResponse>()
    fun createAddress(accessToken: String, request: CreateAddressRequest) {
        disposable = api.createAddress(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                createAddressResponse.value = it
            },
                {
                    error.value = it
                })
    }

    fun updateAddress(url: String, accessToken: String, request: CreateAddressRequest) {
        disposable = api.updateAddress(url,accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                createAddressResponse.value = it
            },
                {
                    error.value = it
                })
    }

    var deleteAddressApiResponse = MutableLiveData<CreateAddressResponse>()


    fun deleteAddressApi(accessToken: String, id :String) {
        disposable = api.deleteAddressApi(accessToken, id)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                deleteAddressApiResponse.value = it
            },
                {
                    error.value = it
                })
    }

    //get All Address
    var getAllAddressResponse = MutableLiveData<GetAllAddressResponse>()
    fun getAllAddress(accessToken: String) {
        disposable = api.getAllAddress(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getAllAddressResponse.value = it
            },
                {
                    error.value = it
                })
    }

    //get Address By ID
    var getAddressByIdResponse = MutableLiveData<GetAddressByIdResponse>()
    fun getAddressById(url: String, accessToken: String) {
        disposable = api.getAddressById(url, accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getAddressByIdResponse.value = it
            },
                {
                    error.value = it
                })
    }
}