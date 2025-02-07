package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpRequest
import com.cakecom.request.OtpResquest
import com.cakecom.request.completeProfileRequest
import com.cakecom.response.GeneralResponse
import com.cakecom.response.LoginResponse
import com.cakecom.response.MessageModel
import com.cakecom.response.OtpResponse
import com.cakecom.response.SendOTPForChangePhonoNoResponse
import com.cakecom.response.completeProfileResponse
import com.cakecom.response.resendOtpResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File


class LoginViewModel : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()
    var responseLogout = MutableLiveData<MessageModel>()

    //Signup or login
    val loginResponse = MutableLiveData<LoginResponse>()
    fun login(request : LoginRequest) {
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
    fun httpLogout(accesstoken: String) {
        disposable = api.logout(accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                responseLogout.value = it
            },
                {
                    error.value = it
                })
    }
//Otp
    val otpResponse = MutableLiveData<OtpResponse>()
    fun otpAPI(request : OtpResquest,accesstoken:String) {
        disposable = api.otp(request = request, accesstoken =accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                otpResponse.value = it
            },
                {
                    error.value = it
                })
    }


    //Resend
    val resendOtpResponse = MutableLiveData<resendOtpResponse>()
    fun resendOtp(accesstoken:String) {
        disposable = api.resendOtp(accesstoken = accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                resendOtpResponse.value = it
            },
                {
                    error.value = it
                })
    }

    //Complete Profile
    val completeProfileResponse = MutableLiveData<completeProfileResponse>()
    fun completeProfile(request : completeProfileRequest, accesstoken:String) {
        disposable = api.completeProfile(request = request, accesstoken =accesstoken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({
                completeProfileResponse.value = it
            },
                {
                    error.value = it
                })
    }

    fun convertFormFileToMultipartBody(key: String, file: File?): MultipartBody.Part? = file?.let {
        MultipartBody.Part.createFormData(
            key, it.name,
            it.asRequestBody("image/*".toMediaTypeOrNull())
        )
    }




    val sendOTPtoChangePhoneNoApiResponse = MutableLiveData<SendOTPForChangePhonoNoResponse>()

    fun sendOTPtoChangePhoneNoApi(accessToken: String, request: LoginRequest) {
        disposable = api.sendOTPtoChangePhoneNoApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                sendOTPtoChangePhoneNoApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val verifyOTPtoChangePhoneNoApiResponse = MutableLiveData<SendOTPForChangePhonoNoResponse>()

    fun verifyOTPtoChangePhoneNoApi(accessToken: String, request: OtpRequest) {
        disposable = api.verifyOTPtoChangePhoneNoApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                verifyOTPtoChangePhoneNoApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

}