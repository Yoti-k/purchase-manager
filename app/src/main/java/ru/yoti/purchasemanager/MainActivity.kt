
package ru.yoti.purchasemanager

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import ru.yoti.purchasemanager.ui.products.ProductsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Настраиваем отступы для системных панелей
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

        // Получаем нижнюю панель навигации
        bottomNavigation = findViewById(R.id.bottom_navigation)

        // Восстанавливаем выбранный раздел или открываем главную
        val selectedItem = savedInstanceState?.getInt(STATE_SELECTED_ITEM)
            ?: R.id.navigation_home

        bottomNavigation.selectedItemId = selectedItem

        // Обрабатываем переключение разделов
        bottomNavigation.setOnItemSelectedListener { item ->
            showSection(item.itemId)
            true
        }

        // Открываем нужный раздел
        showSection(selectedItem)
    }

    // Переключение между разделами приложения
    private fun showSection(itemId: Int) {

        val section = when (itemId) {

            // Раздел товаров — отдельный фрагмент
            R.id.navigation_products -> ProductsFragment()

            // Раздел закупок
            R.id.navigation_purchases -> SectionFragment.newInstance(
                getString(R.string.purchases_title),
                getString(R.string.purchases_description)
            )

            // Раздел поставщиков
            R.id.navigation_suppliers -> SectionFragment.newInstance(
                getString(R.string.suppliers_title),
                getString(R.string.suppliers_description)
            )

            // Раздел профиля
            R.id.navigation_profile -> SectionFragment.newInstance(
                getString(R.string.profile_title),
                getString(R.string.profile_description)
            )

            // Главная страница
            else -> SectionFragment.newInstance(
                getString(R.string.home_title),
                getString(R.string.home_description)
            )
        }

        // Заменяем текущий фрагмент
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, section)
            .commit()
    }

    // Сохраняем выбранный раздел при пересоздании Activity
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(
            STATE_SELECTED_ITEM,
            bottomNavigation.selectedItemId
        )

        super.onSaveInstanceState(outState)
    }

    // Возвращаемся на главную при нажатии кнопки "Назад"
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
