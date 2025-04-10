package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.DeleteMultipleCartItemsRequest
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.AddToCartResponse
import com.cakecom.response.DeleteCartItemById
import com.cakecom.response.GeneralResponse
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.response.GetPromoCodeList
import com.cakecom.response.MessageModel
import com.cakecom.response.RequestCalculateCharge
import com.cakecom.response.RequestDeliveryCharge
import com.cakecom.response.RequestPlaceOrder
import com.cakecom.response.ResponseAddOn
import com.cakecom.response.ResponseCalculateDelivery
import com.cakecom.response.ResponseCategoryByType
import com.cakecom.response.ResponseDeliveryCharge
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.response.ResponseLoyalty
import com.cakecom.response.ResponseOrderPlace
import com.cakecom.response.UpdateToCartRequest
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class CartViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()
    var responseAddon = MutableLiveData<ResponseAddOn>()

    //create Address
    var GetAllCartAItemResponse = MutableLiveData<GetAllCartAItemResponse>()
    var responsePlaceOrder = MutableLiveData<ResponseOrderPlace>()
    var responseCategoryByType=MutableLiveData<ResponseCategoryByType>()
    var responseGetDeliveryCharge = MutableLiveData<ResponseDeliveryCharge>()
    var responseCalculateCharge = MutableLiveData<ResponseCalculateDelivery>()
    var responseLoyalty = MutableLiveData<ResponseLoyalty>()




    val updateToCartResponse = MutableLiveData<AddToCartResponse>()
    fun updateToCart(accessToken: String,id:String?, request: UpdateToCartRequest) {
        disposable = api.updateToCart(

            accessToken = accessToken,id, request

        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).doOnSubscribe {
            progress.value = true
        }.doOnTerminate {
            progress.value = false
        }.subscribe({
            updateToCartResponse.value = it
        }, {
            error.value = it
        })
    }
    val addToCartResponse = MutableLiveData<AddToCartResponse>()
    fun addToCart(accessToken: String, request: AddToCartRequest) {
        disposable = api.addToCart(
            accessToken = accessToken, request

        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).doOnSubscribe {
            progress.value = true
        }.doOnTerminate {
            progress.value = false
        }.subscribe({
            addToCartResponse.value = it
        }, {
            error.value = it
        })
    }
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
    fun httpCategoryByType(accessToken: String,categiryId:String) {
        disposable = api.getProductByType(accessToken,categiryId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseCategoryByType.value = it
            },
                {
                    error.value = it
                })

    }
    fun httpAddon(accessToken: String) {
        disposable = api.addOn(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseAddon.value = it
            },
                {
                    error.value = it
                })

    }
    fun httpGetDeliveryCharge(accessToken: String,request:RequestDeliveryCharge) {
        disposable = api.getDeliveryCharge(accessToken,request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseGetDeliveryCharge.value = it
            },
                {
                    error.value = it
                })

    }
    fun httpPlaceOrder(accessToken: String,request:RequestPlaceOrder) {
        disposable = api.placeOrder(accessToken,request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responsePlaceOrder.value = it
            },
                {
                    error.value = it
                })

    }
    fun httpGetLoyaltyPoints(accessToken: String) {
        disposable = api.getLoyaltyPoints(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseLoyalty.value = it
            },
                {
                    error.value = it
                })

    }
    fun httpCalculateDeliveryCharge(accessToken: String,request:RequestCalculateCharge) {
        disposable = api.calculateDelivery(accessToken,request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseCalculateCharge.value = it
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

    val deleteMultipleCartItemsResponse = MutableLiveData<GeneralResponse>()
    fun deleteMultipleCartItemsApi(accessToken: String, request: DeleteMultipleCartItemsRequest) {
        disposable = api.deleteMultipleCartItemsApi(
            accesstoken = accessToken,
            request = request
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).doOnSubscribe {
            progress.value = true
        }.doOnTerminate {
            progress.value = false
        }.subscribe({
            deleteMultipleCartItemsResponse.value = it
        }, {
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