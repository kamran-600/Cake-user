package com.user.chor.base

import ApiInterface
import androidx.lifecycle.ViewModel

import com.user.chor.utils.RetrofitUtil

abstract class BaseViewModel : ViewModel()
{
    val api : ApiInterface by lazy { RetrofitUtil.createBaseApiService() }


}