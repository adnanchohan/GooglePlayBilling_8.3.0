package com.app.samplebillingapp.billing

/**
Created by Adnan Chohan on 25/02/2026.
 */
import android.app.Activity
import androidx.lifecycle.ViewModel
import com.android.billingclient.api.ProductDetails
import kotlinx.coroutines.flow.StateFlow

class PurchaseViewModel(private val billingManager: BillingManager) : ViewModel() {

    val productDetails: StateFlow<List<ProductDetails>> = billingManager.productDetails
    val isPremium: StateFlow<Boolean> = billingManager.isPremiumUser

    fun buyProduct(activity: Activity, product: ProductDetails) {
        billingManager.launchPurchaseFlow(activity, product)
    }
}