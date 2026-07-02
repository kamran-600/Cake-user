package com.cakecom.viewModels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.AddToCartResponse
import com.cakecom.response.ColourResponse
import com.cakecom.response.CombinationImageResponse
import com.cakecom.response.FavouriteResponse
import com.cakecom.response.FlavoursResponse
import com.cakecom.response.GetProductByIdResponse
import com.cakecom.response.ShapesResponse
import com.cakecom.response.ToppingsCategoryResponse
import com.cakecom.response.ToppingsResponse
import com.cakecom.response.UpdateToCartRequest
import com.cakecom.response.UploadFileResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MultipartBody

class ProductViewModel : BaseViewModel() {
    private lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var errorCombinationImage = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()

    val getToppingCategories = MutableLiveData<ToppingsCategoryResponse>()

    fun getToppingCategories(accessToken: String) {
        disposable = api.getToppingCategories(
            accessToken = accessToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getToppingCategories.value = it
            },
                {
                    error.value = it
                })
    }

    val getToppings = MutableLiveData<ToppingsResponse>()

    fun getToppings(accessToken: String, toppingCategoryId: String) {
        disposable = api.getToppings(
            accessToken = accessToken, categoryId = toppingCategoryId
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getToppings.value = it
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


    val getFlavours = MutableLiveData<FlavoursResponse>()

    fun getFlavours(accessToken: String) {
        disposable = api.getFlavours(
            accessToken = accessToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getFlavours.value = it
            },
                {
                    error.value = it
                })
    }

    val getColors = MutableLiveData<ColourResponse>()

    fun getColors(accessToken: String) {
        disposable = api.getColors(
            accessToken = accessToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getColors.value = it
            },
                {
                    error.value = it
                })
    }

    val getShapes = MutableLiveData<ShapesResponse>()

    fun getShapes(accessToken: String) {
        disposable = api.getShapes(
            accessToken = accessToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getShapes.value = it
            },
                {
                    error.value = it
                })
    }

    val combinationImage = MutableLiveData<CombinationImageResponse>()

    fun combinationImage(
        accessToken: String,
        id: String,
        shape: String,
        flavour: String,
        colour: String,
        toppings: String
    ) {
        disposable = api.combinationImage(
            accessToken = accessToken,
            id = id,
            shape = shape,
            flavour = flavour,
            colour = colour,
            toppings = toppings,
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                combinationImage.value = it
            },
                {
                    errorCombinationImage.value = it
                })
    }

    val getById = MutableLiveData<GetProductByIdResponse>()

    fun getById(accesstoken: String, id: String) {
        disposable = api.getById(
            accesstoken = accesstoken, id = id
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                getById.value = it
            },
                {
                    error.value = it
                })
    }

    val uploadFileResponse = MutableLiveData<UploadFileResponse>()
    fun uploadFileApi(accessToken: String, uploadUserFile: MultipartBody.Part?) {
        disposable = api.uploadFileApi(
            accessToken = accessToken,
            images = uploadUserFile
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).doOnSubscribe {
            progress.value = true
        }.doOnTerminate {
            progress.value = false
        }.subscribe({
            uploadFileResponse.value = it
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
}