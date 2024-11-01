import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpResquest
import com.cakecom.request.completeProfileRequest
import com.cakecom.response.FavouriteResponse
import com.cakecom.response.LoginResponse
import com.cakecom.response.OtpResponse
import com.cakecom.response.ProductBySubCategory
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.response.WishListDataResponse
import com.cakecom.response.completeProfileResponse
import com.cakecom.response.getSubCategoryByCategoryResponse
import com.cakecom.response.resendOtpResponse
import io.reactivex.Observable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiInterface {

    @POST(ConstantsUtil.login)
    fun login(
        @Body request: LoginRequest
    ): Observable<LoginResponse>

    @POST(ConstantsUtil.otp)
    fun otp(
        @Header ("accesstoken") accesstoken:String,
        @Body request: OtpResquest
    ): Observable<OtpResponse>

    @POST(ConstantsUtil.completeProfile)
    fun  completeProfile(
        @Header ("accesstoken") accesstoken:String,
        @Body request: completeProfileRequest
    ): Observable<completeProfileResponse>

    @GET(ConstantsUtil.resendOtp)
    fun resendOtp(
        @Header ("accesstoken") accesstoken:String,
    ):Observable<resendOtpResponse>

    @GET(ConstantsUtil.groupByCategory)
    fun groupByCategory(
        @Header ("accesstoken") accesstoken:String,
        @Query ("type") type:String,
        @Query ("search") search:String
    ):Observable<ResponseGroupByCategory>

    @GET(ConstantsUtil.getSubCategoryByCategory)
    fun getSubCategoryByCategory(
        @Header ("accesstoken") accesstoken:String,
        @Path ("id") id:String
    ):Observable<getSubCategoryByCategoryResponse>

    @GET(ConstantsUtil.getProductBySubCategory)
    fun getProductBySubCategory(
        @Header ("accesstoken") accesstoken:String,
        @Path ("id") id:String,
        @Query ("subcategory") subcategory:String
    ):Observable<ProductBySubCategory>

    @POST(ConstantsUtil.favourite)
    fun makefavouriteUnfavourite(
        @Header ("accesstoken") accesstoken:String,
        @Path ("id") id:String,
    ):Observable<FavouriteResponse>

    @GET(ConstantsUtil.wishlistData)
    fun wishlistData(
        @Header ("accesstoken") accesstoken:String,
    ):Observable<WishListDataResponse>



    @GET(ConstantsUtil.filter)
    fun filter(
        @Header ("accesstoken") accesstoken:String,
        @Path ("id") id:String,
        @Query ("sortBy") sortBy:String,
        @Query ("order") order:String
    ):Observable<ProductBySubCategory>

}