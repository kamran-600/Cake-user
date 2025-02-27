package com.cakecom.ui.paymentMethod

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityPaymentMethodBinding
import com.cakecom.databinding.BottomCalenderBinding
import com.cakecom.databinding.OrderPlaceSheetBinding
import com.cakecom.request.AddMoneyToWalletRequest
import com.cakecom.response.RequestPlaceOrder
import com.cakecom.response.ResponseOrderPlace
import com.cakecom.ui.HomeActivity
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.TimeSlotAdapter
import com.cakecom.ui.productCustomization.ItemAdapter
import com.cakecom.ui.wallet.WalletActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showSuccessDialog
import com.cakecom.utils.showToast
import com.cakecom.utils.toFormattedDate
import com.cakecom.utils.toFormattedDate2
import com.cakecom.viewModels.CartViewModel
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import company.tap.gosellapi.GoSellSDK
import company.tap.gosellapi.internal.api.callbacks.GoSellError
import company.tap.gosellapi.internal.api.models.Authorize
import company.tap.gosellapi.internal.api.models.Charge
import company.tap.gosellapi.internal.api.models.PhoneNumber
import company.tap.gosellapi.internal.api.models.Token
import company.tap.gosellapi.open.controllers.SDKSession
import company.tap.gosellapi.open.controllers.ThemeObject
import company.tap.gosellapi.open.delegate.SessionDelegate
import company.tap.gosellapi.open.enums.AppearanceMode
import company.tap.gosellapi.open.enums.CardType
import company.tap.gosellapi.open.enums.GPayWalletMode
import company.tap.gosellapi.open.enums.TransactionMode
import company.tap.gosellapi.open.models.CardsList
import company.tap.gosellapi.open.models.Customer
import company.tap.gosellapi.open.models.PaymentItem
import company.tap.gosellapi.open.models.Receipt
import company.tap.gosellapi.open.models.TapCurrency
import java.math.BigDecimal

class PaymentMethodActivity : BaseActivity(), SessionDelegate {
    private var sdkSession: SDKSession? = null
    lateinit var binding: ActivityPaymentMethodBinding
    private val viewModel by viewModels<M5ViewModal>()
    lateinit var model: CartViewModel

    companion object {
        var modelData: RequestPlaceOrder? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()

    }

    override fun initView() {
        model = ViewModelProvider(this)[CartViewModel::class.java]
        binding.mBackButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.rbCOD.isChecked = true
        modelData?.paymentOption = "COD"
        binding.rgPaymentMethod.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.rbCard -> {
                    binding.clCard.isVisible = false
                    modelData?.paymentOption = "CARD"

                }

                R.id.rbWallet -> {
                    modelData?.paymentOption = "WALLET"
                    binding.clCard.isVisible = false
                }

                R.id.rbCOD -> {
                    modelData?.paymentOption = "COD"
                    binding.clCard.isVisible = false
                }
            }

        }


        if (intent.hasExtra("addMoneyToWallet")) {
            binding.rbWallet.isVisible = false
            binding.tvAvailableBalance.isVisible = false
            binding.rbCOD.isVisible = false

        } else {
            viewModel.getWalletHistoryApi(sharedPreference.accessToken)
        }


    }


    override fun initControl() {
        binding.btnCheckout.setOnClickListener {

            if (intent.hasExtra("addMoneyToWallet")) {

                if (binding.rbCard.isChecked.not()) {
                    showToast(getString(R.string.please_select_payment_option))
                    return@setOnClickListener
                }
                startSDK()

            } else {
                if (modelData?.paymentOption == "CARD") {
                    startSDK()
                } else {
                    if (modelData != null) {
                        model.httpPlaceOrder(SharedPreference.get(this).accessToken, modelData!!)
                    }
                }
            }
        }
    }

    private fun configureApp() {
        // swsg -  sk_test_aQoDk0x83H2yJ19fNsrTM54e
        GoSellSDK.init(
            this,
            "sk_test_RkOry9HxQBCKXpPheTZF1UbE",
            "com.cakecom"
        ) // to be replaced by merchant
        GoSellSDK.setLocale("en") //  language to be set by merchant
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun configureSDKThemeObject() {

        ThemeObject.getInstance()
            .setAppearanceMode(AppearanceMode.WINDOWED_MODE)
            .setSdkLanguage("en")
            //.setHeaderFont(Typeface.createFromAsset(assets, "fonts/roboto_light.ttf"))
            .setHeaderTextColor(resources.getColor(R.color.black))
            .setHeaderTextSize(17)
            .setHeaderBackgroundColor(resources.getColor(company.tap.gosellapi.R.color.french_gray_new))
            //.setCardInputFont(Typeface.createFromAsset(assets, "fonts/roboto_light.ttf"))
            .setCardInputTextColor(resources.getColor(company.tap.gosellapi.R.color.black1))
            .setCardInputInvalidTextColor(resources.getColor(company.tap.gosellapi.R.color.red))
            .setCardInputPlaceholderTextColor(resources.getColor(company.tap.gosellapi.R.color.gray))
            .setSaveCardSwitchOffThumbTint(resources.getColor(company.tap.gosellapi.R.color.french_gray_new))
            .setSaveCardSwitchOnThumbTint(resources.getColor(company.tap.gosellapi.R.color.vibrant_green))
            .setSaveCardSwitchOffTrackTint(resources.getColor(company.tap.gosellapi.R.color.french_gray))
            .setSaveCardSwitchOnTrackTint(resources.getColor(company.tap.gosellapi.R.color.vibrant_green_pressed))
            .setScanIconDrawable(resources.getDrawable(company.tap.gosellapi.R.drawable.btn_card_scanner_normal))
            .setCardScannerIconVisible(true) // **Optional**
            .setPayButtonResourceId(company.tap.gosellapi.R.drawable.btn_pay_selector) //btn_pay_merchant_selector
            //     .setPayButtonFont(Typeface.createFromAsset(assets, "fonts/roboto_light.ttf"))
            .setPayButtonDisabledTitleColor(resources.getColor(R.color.white))
            .setPayButtonEnabledTitleColor(resources.getColor(R.color.white))
            .setPayButtonTextSize(14)
            .setPayButtonLoaderVisible(true)
            .setPayButtonSecurityIconVisible(true)
            .setPayButtonText("PAY") // **Optional**
            // setup dialog textcolor and textsize
            .setDialogTextColor(resources.getColor(company.tap.gosellapi.R.color.black1)) // **Optional**
            .setDialogTextSize(17) // **Optional**
    }

    private fun configureSDKSession() {

        // Instantiate SDK Session
        if (sdkSession == null)

            sdkSession = SDKSession() //** Required **

        // pass your activity as a session delegate to listen to SDK internal payment process follow
        sdkSession?.addSessionDelegate(this) //** Required **

        // initiate PaymentDataSource
        sdkSession?.instantiatePaymentDataSource() //** Required **

        // set transaction currency associated to your account
        sdkSession?.setTransactionCurrency(TapCurrency("KWD")) //** Required **

        // Using static CustomerBuilder method available inside TAP Customer Class you can populate TAP Customer object and pass it to SDK
        sdkSession?.setCustomer(getCustomer()) //** Required **

        // Set Total Amount. The Total amount will be recalculated according to provided Taxes and Shipping
        sdkSession?.setAmount(
            BigDecimal(
                intent.getStringExtra("amount").toString()
            )
        ) //** Required **

        // Set Payment Items array list
        sdkSession?.setPaymentItems(ArrayList()) // ** Optional ** you can pass empty array list


        sdkSession?.setPaymentType("CARD");   //** Merchant can pass paymentType

        // Set Taxes array list
        sdkSession?.setTaxes(ArrayList()) // ** Optional ** you can pass empty array list

        // Set Shipping array list
        sdkSession?.setShipping(ArrayList()) // ** Optional ** you can pass empty array list

        // Post URL
        sdkSession?.setPostURL("") // ** Optional **

        // Payment Description
        sdkSession?.setPaymentDescription("") //** Optional **

        // Payment Extra Info
        sdkSession?.setPaymentMetadata(HashMap()) // ** Optional ** you can pass empty array hash map

        // Payment Reference
        sdkSession?.setPaymentReference(null) // ** Optional ** you can pass null

        // Payment Statement Descriptor
        sdkSession?.setPaymentStatementDescriptor("") // ** Optional **

        // Enable or Disable Saving Card
        sdkSession?.isUserAllowedToSaveCard(true) //  ** Required ** you can pass boolean

        // Enable or Disable 3DSecure
        sdkSession?.isRequires3DSecure(true)

        //Set Receipt Settings [SMS - Email ]
        sdkSession?.setReceiptSettings(
            Receipt(
                false,
                false
            )
        ) // ** Optional ** you can pass Receipt object or null

        // Set Authorize Action
        sdkSession?.setAuthorizeAction(null) // ** Optional ** you can pass AuthorizeAction object or null
        sdkSession?.setDestination(null) // ** Optional ** you can pass Destinations object or null
        sdkSession?.setMerchantID(null) // ** Optional ** you can pass merchant id or null
        sdkSession?.setCardType(CardType.CREDIT) // ** Optional ** you can pass which cardType[CREDIT/DEBIT] you want.By default it loads all available cards for Merchant.

        sdkSession?.setDefaultCardHolderName("TEST TAP") // ** Optional ** you can pass default CardHolderName of the user .So you don't need to type it.
        sdkSession?.isUserAllowedToEnableCardHolderName(false) // ** Optional ** you can enable/ disable  default CardHolderName .
        sdkSession?.setGooglePayWalletMode(GPayWalletMode.ENVIRONMENT_TEST)//** Required ** For setting GooglePAY Environment

        val supportedPayMethods = arrayListOf("VISA", "KNET", "MASTERCARD")
        /// VISA, MASTERCARD,KNET,OMAN_NET,MADA,GOOGLE_PAY, MEEZA,SAMSUNG_PAY,AMERICAN_EXPRESS,FAWRY,BENEFIT
        sdkSession?.setSupportedPaymentMethods(supportedPayMethods)//** Optional ** you can pass which SupportedPaymentMethods[VISA/MASTERCARD/MADA/etc]

        /**
         * Use this method where ever you want to show TAP SDK Main Screen.
         * This method must be called after you configured SDK as above
         * This method will be used in case of you are not using TAP PayButton in your activity.
         */
        sdkSession?.start(this)
    }

    private fun getCustomer(): Customer? {
        // test customer id cus_Kh1b4220191939i1KP2506448
        //  cus_TS04A1220231224Hi4y2611346
//        val customer: Customer? =
//            if (settingsManager != null) settingsManager?.getCustomer() else null
        val phoneNumber = PhoneNumber("965", "51234567")
        return Customer.CustomerBuilder(null).email("test@test.com")
            .firstName("test")
            .lastName("test").metadata("")
            .phone(PhoneNumber(phoneNumber!!.countryCode, phoneNumber.number))
            .middleName("test").build()
    }

    private fun configureSDKMode() {
        /**
         * You have to choose only one Mode of the following modes:
         * Note:-
         * - In case of using PayButton, then don't call sdkSession.start(this); because the SDK will start when user clicks the tap pay button.
         */
        /**
         * - Start using  SDK features through SDK main activity (With Tap CARD FORM)
         */
        startSDKUI()
    }

    private fun startSDKUI() {
        if (sdkSession != null) {
            val trx_mode =
                TransactionMode.PURCHASE
            // set transaction mode [TransactionMode.PURCHASE - TransactionMode.AUTHORIZE_CAPTURE - TransactionMode.SAVE_CARD - TransactionMode.TOKENIZE_CARD ]
            sdkSession!!.transactionMode = trx_mode //** Required **
            // if you are not using tap button then start SDK using the following call
            //sdkSession.start(this);
        }
    }

    private fun startSDK() {
        /**
         * Required step.
         * Configure SDK with your Secret API key and App Bundle name registered with tap company.
         */
        configureApp()

        configureSDKThemeObject()
        /**
         * Required step.
         * Configure SDK Session with all required data.
         */
        configureSDKSession()
        /**
         * Required step.
         * Choose between different SDK modes
         */
        configureSDKMode()
        /**
         * If you included Tap Pay Button then configure it first, if not then ignore this step.
         */

    }


    private fun observer() {

        model.responsePlaceOrder.observe(this) {
            showToast(it.message.toString())
            successDialog(it.data!!)
            /* */
        }
        model.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()

            }
        }
        model.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
        viewModel.addMoneyToWalletApiResponse.observe(this) {
            showSuccessDialog(title = getString(R.string.money_added_into_wallet)) {
                startActivity(Intent(this, WalletActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                })
            }
        }

        viewModel.getWalletHistoryApiResponse.observe(this) {
            binding.tvAvailableBalance.isVisible = true
            binding.tvAvailableBalance.text =
                if (it.data?.balance == null) " Available Balance KWD 0" else "Available Balance KWD " + it.data.balance.toString()
        }


        viewModel.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()

            }
        }
        viewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }

    override fun paymentSucceed(charge: Charge) {

        if (intent.hasExtra("addMoneyToWallet")) {
            viewModel.addMoneyToWalletApi(
                sharedPreference.accessToken,
                request = AddMoneyToWalletRequest(
                    amount = intent.getStringExtra("amount")?.toDouble() ?: 0.0,
                    paymentMethod = "card"
                ),
            )

        } else {
            modelData?.transactionId = charge.id.toString()
            model.httpPlaceOrder(SharedPreference.get(this).accessToken, modelData!!)
        }
    }

    override fun paymentFailed(charge: Charge?) {
        showToast("Error")
    }

    override fun authorizationSucceed(authorize: Authorize) {

    }

    override fun authorizationFailed(authorize: Authorize?) {

    }

    override fun cardSaved(charge: Charge) {

    }

    override fun cardSavingFailed(charge: Charge) {

    }

    override fun cardTokenizedSuccessfully(token: Token) {

    }

    override fun cardTokenizedSuccessfully(token: Token, saveCardEnabled: Boolean) {

    }

    override fun savedCardsList(cardsList: CardsList) {

    }

    override fun sdkError(goSellError: GoSellError?) {

    }

    override fun sessionIsStarting() {

    }

    override fun sessionHasStarted() {

    }

    override fun sessionCancelled() {

    }

    override fun sessionFailedToStart() {

    }

    override fun invalidCardDetails() {

    }

    override fun backendUnknownError(message: String?) {

    }

    override fun invalidTransactionMode() {

    }

    override fun invalidCustomerID() {

    }

    override fun userEnabledSaveCardOption(saveCardEnabled: Boolean) {

    }

    override fun asyncPaymentStarted(charge: Charge) {

    }

    override fun paymentInitiated(charge: Charge?) {

    }

    override fun googlePayFailed(error: String?) {

    }


    fun successDialog(data: ResponseOrderPlace.Data) {

        val dialog = BottomSheetDialog(this, R.style.AppBottomSheetDialogTheme)
        val bindingBottomDate = OrderPlaceSheetBinding.inflate(LayoutInflater.from(this))
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setContentView(bindingBottomDate.root)
        dialog.behavior?.isDraggable = false
        dialog.behavior?.isHideable = false
        dialog.behavior?.isFitToContents = true
        dialog.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.setOnDismissListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finishAffinity()
        }
        dialog.setCanceledOnTouchOutside(false)
        bindingBottomDate.txtOrderId.text = "#${data.orderId}"
        bindingBottomDate.txtDateTime.text =
            data.deliveryDate.toString().toFormattedDate2() + " | ${
                data.timeSlot.toString().replace("-", " to ").replace(":00", "")
            }"
        bindingBottomDate.userName.text = data.address?.recipientName.toString()
        bindingBottomDate.to.text = data.cardMessage?.to.toString()
        bindingBottomDate.from.text = data.cardMessage?.from.toString()
        bindingBottomDate.msg.text = data.cardMessage?.additionalMessage.toString()
        bindingBottomDate.txtTotalAmount.text = "KWD " + data.price.toString()

        bindingBottomDate.address.text =
            data.address?.houseNo + "," + data.address?.area + "," + data.address?.street
        bindingBottomDate.rvItems.adapter = ItemAdapter(data.cartItems ?: arrayListOf())
        bindingBottomDate.remove.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()

    }

}