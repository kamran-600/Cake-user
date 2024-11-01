package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpResquest
import com.cakecom.request.completeProfileRequest
import com.cakecom.response.LoginResponse
import com.cakecom.response.OtpResponse
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.response.completeProfileResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class HomeViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()

    //Group By Category Data
    val responseGroupByCategory = MutableLiveData<ResponseGroupByCategory>()
    fun groupByCategory(type:String,accesstoken:String,search:String) {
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

}