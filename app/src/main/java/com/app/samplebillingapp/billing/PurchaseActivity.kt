package com.app.samplebillingapp.billing


/**
Created by Adnan Chohan on 25/02/2026.
 */
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.app.samplebillingapp.R
import kotlinx.coroutines.launch

class PurchaseActivity : AppCompatActivity() {

    // In a real app, use Hilt/Koin to inject this. For simplicity:
    private lateinit var billingManager: BillingManager
    private lateinit var viewModel: PurchaseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase)

        billingManager = BillingManager(applicationContext)
        viewModel = PurchaseViewModel(billingManager)

        val btnMonthly = findViewById<Button>(R.id.btnMonthly)
        val btnYearly = findViewById<Button>(R.id.btnYearly)
        val btnLifetime = findViewById<Button>(R.id.btnLifetime)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.productDetails.collect { details ->
                    details.forEach { product ->
                        when (product.productId) {
                            BillingManager.MONTHLY_SUBS -> {
                                btnMonthly.text = "Monthly: ${product.subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice}"
                                btnMonthly.setOnClickListener { viewModel.buyProduct(this@PurchaseActivity, product) }
                            }
                            BillingManager.YEARLY_SUBS -> {
                                btnYearly.text = "Yearly: ${product.subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice}"
                                btnYearly.setOnClickListener { viewModel.buyProduct(this@PurchaseActivity, product) }
                            }
                            BillingManager.LIFETIME_ONE_TIME -> {
                                btnLifetime.text = "Lifetime: ${product.oneTimePurchaseOfferDetails?.formattedPrice}"
                                btnLifetime.setOnClickListener { viewModel.buyProduct(this@PurchaseActivity, product) }
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isPremium.collect { isPremium ->
                if (isPremium) {
                    Toast.makeText(this@PurchaseActivity, "Premium Active!", Toast.LENGTH_SHORT).show()
                    finish() // Close purchase screen if already premium
                }
            }
        }
    }
}