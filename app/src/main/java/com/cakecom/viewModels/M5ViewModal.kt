package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.LoginRequest
import com.cakecom.response.LoginResponse
import com.cakecom.response.MessageModel
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class M5ViewModal : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()
    var responseLogout = MutableLiveData<MessageModel>()
    val loginResponse = MutableLiveData<LoginResponse>()
    fun login(request: LoginRequest) {
        disposable = api.login(request = request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                loginResponse.value = it
            },
                {
                    error.value = it
                })
    }

}
