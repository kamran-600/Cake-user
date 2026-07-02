package com.cakecom.viewModels

import android.service.quickaccesswallet.GetWalletCardsResponse
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.cachedIn
import androidx.paging.liveData
import com.cakecom.request.AddMoneyToWalletRequest
import com.cakecom.request.ChangeLocationRequest
import com.cakecom.request.DeleteMultipleCartItemsRequest
import com.cakecom.request.DeleteOrderRequest
import com.cakecom.request.EventRequest
import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpRequest
import com.cakecom.request.RaiseComplaintRequest
import com.cakecom.request.RateDeliveryBoyRequest
import com.cakecom.request.RateProductRequest
import com.cakecom.request.UpdateProfileRequest
import com.cakecom.response.AddMoneyToWalletResponse
import com.cakecom.response.AllOrderOrderResponse
import com.cakecom.response.ChangeLocationResponse
import com.cakecom.response.CmsResponse
import com.cakecom.response.CreateEventResponse
import com.cakecom.response.DeleteEventResponse
import com.cakecom.response.EventResponse
import com.cakecom.response.EventResponseByID
import com.cakecom.response.FaqResponse
import com.cakecom.response.GeneralResponse
import com.cakecom.response.GetComplaintByIdResponse
import com.cakecom.response.GetComplaintsResponse
import com.cakecom.response.GetProfileResponse
import com.cakecom.response.GetWalletHistoryResponse
import com.cakecom.response.LoyaltyPointCriteriaResponse
import com.cakecom.response.LoyaltyPointsHistoryResponse
import com.cakecom.response.MessageModel
import com.cakecom.response.OrderCancelResponse
import com.cakecom.response.OrderDetailResponse
import com.cakecom.response.RateDeliveryBoyResponse
import com.cakecom.response.RateProductResponse
import com.cakecom.response.RefundsResponse
import com.cakecom.response.UpdateEventResponse
import com.cakecom.response.UploadFileResponse
import com.cakecom.ui.pagingSource.ComplaintsPagingDataSource
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MultipartBody

class M5ViewModal : BaseViewModel() {
    lateinit var disposable: Disposable
    var error = MutableLiveData<Throwable>()
    var progress = MutableLiveData<Boolean>()
    var responseLogout = MutableLiveData<MessageModel>()
    val eventResponse = MutableLiveData<EventResponse>()
    val createEventResponse = MutableLiveData<CreateEventResponse>()
    val updateEventResponse = MutableLiveData<UpdateEventResponse>()
    val deleteEventResponse = MutableLiveData<DeleteEventResponse>()
    val eventResponseByID = MutableLiveData<EventResponseByID>()
    val orderDetailResponse = MutableLiveData<OrderDetailResponse>()
    val cancelOrderResponse = MutableLiveData<OrderCancelResponse>()
    val allUserOrders = MutableLiveData<AllOrderOrderResponse>()


    fun getEvent(
        accessToken: String,
        date: String? = null,
        eventType: String? = null,
        recurring: Boolean? = null
    ) {
        disposable = api.getEvents(
            accessToken = accessToken,
            date = date,
            eventType = eventType,
            recurring = recurring
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({ response ->
                // Handle success
                eventResponse.value = response
            }, { throwable ->
                // Handle error
                error.value = throwable
            })
    }

    fun createEvent(
        accessToken: String,
        request: EventRequest
    ) {
        disposable = api.createEvent(
            accessToken = accessToken,
            request = request
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true
            }.doOnTerminate {
                progress.value = false
            }
            .subscribe({ response ->
                // Handle success
                createEventResponse.value = response
            }, { throwable ->
                // Handle error
                error.value = throwable
            })
    }


    fun deleteEvent(
        accessToken: String,
        eventId: String,
    ) {
        disposable = api.deleteEvent(
            accessToken = accessToken,
            eventId = eventId
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true // Show progress
            }
            .doOnTerminate {
                progress.value = false // Hide progress
            }
            .subscribe({ response ->
                // Handle success
                deleteEventResponse.value = response
            }, { throwable ->
                // Handle error
                error.value = throwable
            })
    }


    fun updateEvent(
        accessToken: String,
        eventId: String,
        request: EventRequest
    ) {
        disposable =
            api.updateEvent(accessToken = accessToken, eventId = eventId, request = request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe {
                    progress.value = true
                }.doOnTerminate {
                    progress.value = false
                }
                .subscribe({ response ->
                    // Handle success
                    updateEventResponse.value = response
                }, { throwable ->
                    // Handle error
                    error.value = throwable
                })
    }

    fun getEventByID(
        accessToken: String,
        eventId: String,
    ) {
        disposable = api.getEventById(
            accessToken = accessToken,
            eventId = eventId
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true // Show progress
            }
            .doOnTerminate {
                progress.value = false // Hide progress
            }
            .subscribe({ response ->
                // Handle success
                eventResponseByID.value = response
            }, { throwable ->
                // Handle error
                error.value = throwable
            })
    }


    fun getOrderByID(
        accessToken: String,
        orderId: String,
    ) {
        disposable = api.getOrderById(
            accessToken = accessToken,
            orderId = orderId
        )
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe {
                progress.value = true // Show progress
            }
            .doOnTerminate {
                progress.value = false // Hide progress
            }
            .subscribe({ response ->
                // Handle success
                orderDetailResponse.value = response
            }, { throwable ->
                // Handle error
                error.value = throwable
            })
    }

    fun cancelOrder(
        accessToken: String,
        orderId: String,
        request: DeleteOrderRequest
    ) {
        disposable =
            api.deleteOrder(accessToken = accessToken, orderId = orderId, request = request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe {
                    progress.value = true
                }.doOnTerminate {
                    progress.value = false
                }
                .subscribe({ response ->
                    // Handle success
                    cancelOrderResponse.value = response
                }, { throwable ->
                    // Handle error
                    error.value = throwable
                })
    }

    fun getAllOrders(
        accessToken: String, status: Int?
    ) {
        disposable =
            api.getAllOrders(accessToken, status)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe {
                    progress.value = true
                }.doOnTerminate {
                    progress.value = false
                }
                .subscribe({ response ->
                    // Handle success
                    allUserOrders.value = response
                }, { throwable ->
                    // Handle error
                    error.value = throwable
                })
    }


    val pointsTransactionHistoryApiResponse = MutableLiveData<LoyaltyPointsHistoryResponse>()

    fun pointsTransactionHistoryApi(accessToken: String, transactionType: Int?) {
        disposable = api.pointsTransactionHistoryApi(accessToken, transactionType)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                pointsTransactionHistoryApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val getWalletHistoryApiResponse = MutableLiveData<GetWalletHistoryResponse>()

    fun getWalletHistoryApi(accessToken: String) {
        disposable = api.getWalletHistoryApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                getWalletHistoryApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val addMoneyToWalletApiResponse = MutableLiveData<AddMoneyToWalletResponse>()

    fun addMoneyToWalletApi(accessToken: String,request: AddMoneyToWalletRequest) {
        disposable = api.addMoneyToWalletApi(accessToken,request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                addMoneyToWalletApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val changeLocationApiResponse = MutableLiveData<ChangeLocationResponse>()

    fun changeLocationApi(accessToken: String, request: ChangeLocationRequest) {
        disposable = api.changeLocationApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                changeLocationApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val loyaltyPointsCriteriaApiResponse = MutableLiveData<LoyaltyPointCriteriaResponse>()

    fun loyaltyPointsCriteriaApi(accessToken: String) {
        disposable = api.loyaltyPointsCriteriaApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                loyaltyPointsCriteriaApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val cmsApiResponse = MutableLiveData<CmsResponse>()

    fun cmsApi(accessToken: String, section: String) {
        disposable = api.cmsApi(accessToken, section)  //  aboutUs, termsAndConditions, privacyPolicy, faqs, help, contactDetails
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                cmsApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val faqApiResponse = MutableLiveData<FaqResponse>()

    fun faqApi(accessToken: String, section: String = "faqs") {
        disposable = api.faqApi(accessToken, section)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                faqApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val raiseComplaintApiResponse = MutableLiveData<CmsResponse>()

    fun raiseComplaintApi(accessToken: String, request : RaiseComplaintRequest) {
        disposable = api.raiseComplaintApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                raiseComplaintApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    /*val getComplaintsApiResponse = MutableLiveData<GetComplaintsResponse>()

    fun getComplaintsApi(accessToken: String) {
        disposable = api.getComplaintsApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                getComplaintsApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }*/



    fun getComplaintsApi(accessToken: String) : LiveData<PagingData<GetComplaintsResponse.Data.Data>>{
        return Pager(
            config = PagingConfig(pageSize = 20),
            pagingSourceFactory = {
                ComplaintsPagingDataSource(accessToken, api)
            }
        ).liveData.cachedIn(viewModelScope)

    }


    val getComplaintByIdApiResponse = MutableLiveData<GetComplaintByIdResponse>()

    fun getComplaintByIdApi(accessToken: String, complaintId : String) {
        disposable = api.getComplaintByIdApi(accessToken, complaintId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                getComplaintByIdApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val rateProductApiResponse = MutableLiveData<RateProductResponse>()

    fun rateProductApi(accessToken: String,request: RateProductRequest) {
        disposable = api.rateProductApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                rateProductApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }


    val rateDeliveryBoyApiResponse = MutableLiveData<RateDeliveryBoyResponse>()

    fun rateDeliveryBoyApi(accessToken: String,request: RateDeliveryBoyRequest) {
        disposable = api.rateDeliveryBoyApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                rateDeliveryBoyApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val deleteAccountApiResponse = MutableLiveData<GeneralResponse>()

    fun deleteAccountApi(accessToken: String) {
        disposable = api.deleteAccountApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                deleteAccountApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val getProfileApiResponse = MutableLiveData<GetProfileResponse>()

    fun getProfileApi(accessToken: String) {
        disposable = api.getProfileApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                getProfileApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val updateProfileApiResponse = MutableLiveData<GetProfileResponse>()

    fun updateProfileApi(accessToken: String, request: UpdateProfileRequest) {
        disposable = api.updateProfileApi(accessToken, request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                updateProfileApiResponse.value = response
            }, { throwable -> error.value = throwable })
    }

    val getRefundsListApiResponse = MutableLiveData<RefundsResponse>()

    fun getRefundsListApi(accessToken: String) {
        disposable = api.getRefundsListApi(accessToken)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { progress.value = true }
            .doOnTerminate { progress.value = false }
            .subscribe({ response ->
                getRefundsListApiResponse.value = response
            }, { throwable -> error.value = throwable })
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






}
