package com.app.samplebillingapp.billing


/**
Created by Adnan Chohan on 25/02/2026.
 */
import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class BillingManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // Product IDs - Define these in Play Console
    companion object {
        const val MONTHLY_SUBS = "subs_monthly"
        const val YEARLY_SUBS = "subs_yearly"
        const val LIFETIME_ONE_TIME = "lifetime_premium"
    }

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                scope.launch { handlePurchase(purchase) }
            }
        }
    }

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    private val _productDetails = MutableStateFlow<List<ProductDetails>>(emptyList())
    val productDetails: StateFlow<List<ProductDetails>> = _productDetails

    private val _isPremiumUser = MutableStateFlow(false)
    val isPremiumUser: StateFlow<Boolean> = _isPremiumUser

    init {
        startConnection()
    }

    fun startConnection() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProducts()
                    checkCurrentPurchases()
                }
            }
            override fun onBillingServiceDisconnected() {
                // Logic to retry connection if needed
            }
        })
    }

    private fun queryProducts() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder().setProductId(MONTHLY_SUBS).setProductType(BillingClient.ProductType.SUBS).build(),
            QueryProductDetailsParams.Product.newBuilder().setProductId(YEARLY_SUBS).setProductType(BillingClient.ProductType.SUBS).build(),
            QueryProductDetailsParams.Product.newBuilder().setProductId(LIFETIME_ONE_TIME).setProductType(BillingClient.ProductType.INAPP).build()
        )

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        billingClient.queryProductDetailsAsync(params) { _, result ->
            _productDetails.value = result.productDetailsList ?: emptyList()
        }
    }

    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails) {
        val billingFlowParams = BillingFlowParams.newBuilder().apply {
            setProductDetailsParamsList(listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    // For subs, usually you pick the first offer
                    .apply { productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken?.let { setOfferToken(it) } }
                    .build()
            ))
        }.build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    private suspend fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(acknowledgeParams) { result ->
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isPremiumUser.value = true
                    }
                }
            } else {
                _isPremiumUser.value = true
            }
        }
    }

    /**
     * Helper method to check if user has active purchase.
     * Call this from MainActivity.
     */
    fun checkCurrentPurchases() {
        // Check Subscriptions
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { _, purchases ->
            if (purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
                _isPremiumUser.value = true
            }
        }
        // Check One-time
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { _, purchases ->
            if (purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
                _isPremiumUser.value = true
            }
        }
    }
}