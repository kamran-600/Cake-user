package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.LoginRequest
import com.cakecom.response.FavouriteResponse
import com.cakecom.response.LoginResponse
import com.cakecom.response.ProductByIDResponse
import com.cakecom.response.ProductBySubCategory
import com.cakecom.response.WishListDataResponse
import com.cakecom.response.getSubCategoryByCategoryResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class CategoryViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()
    val getSubCategoryByCategory = MutableLiveData<getSubCategoryByCategoryResponse>()

    fun getSubCategoryByCategory(accesstoken: String, id: String) {
        disposable = api.getSubCategoryByCategory(accesstoken = accesstoken, id = id)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getSubCategoryByCategory.value = it
            },
                {
                    error.value = it
                })
    }

    val productBySubCategory = MutableLiveData<ProductBySubCategory>()

    fun getProductBySubCategory(accesstoken: String, id: String, subcategory: String) {
        disposable = api.getProductBySubCategory(
            accesstoken = accesstoken, id = id,
            subcategory = subcategory,
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                productBySubCategory.value = it
            },
                {
                    error.value = it
                })
    }

    val wishListDataResponse = MutableLiveData<WishListDataResponse>()

    fun wishlistData(accesstoken: String) {
        disposable = api.wishlistData(accesstoken = accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                wishListDataResponse.value = it
            },
                {
                    error.value = it
                })
    }

    val makeFavouriteResponse = MutableLiveData<FavouriteResponse>()

    fun makefavouriteUnfavourite(accesstoken: String, id: String) {
        disposable = api.makefavouriteUnfavourite(accesstoken = accesstoken, id = id)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                makeFavouriteResponse.value = it
            },
                {
                    error.value = it
                })
    }

    //filter
    fun filter(accesstoken: String, id: String, sortBy: String, order: String,subId:String) {
        disposable = api.filter(accesstoken = accesstoken, id = id, sortBy = sortBy, order = order, subcategory = subId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                productBySubCategory.value = it
            },
                {
                    error.value = it
                })
    }
}