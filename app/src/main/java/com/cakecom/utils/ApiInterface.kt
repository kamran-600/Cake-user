import com.cakecom.request.AddMoneyToWalletRequest
import com.cakecom.request.ChangeLocationRequest
import com.cakecom.request.DeleteMultipleCartItemsRequest
import com.cakecom.request.DeleteOrderRequest
import com.cakecom.request.EventRequest
import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpRequest
import com.cakecom.request.OtpResquest
import com.cakecom.request.RaiseComplaintRequest
import com.cakecom.request.completeProfileRequest
import com.cakecom.response.AddToCartRequest
import com.cakecom.response.AddToCartResponse
import com.cakecom.response.AllOrderOrderResponse
import com.cakecom.response.BannerResponse
import com.cakecom.response.ChangeLocationResponse
import com.cakecom.response.CmsResponse
import com.cakecom.response.ColourResponse
import com.cakecom.response.CombinationImageResponse
import com.cakecom.response.CreateAddressRequest
import com.cakecom.response.CreateAddressResponse
import com.cakecom.response.CreateEventResponse
import com.cakecom.response.DeleteCartItemById
import com.cakecom.response.DeleteEventResponse
import com.cakecom.response.EventResponse
import com.cakecom.response.EventResponseByID
import com.cakecom.response.FaqResponse
import com.cakecom.response.FavouriteResponse
import com.cakecom.response.FlavoursResponse
import com.cakecom.response.GetAddressByIdResponse
import com.cakecom.response.GetAllAddressResponse
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.response.GetPromoCodeList
import com.cakecom.response.LoginResponse
import com.cakecom.response.LoyaltyPointsHistoryResponse
import com.cakecom.response.MessageModel
import com.cakecom.response.NotificationCountResponse
import com.cakecom.response.NotificationListRespone
import com.cakecom.response.OrderCancelResponse
import com.cakecom.response.OrderDetailResponse
import com.cakecom.response.OtpResponse
import com.cakecom.response.ProductBySubCategory
import com.cakecom.request.RateProductRequest
import com.cakecom.request.RateDeliveryBoyRequest
import com.cakecom.request.ReadNotificationRequest
import com.cakecom.request.UpdateProfileRequest
import com.cakecom.response.AddMoneyToWalletResponse
import com.cakecom.response.GeneralResponse
import com.cakecom.response.GetComplaintByIdResponse
import com.cakecom.response.GetComplaintsResponse
import com.cakecom.response.GetProductByIdResponse
import com.cakecom.response.GetProfileResponse
import com.cakecom.response.GetWalletHistoryResponse
import com.cakecom.response.LoyaltyPointCriteriaResponse
import com.cakecom.response.RateDeliveryBoyResponse
import com.cakecom.response.RateProductResponse
import com.cakecom.response.ReadNotificationResponse
import com.cakecom.response.RefundsResponse
import com.cakecom.response.RequestCalculateCharge
import com.cakecom.response.RequestDeliveryCharge
import com.cakecom.response.RequestPlaceOrder
import com.cakecom.response.ResponseActiveTabs
import com.cakecom.response.ResponseAddOn
import com.cakecom.response.ResponseCalculateDelivery
import com.cakecom.response.ResponseCategoryByType
import com.cakecom.response.ResponseDeliveryCharge
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.response.ResponseLoyalty
import com.cakecom.response.ResponseOrderPlace
import com.cakecom.response.SendOTPForChangePhonoNoResponse
import com.cakecom.response.ShapesResponse
import com.cakecom.response.ToppingsCategoryResponse
import com.cakecom.response.ToppingsResponse
import com.cakecom.response.UpdateEventResponse
import com.cakecom.response.UpdateToCartRequest
import com.cakecom.response.UploadFileResponse
import com.cakecom.response.WishListDataResponse
import com.cakecom.response.completeProfileResponse
import com.cakecom.response.getSubCategoryByCategoryResponse
import com.cakecom.response.resendOtpResponse
import io.reactivex.Observable
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiInterface {

    @POST(ConstantsUtil.login)
    fun login(
        @Body request: LoginRequest,
    ): Observable<LoginResponse>

    @POST(ConstantsUtil.otp)
    fun otp(
        @Header("accesstoken") accesstoken: String,
        @Body request: OtpResquest,
    ): Observable<OtpResponse>

    @POST(ConstantsUtil.completeProfile)
    fun completeProfile(
        @Header("accesstoken") accesstoken: String,
        @Body request: completeProfileRequest,
    ): Observable<completeProfileResponse>

    @GET(ConstantsUtil.resendOtp)
    fun resendOtp(
        @Header("accesstoken") accesstoken: String,
    ): Observable<resendOtpResponse>

    @Multipart
    @POST(ConstantsUtil.uploadUser)
    fun uploadFileApi(
        @Header("accesstoken") accessToken: String,
        @Part images: MultipartBody.Part?,
    ): Observable<UploadFileResponse>

    @GET(ConstantsUtil.groupByCategory)
    fun groupByCategory(
        @Header("accesstoken") accesstoken: String,
        @Query("type") type: String,
        @Query("search") search: String,
    ): Observable<ResponseGroupByCategory>

    @GET(ConstantsUtil.groupByCategory)
    fun groupByCategory(
        @Header("accesstoken") accesstoken: String,
        @Query("type") addons: String,
    ): Observable<ResponseGroupByCategory>

    @GET(ConstantsUtil.getSubCategoryByCategory)
    fun getSubCategoryByCategory(
        @Header("accesstoken") accesstoken: String,
        @Path("id") id: String,
    ): Observable<getSubCategoryByCategoryResponse>

    @GET(ConstantsUtil.getProductBySubCategory)
    fun getProductBySubCategory(
        @Header("accesstoken") accesstoken: String,
        @Path("id") id: String,
        @Query("subcategory") subcategory: String,
    ): Observable<ProductBySubCategory>

    @GET(ConstantsUtil.getById)
    fun getById(
        @Header("accesstoken") accesstoken: String,
        @Path("id") id: String,
    ): Observable<GetProductByIdResponse>

    @POST(ConstantsUtil.favourite)
    fun makefavouriteUnfavourite(
        @Header("accesstoken") accesstoken: String,
        @Path("id") id: String,
    ): Observable<FavouriteResponse>

    @GET(ConstantsUtil.wishlistData)
    fun wishlistData(
        @Header("accesstoken") accesstoken: String,
    ): Observable<WishListDataResponse>

    @GET(ConstantsUtil.filter)
    fun filter(
        @Header("accesstoken") accesstoken: String,
        @Path("id") id: String,
        @Query("subcategory") subcategory: String,
        @Query("sortBy") sortBy: String?,
        @Query("order") order: String?,
    ): Observable<ProductBySubCategory>

    @GET(ConstantsUtil.getToppingCategories)
    fun getToppingCategories(
        @Header("accesstoken") accessToken: String,
    ): Observable<ToppingsCategoryResponse>

    @GET(ConstantsUtil.getToppings)
    fun getToppings(
        @Header("accesstoken") accessToken: String,
        @Query("categoryId") categoryId: String,
    ): Observable<ToppingsResponse>

    @GET(ConstantsUtil.getFlavours)
    fun getFlavours(
        @Header("accesstoken") accessToken: String,
    ): Observable<FlavoursResponse>

    @GET(ConstantsUtil.getColors)
    fun getColors(
        @Header("accesstoken") accessToken: String,
    ): Observable<ColourResponse>

    @GET(ConstantsUtil.getShapes)
    fun getShapes(
        @Header("accesstoken") accessToken: String,
    ): Observable<ShapesResponse>

    @GET(ConstantsUtil.combinationImage)
    fun combinationImage(
        @Header("accesstoken") accessToken: String,
        @Query("cakeId") id : String,
        @Query("shape") shape: String,
        @Query("flavour") flavour: String?,
        @Query("colour") colour: String?,
        @Query("toppings") toppings: String?,
    ): Observable<CombinationImageResponse>

    @POST(ConstantsUtil.createAddress)
    fun createAddress(
        @Header("accesstoken") accessToken: String,
        @Body request: CreateAddressRequest,
    ): Observable<CreateAddressResponse>

    @PATCH()
    fun updateAddress(
        @Url url: String,
        @Header("accesstoken") accessToken: String,
        @Body request: CreateAddressRequest,
    ): Observable<CreateAddressResponse>

    @DELETE(ConstantsUtil.updateAddress+"{id}")
    fun deleteAddressApi(
        @Header("accesstoken") accessToken: String,
        @Path("id") id :String
    ): Observable<CreateAddressResponse>

    @GET(ConstantsUtil.getAllAddress)
    fun getAllAddress(
        @Header("accesstoken") accessToken: String,
    ): Observable<GetAllAddressResponse>

    @GET()
    fun getAddressById(
        @Url url: String,
        @Header("accesstoken") accessToken: String,
    ): Observable<GetAddressByIdResponse>

    @DELETE()
    fun deleteToCartID(
        @Url url: String,
        @Header("accesstoken") accessToken: String,
    ): Observable<DeleteCartItemById>

    @GET(ConstantsUtil.getAllCartItems)
    fun getAllCartItems(
        @Header("accesstoken") accessToken: String,
    ): Observable<GetAllCartAItemResponse>

    @GET(ConstantsUtil.getPromoCode)
    fun getPromoCode(
        @Header("accesstoken") accessToken: String,
    ): Observable<GetPromoCodeList>

    @GET(ConstantsUtil.offerBanners)
    fun offerBanners(
    ): Observable<BannerResponse>

    @GET(ConstantsUtil.notificationList)
    fun notificationList(
        @Header("accesstoken") accessToken: String,
    ): Observable<NotificationListRespone>

    @GET(ConstantsUtil.notificationCount)
    fun notificationCount(
        @Header("accesstoken") accessToken: String,
    ): Observable<NotificationCountResponse>

    @POST(ConstantsUtil.readNotification)
    fun readNotification(
        @Header("accesstoken") accessToken: String,
        @Body request: ReadNotificationRequest,
    ): Observable<ReadNotificationResponse>

    @POST(ConstantsUtil.addToCart)
    fun addToCart(
        @Header("accesstoken") accessToken: String,
        @Body request: AddToCartRequest,
    ): Observable<AddToCartResponse>


    @POST("api/v1/user/order/deliveryCharges")
    fun getDeliveryCharge(
        @Header("accesstoken") accessToken: String,
        @Body request: RequestDeliveryCharge
    ): Observable<ResponseDeliveryCharge>

    @POST("api/v1/user/order/calculateOrderDetails")
    fun calculateDelivery(
        @Header("accesstoken") accessToken: String,
        @Body request: RequestCalculateCharge,
    ): Observable<ResponseCalculateDelivery>

    @GET("api/v1/user/loyaltyPointsCriteria")
    fun getLoyaltyPoints(
        @Header("accesstoken") accessToken: String,

        ): Observable<ResponseLoyalty>

    @POST("api/v1/user/order")
    fun placeOrder(
        @Header("accesstoken") accessToken: String,
        @Body request: RequestPlaceOrder,
    ): Observable<ResponseOrderPlace>

    @GET("api/v1/user/products/categories")
    fun addOn(
        @Header("accesstoken") accessToken: String,
    ): Observable<ResponseAddOn>

    @GET("api/v1/user/products")
    fun getProductByType(
        @Header("accesstoken") accessToken: String,
        @Query("categoryId") categoryId: String,
    ): Observable<ResponseCategoryByType>

    @PATCH("api/v1/user/cart/update/{id}")
    fun updateToCart(
        @Header("accesstoken") accessToken: String,
        @Path("id") id: String?,
        @Body request: UpdateToCartRequest,
    ): Observable<AddToCartResponse>

    @GET("api/v1/user/auth/logout")
    fun logout(
        @Header("accesstoken") accessToken: String,
    ): Observable<MessageModel>

    @GET("api/v1/user/getActiveTabs")
    fun getActiveTabs(
        @Header("accesstoken") accessToken: String,
    ): Observable<ResponseActiveTabs>


    @GET("api/v1/user/events")
    fun getEvents(
        @Header("accesstoken") accessToken: String,
        @Query("date") date: String? = null,
        @Query("eventType")  eventType: String? = null,
        @Query("recurring") recurring: Boolean? = null
    ): Observable<EventResponse>


    @POST("api/v1/user/events/")
    fun createEvent(
        @Header("accesstoken") accessToken: String,
        @Body request: EventRequest,
    ): Observable<CreateEventResponse>

    @DELETE("api/v1/user/events/{eventId}")
    fun deleteEvent(
        @Header("accesstoken") accessToken: String,
        @Path("eventId") eventId: String,
    ): Observable<DeleteEventResponse>

    @PUT("api/v1/user/events/{eventId}")
    fun updateEvent(
        @Header("accesstoken") accessToken: String,
        @Path("eventId") eventId: String,
        @Body request: EventRequest,
    ): Observable<UpdateEventResponse>

    @GET("api/v1/user/events/{eventId}")
    fun getEventById(
        @Header("accesstoken") accessToken: String,
        @Path("eventId") eventId: String,
    ): Observable<EventResponseByID>

    @GET("api/v1/user/order/{orderId}")
    fun getOrderById(
        @Header("accesstoken") accessToken: String,
        @Path("orderId") orderId: String,
    ): Observable<OrderDetailResponse>

    @PUT("api/v1/user/order/cancel/{orderId}")
    fun deleteOrder(
        @Header("accesstoken") accessToken: String,
        @Path("orderId") orderId: String,
        @Body request: DeleteOrderRequest,
    ): Observable<OrderCancelResponse>

    @GET("api/v1/user/order")
    fun getAllOrders(
        @Header("accesstoken") accessToken: String,
        @Query("status") status: Int?
    ): Observable<AllOrderOrderResponse>

    @GET(ConstantsUtil.pointsTransaction)
    fun pointsTransactionHistoryApi(
        @Header("accesstoken") accesstoken: String,
        @Query("transactionType") transactionType : Int? // 0 -> Credit, 1 -> Debit, 2 -> Refund
    ): Observable<LoyaltyPointsHistoryResponse>


    @GET(ConstantsUtil.wallet)
    fun getWalletHistoryApi(
        @Header("accesstoken") accesstoken: String
    ): Observable<GetWalletHistoryResponse>


    @POST(ConstantsUtil.addMoney)
    fun addMoneyToWalletApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: AddMoneyToWalletRequest
    ): Observable<AddMoneyToWalletResponse>

    @POST(ConstantsUtil.changeLocation)
    fun changeLocationApi(
        @Header("accesstoken") accesstoken: String,
        @Body request : ChangeLocationRequest
    ): Observable<ChangeLocationResponse>


    @POST(ConstantsUtil.loyaltyPointsCriteria)
    fun loyaltyPointsCriteriaApi(
        @Header("accesstoken") accesstoken: String,
    ): Observable<LoyaltyPointCriteriaResponse>


    @GET(ConstantsUtil.cms)
    fun cmsApi(
        @Header("accesstoken") accesstoken: String,
        @Query("section") section: String  //  aboutUs, termsAndConditions, privacyPolicy, faqs, help, contactDetails
    ): Observable<CmsResponse>

    @GET(ConstantsUtil.cms)
    fun faqApi(
        @Header("accesstoken") accesstoken: String,
        @Query("section") section: String = "faqs"  // faqs
    ): Observable<FaqResponse>

    @POST(ConstantsUtil.complaints)
    fun raiseComplaintApi(
        @Header("accesstoken") accesstoken: String,
        @Body request : RaiseComplaintRequest
    ): Observable<CmsResponse>

    @GET(ConstantsUtil.complaints)
    suspend fun getComplaintsApi(
        @Header("accesstoken") accesstoken: String,
        @Query("page") pageNo : Int,
        @Query("limit") pageSize : Int,
    ): Response<GetComplaintsResponse>

    @GET(ConstantsUtil.complaints+"/{complaintId}")
    fun getComplaintByIdApi(
        @Header("accesstoken") accesstoken: String,
        @Path("complaintId") complaintId : String
    ): Observable<GetComplaintByIdResponse>


    @POST(ConstantsUtil.rateProduct)
    fun rateProductApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: RateProductRequest
    ): Observable<RateProductResponse>


    @POST(ConstantsUtil.rateDeliveryBoy)
    fun rateDeliveryBoyApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: RateDeliveryBoyRequest
    ): Observable<RateDeliveryBoyResponse>


    @GET(ConstantsUtil.deleteAccount)
    fun deleteAccountApi(
        @Header("accesstoken") accesstoken: String
    ): Observable<GeneralResponse>


    @GET(ConstantsUtil.profile)
    fun getProfileApi(
        @Header("accesstoken") accesstoken: String
    ): Observable<GetProfileResponse>


    @PATCH("api/v1/user/auth/update/profile")
    fun updateProfileApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: UpdateProfileRequest
    ): Observable<GetProfileResponse>


    @POST(ConstantsUtil.changePhoneNumber)
    fun sendOTPtoChangePhoneNoApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: LoginRequest
    ): Observable<SendOTPForChangePhonoNoResponse>


    @POST(ConstantsUtil.verifyPhoneNumber)
    fun verifyOTPtoChangePhoneNoApi(
        @Header("accesstoken") accesstoken: String,
        @Body request: OtpRequest
    ): Observable<SendOTPForChangePhonoNoResponse>


    @GET(ConstantsUtil.refunds)
    fun getRefundsListApi(
        @Header("accesstoken") accesstoken: String,
    ): Observable<RefundsResponse>


    @HTTP(method = "DELETE", path = ConstantsUtil.deleteToCartID, hasBody = true)
    fun deleteMultipleCartItemsApi(
        @Header("accesstoken") accesstoken: String,
        @Body request : DeleteMultipleCartItemsRequest
    ): Observable<GeneralResponse>





}