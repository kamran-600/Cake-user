package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.ReadNotificationRequest
import com.cakecom.response.BannerResponse
import com.cakecom.response.MessageModel
import com.cakecom.response.NotificationCountResponse
import com.cakecom.response.NotificationListRespone
import com.cakecom.response.ReadNotificationResponse
import com.cakecom.response.ResponseActiveTabs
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
//                progress.value = true
            }.doOnTerminate {
//                progress.value = false
            }
            .subscribe({
                responseGroupByCategory.value = it
            },
                {
                    error.value = it
                })
    }
   var responseActiveTab=MutableLiveData<ResponseActiveTabs>()
    fun httpGetActiveTab(accesstoken: String) {
        disposable = api.getActiveTabs(accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseActiveTab.value = it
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

    val notificationListRespone = MutableLiveData<NotificationListRespone>()
    fun notificationListApi(accesstoken:String) {
        disposable = api.notificationList(accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                notificationListRespone.value = it
            },
                {
                    error.value = it
                })
    }

    val notificationCountResponse = MutableLiveData<NotificationCountResponse>()
    fun notificationCountApi(accesstoken:String) {
        disposable = api.notificationCount(accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                notificationCountResponse.value = it
            },
                {
                    error.value = it
                })
    }
  val readNotificationResponse = MutableLiveData<ReadNotificationResponse>()
    fun readNotificationApi(accesstoken:String,request:ReadNotificationRequest) {
        disposable = api.readNotification(
            accesstoken ,
            request
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                readNotificationResponse.value = it
            },
                {
                    error.value = it
                })
    }

}