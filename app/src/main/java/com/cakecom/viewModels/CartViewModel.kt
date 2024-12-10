package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.response.DeleteCartItemById
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.response.GetPromoCodeList
import com.cakecom.response.ResponseGroupByCategory
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class CartViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()

    //create Address
    var GetAllCartAItemResponse = MutableLiveData<GetAllCartAItemResponse>()
    fun getAllCartItems(accessToken: String) {
        disposable = api.getAllCartItems(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                GetAllCartAItemResponse.value = it
            },
                {
                    error.value = it
                })

    }

    //Group By Category Data
    val responseGroupByCategory = MutableLiveData<ResponseGroupByCategory>()
    fun groupByCategory(addons: String, accesstoken: String) {
        disposable = api.groupByCategory(addons = addons, accesstoken = accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseGroupByCategory.value = it
            },
                {
                    error.value = it
                })
    }

    //Delete Item From Cart
    val responseDeleteToCartID = MutableLiveData<DeleteCartItemById>()
    fun deleteToCartID(url: String, accesstoken: String) {
        disposable = api.deleteToCartID(url, accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseDeleteToCartID.value = it
            },
                {
                    error.value = it
                })
    }

    //GET Promocode
    val responseGetPromoCode = MutableLiveData<GetPromoCodeList>()
    fun getPromoCode(accesstoken: String) {
        disposable = api.getPromoCode(accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseGetPromoCode.value = it
            },
                {
                    error.value = it
                })
    }
}