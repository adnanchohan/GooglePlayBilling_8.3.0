package com.app.samplebillingapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.app.samplebillingapp.billing.BillingManager
import com.app.samplebillingapp.billing.PurchaseActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var billingManager: BillingManager
    private val TAG: String = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val button = findViewById<Button>(R.id.btn)
        button.setOnClickListener {
            startActivity(Intent(this, PurchaseActivity::class.java))
        }

        billingManager = BillingManager(applicationContext)

        lifecycleScope.launch {
            billingManager.isPremiumUser.collect { isPremium ->
                Log.d(TAG, "onCreate: isPremium: $isPremium")
            }
        }
    }
}