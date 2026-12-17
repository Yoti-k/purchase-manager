package ru.yoti.purchasemanager

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import ru.yoti.purchasemanager.notifications.ExpirationNotificationHelper
import ru.yoti.purchasemanager.ui.profile.ProfileFragment
import ru.yoti.purchasemanager.ui.products.ProductsFragment
import ru.yoti.purchasemanager.ui.purchases.PurchasesFragment
import ru.yoti.purchasemanager.ui.suppliers.SuppliersFragment
import ru.yoti.purchasemanager.ui.warehouse.WarehouseFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                ExpirationNotificationHelper.scheduleExpirationChecks(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ExpirationNotificationHelper.createNotificationChannel(this)
        setupExpirationNotifications()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        bottomNavigation = findViewById(R.id.bottom_navigation)
        val selectedItem = savedInstanceState?.getInt(STATE_SELECTED_ITEM)
            ?: R.id.navigation_home

        bottomNavigation.setOnItemSelectedListener { item ->
            showSection(item.itemId)
            true
        }

        bottomNavigation.selectedItemId = selectedItem
        showSection(selectedItem)
    }

    private fun setupExpirationNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            ExpirationNotificationHelper.scheduleExpirationChecks(this)
        }
    }

    private fun showSection(itemId: Int) {
        val section = when (itemId) {
            R.id.navigation_products -> ProductsFragment()
            R.id.navigation_suppliers -> SuppliersFragment()
            R.id.navigation_purchases -> PurchasesFragment()
            R.id.navigation_profile -> ProfileFragment()
            else -> WarehouseFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, section)
            .commit()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_SELECTED_ITEM, bottomNavigation.selectedItemId)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Use the system back dispatcher in a future navigation implementation")
    override fun onBackPressed() {
        if (bottomNavigation.selectedItemId != R.id.navigation_home) {
            bottomNavigation.selectedItemId = R.id.navigation_home
        } else {
            super.onBackPressed()
        }
    }

    companion object {
        private const val STATE_SELECTED_ITEM = "selected_navigation_item"
    }
}
