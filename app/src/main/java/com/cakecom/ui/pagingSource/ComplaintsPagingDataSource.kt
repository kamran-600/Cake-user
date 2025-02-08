package com.cakecom.ui.pagingSource

import ApiInterface
import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.cakecom.response.GetComplaintsResponse
import com.cakecom.utils.SharedPreference
import com.google.gson.JsonObject
import org.json.JSONObject

class ComplaintsPagingDataSource(
    private val accessToken : String,
   private val apiInterface: ApiInterface
) : PagingSource<Int, GetComplaintsResponse.Data.Data>() {


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, GetComplaintsResponse.Data.Data> {
        return try {
            val pageNo = params.key ?: 1

            val response = apiInterface.getComplaintsApi(accesstoken = accessToken, pageNo = pageNo, pageSize = 20)

            if (response.isSuccessful && response.body() != null){
                if (response.body()?.data?.data.isNullOrEmpty().not()) {
                    LoadResult.Page(
                        data = response.body()!!.data.data,
                        prevKey = if (pageNo == 1) null else pageNo - 1,
                        nextKey = if (pageNo == response.body()?.data?.pagination?.totalPages) null else (pageNo + 1)
                    )
                }else{
                    LoadResult.Page(
                        data = response.body()!!.data.data,
                        prevKey =  null ,
                        nextKey =  null
                    )
                }
            }else if (response.errorBody() != null){

                val jsonError =
                    JSONObject(response.errorBody()!!.charStream().readText())
                Log.d("TAG", jsonError.toString())
                LoadResult.Error(Throwable(jsonError.getString("message")))
            }else{
                LoadResult.Error(Throwable("Something went wrong"))
            }

        }catch (e : Exception){
            LoadResult.Error(e)
        }
//        return LoadResult.Invalid()
    }

    override fun getRefreshKey(state: PagingState<Int, GetComplaintsResponse.Data.Data>): Int? {
        return state.anchorPosition?.let {
            state.closestPageToPosition(it)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(it)?.nextKey?.minus(1)
        }
    }
}