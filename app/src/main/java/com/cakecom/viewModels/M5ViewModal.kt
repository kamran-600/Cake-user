package com.cakecom.viewModels

import androidx.lifecycle.MutableLiveData
import com.cakecom.request.DeleteOrderRequest
import com.cakecom.request.EventRequest
import com.cakecom.response.AllOrderOrderResponse
import com.cakecom.response.CreateEventResponse
import com.cakecom.response.DeleteEventResponse
import com.cakecom.response.EventResponse
import com.cakecom.response.EventResponseByID
import com.cakecom.response.MessageModel
import com.cakecom.response.OrderCancelResponse
import com.cakecom.response.OrderDetailResponse
import com.cakecom.response.UpdateEventResponse
import com.user.chor.base.BaseViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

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
}
