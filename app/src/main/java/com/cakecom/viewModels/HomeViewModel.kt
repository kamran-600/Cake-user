package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.response.BannerResponse
import com.cakecom.response.ResponseGroupByCategory
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class HomeViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()

    //Group By Category Data
    val responseGroupByCategory = MutableLiveData<ResponseGroupByCategory>()
    fun groupByCategory(type: String, accesstoken: String, search: String) {
        disposable = api.groupByCategory(type = type, accesstoken = accesstoken, search = search)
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

    val responseOfferBanners = MutableLiveData<BannerResponse>()
    fun offerBanners() {
        disposable = api.offerBanners()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseOfferBanners.value = it
            },
                {
                    error.value = it
                })
    }

}