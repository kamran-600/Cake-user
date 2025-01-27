object ConstantsUtil {


    const val urlBase = "http://16.24.13.64:3000/"
    const val login = "api/v1/user/auth/login"
    const val otp = "api/v1/user/auth/validate/login/otp"
    const val completeProfile = "api/v1/user/auth/complete/profile"
    const val resendOtp = "api/v1/user/auth/resendOtp"
    const val uploadUser = "api/v1/uploadUser"
    const val groupByCategory = "api/v1/user/products/groupByCategory"
    const val getSubCategoryByCategory = "api/v1/user/products/getSubCategoryByCategory/{id}"
    const val getProductBySubCategory = "api/v1/user/products/getByCategory/{id}"
    const val filter = "api/v1/user/products/getByCategory/{id}"
    const val favourite = "api/v1/user/products/toggleProductInWishlist/{id}"
    const val getById = "api/v1/user/products/getById/{id}"
    const val wishlistData = "api/v1/user/products/wishlist"
    const val getToppingCategories = "api/v1/user/customizations/getToppingCategories"
    const val getToppings = "api/v1/user/customizations/getToppings"
    const val getFlavours = "api/v1/user/customizations/getFlavours"
    const val getColors = "api/v1/user/customizations/getColors"
    const val getShapes = "api/v1/user/customizations/getShapes"
    const val combinationImage = "api/v1/user/customizations/image"
    const val createAddress = "api/v1/user/address"
    const val getAllAddress = "api/v1/user/address/getAll"
    const val getByIdAddress = "api/v1/user/address/getById/"
    const val updateAddress = "api/v1/user/address/"
    const val addToCart = "api/v1/user/cart/add"
    const val updateToCart = "api/v1/user/cart/update/"
    const val deleteToCartID = "api/v1/user/cart"
    const val getAllCartItems = "api/v1/user/cart/getAllItems"
    const val getPromoCode = "api/v1/user/promoCode"
    const val offerBanners = "api/v1/user/offerBanners"
    const val notificationList = "api/v1/user/notification/list"
    const val notificationCount = "api/v1/user/notification/count"
    const val readNotification = "api/v1/user/notification/read"

    const val PASSWORD_PATTERN =
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{7,15}\$\n"

    const val EMAIL_PATTERN =
        "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$"


}
