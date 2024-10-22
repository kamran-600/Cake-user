

object ConstantsUtil {




    const val urlBase="http://103.140.142.221:3000/"
    const val login="api/v1/user/auth/login"
    const val otp="api/v1/user/auth/validate/login/otp"
    const val completeProfile="api/v1/user/auth/complete/profile"
    const val groupByCategory="api/v1/user/products/group-by-category"
    const val resendOtp="api/v1/user/auth/resendOtp"


    const val PASSWORD_PATTERN =
    "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{7,15}\$\n"

    const val EMAIL_PATTERN =
        "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$"


}
