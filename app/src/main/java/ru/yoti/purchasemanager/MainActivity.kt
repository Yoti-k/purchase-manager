package ru.yoti.purchasemanager

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bottomNavigation = findViewById(R.id.bottom_navigation)
        val selectedItem = savedInstanceState?.getInt(STATE_SELECTED_ITEM) ?: R.id.navigation_home
        bottomNavigation.selectedItemId = selectedItem

        bottomNavigation.setOnItemSelectedListener { item ->
            showSection(item.itemId)
            true
        }
        showSection(selectedItem)
    }

    private fun showSection(itemId: Int) {
        val section = when (itemId) {
            R.id.navigation_products -> SectionFragment.newInstance(
                getString(R.string.products_title), getString(R.string.products_description)
            )
            R.id.navigation_purchases -> SectionFragment.newInstance(
                getString(R.string.purchases_title), getString(R.string.purchases_description)
            )
            R.id.navigation_suppliers -> SectionFragment.newInstance(
                getString(R.string.suppliers_title), getString(R.string.suppliers_description)
            )
            R.id.navigation_profile -> SectionFragment.newInstance(
                getString(R.string.profile_title), getString(R.string.profile_description)
            )
            else -> SectionFragment.newInstance(
                getString(R.string.home_title), getString(R.string.home_description)
            )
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
