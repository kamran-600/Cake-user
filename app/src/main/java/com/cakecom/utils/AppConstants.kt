

interface AppConstants {
    companion object {

        /*
            Base URL
        */
        const val BASE_URL_FOR_DEVELOPMENT = "http://3.28.85.13:3000/api/"
      const val PERSISTABLE_PREFRENCE_NAME = "social_media"


      // Formats

      //  const val PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[\\\\\\/%§\"&“|`´}{°><:.;#')(@_\$\"!?*=^-]).{8,}\$"
        const val PASSWORD_PATTERN = "^(?=.*?[a-zA-Z])(?=.*?[0-9])(?=.*?[#?!@$%^&<>*~:`-]).{8,}$"
      /*  const val EMAIL_PATTERN =
            "^[_a-z0-9-\\+]+(\\.[_a-z0-9-]+)*@" + "[a-z0-9-]+(\\.[a-z0-9]+)*(\\.[a-z]{2,})$" */
        const val EMAIL_PATTERN =
            "^\\s*[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}\\s*$"
        const val NUMBER_PATTERN = "^[A_Z0-9]*$"
        const val NAME_PATTERN = "^[A-Za-z ]*$"
        //Vendor----------------------------------------------------------
        const val VENDOR_CREATE_ACCOUNT = "auth/vendor/create_account"
        const val VENDOR_OTP_VERIFICATION = "auth/vendor/verify_otp"
        const val VENDOR_RESEND_OTP = "auth/vendor/resend_otp"
        const val VENDOR_FORGET_PASSWORD = "auth/vendor/forget_password"
        const val VENDOR_RESET_PASSWORD = "auth/vendor/reset_password"
        const val VENDOR_LOGIN_PROFILE = "auth/vendor/login"
        const val VENDOR_UPDATE_PROFILE = "auth/vendor/update_profile"
        const val VENDOR_UPLOAD_IMAGE = "auth/vendor/upload_file"
        const val VENDOR_ADD_PLAYGROUND = "auth/vendor/add_playground"
        const val PlAY_GROUND_TYPE = "auth/vendor/playground_list"
        const val VENDOR_EDIT_PLAYGROUND = "auth/vendor/edit_playground"
        const val VENDOR_EDIT_PROFILE = "auth/vendor/edit_vendor_profile"
        const val VENDOR_VIEW_PLAYGROUND = "auth/vendor/view_playground"
        const val GET_PROFILE= "auth/vendor/get_profile"
        const val GET_GROUND_TYPE_LIST= "auth/vendor/ground_type_list"
        const val VENDOR_BLOCK_PLAYGROUND = "auth/vendor/block_playground"
        const val VENDOR_DELETE_PLAYGROUND = "auth/vendor/delete_playground"

        const val GALLERY = 1111
        const val CAMERA = 2222
        const val VIDEO = 3333
        const val IMAGE_MAX_SIZE = 1024
        const val PREFRENCE_NAME = "MyPrefs"
    }

}