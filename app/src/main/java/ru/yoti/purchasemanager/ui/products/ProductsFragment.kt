
package ru.yoti.purchasemanager.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import ru.yoti.purchasemanager.data.local.entity.Product

class ProductsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_products,
            container,
            false
        )

        recyclerView = view.findViewById(R.id.products_recycler_view)

        // Создаём адаптер с обработчиками кнопок
        productAdapter = ProductAdapter(
            onEditClick = { product ->
                showEditProductDialog(product)
            },
            onDeleteClick = { product ->
                showDeleteConfirmation(product)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = productAdapter

        val addButton: Button = view.findViewById(R.id.add_product_button)

        addButton.setOnClickListener {
            showAddProductDialog()
        }

        loadProducts()

        return view
    }

    // Загрузка товаров из базы данных
    private fun loadProducts() {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            val products = withContext(Dispatchers.IO) {
                database.productDao().getAllProducts()
            }

            productAdapter.updateProducts(products)
        }
    }

    // Создание полей формы
    private fun createProductForm(
        product: Product? = null
    ): View {

        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_product, null)

        val nameInput = dialogView.findViewById<EditText>(R.id.edit_product_name)
        val categoryInput = dialogView.findViewById<EditText>(R.id.edit_product_category)
        val quantityInput = dialogView.findViewById<EditText>(R.id.edit_product_quantity)
        val priceInput = dialogView.findViewById<EditText>(R.id.edit_product_price)

        // Если товар передан, заполняем поля его данными
        product?.let {
            nameInput.setText(it.name)
            categoryInput.setText(it.category)
            quantityInput.setText(it.quantity.toString())
            priceInput.setText(it.price.toString())
        }

        return dialogView
    }

    // Получение товара из формы
    private fun getProductFromForm(
        dialogView: View,
        productId: Int = 0
    ): Product? {

        val name = dialogView.findViewById<EditText>(R.id.edit_product_name)
            .text.toString().trim()

        val category = dialogView.findViewById<EditText>(R.id.edit_product_category)
            .text.toString().trim()

        val quantity = dialogView.findViewById<EditText>(R.id.edit_product_quantity)
            .text.toString().toIntOrNull()

        val price = dialogView.findViewById<EditText>(R.id.edit_product_price)
            .text.toString().trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (name.isEmpty() || category.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните название и категорию", Toast.LENGTH_SHORT).show()
            return null
        }

        if (quantity == null || quantity <= 0) {
            Toast.makeText(requireContext(), "Введите корректное количество", Toast.LENGTH_SHORT).show()
            return null
        }

        if (price == null || price < 0) {
            Toast.makeText(requireContext(), "Введите корректную цену", Toast.LENGTH_SHORT).show()
            return null
        }

        return Product(
            id = productId,
            name = name,
            category = category,
            quantity = quantity,
            price = price
        )
    }

    // Окно добавления товара
    private fun showAddProductDialog() {

        val dialogView = createProductForm()

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Добавление товара")
            .setView(dialogView)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                val product = getProductFromForm(dialogView)

                if (product != null) {
                    saveProduct(product)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    // Окно редактирования товара
    private fun showEditProductDialog(product: Product) {

        val dialogView = createProductForm(product)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Редактирование товара")
            .setView(dialogView)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                val updatedProduct = getProductFromForm(
                    dialogView,
                    product.id
                )

                if (updatedProduct != null) {
                    updateProduct(updatedProduct)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    // Подтверждение удаления
    private fun showDeleteConfirmation(product: Product) {

        AlertDialog.Builder(requireContext())
            .setTitle("Удаление товара")
            .setMessage("Вы действительно хотите удалить товар «${product.name}»?")
            .setPositiveButton("Удалить") { _, _ ->
                deleteProduct(product)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // Сохранение нового товара
    private fun saveProduct(product: Product) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.productDao().insertProduct(product)
            }

            loadProducts()

            Toast.makeText(
                requireContext(),
                "Товар добавлен",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Обновление существующего товара
    private fun updateProduct(product: Product) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.productDao().updateProduct(product)
            }

            loadProducts()

            Toast.makeText(
                requireContext(),
                "Товар обновлён",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Удаление товара
    private fun deleteProduct(product: Product) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.productDao().deleteProduct(product)
            }

            loadProducts()

            Toast.makeText(
                requireContext(),
                "Товар удалён",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
