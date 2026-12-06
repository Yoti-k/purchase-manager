package ru.yoti.purchasemanager.ui.products

import android.content.Intent
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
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
    private var barcodeFieldForScan: EditText? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_products, container, false)
        recyclerView = view.findViewById(R.id.products_recycler_view)
        productAdapter = ProductAdapter(
            onEditClick = { showEditProductDialog(it) },
            onDeleteClick = { showDeleteConfirmation(it) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = productAdapter
        view.findViewById<Button>(R.id.add_product_button).setOnClickListener { showAddProductDialog() }
        loadProducts()
        return view
    }

    private fun loadProducts() {
        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val products = withContext(Dispatchers.IO) { database.productDao().getAllProducts() }
            productAdapter.updateProducts(products)
        }
    }

    private fun createProductForm(product: Product? = null): View {
        val form = layoutInflater.inflate(R.layout.dialog_add_product, null)
        form.findViewById<EditText>(R.id.edit_product_name).setText(product?.name.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_article).setText(product?.article.orEmpty())
        val barcodeField = form.findViewById<EditText>(R.id.edit_product_barcode)
        barcodeField.setText(product?.barcode.orEmpty())
        barcodeFieldForScan = barcodeField
        form.findViewById<Button>(R.id.scan_product_barcode_button).setOnClickListener {
            IntentIntegrator.forSupportFragment(this)
                .setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
                .setPrompt("Наведите камеру на штрих-код товара")
                .setBeepEnabled(true)
                .setOrientationLocked(false)
                .initiateScan()
        }
        form.findViewById<EditText>(R.id.edit_product_category).setText(product?.category.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_manufacturer).setText(product?.manufacturer.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_description).setText(product?.description.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_price).setText(product?.price?.toString().orEmpty())
        form.findViewById<EditText>(R.id.edit_product_quantity).setText(product?.quantity?.toString().orEmpty())
        form.findViewById<EditText>(R.id.edit_product_expiration_date).setText(product?.expirationDate.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_photo).setText(product?.photoPath.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_min_stock).setText(product?.minStock?.toString() ?: "0")
        return form
    }

    private fun readProduct(form: View, id: Int = 0): Product? {
        fun value(field: Int) = form.findViewById<EditText>(field).text.toString().trim()
        val name = value(R.id.edit_product_name)
        val category = value(R.id.edit_product_category)
        val price = value(R.id.edit_product_price).replace(',', '.').toDoubleOrNull()
        val quantity = value(R.id.edit_product_quantity).toIntOrNull()
        val minStock = value(R.id.edit_product_min_stock).toIntOrNull()
        if (name.isBlank() || category.isBlank()) {
            Toast.makeText(requireContext(), "Заполните наименование и категорию", Toast.LENGTH_SHORT).show()
            return null
        }
        if (price == null || price < 0 || quantity == null || quantity < 0 || minStock == null || minStock < 0) {
            Toast.makeText(requireContext(), "Проверьте цену, количество и минимальный остаток", Toast.LENGTH_SHORT).show()
            return null
        }
        return Product(
            id = id,
            name = name,
            article = value(R.id.edit_product_article),
            barcode = value(R.id.edit_product_barcode),
            category = category,
            manufacturer = value(R.id.edit_product_manufacturer),
            description = value(R.id.edit_product_description),
            price = price,
            quantity = quantity,
            expirationDate = value(R.id.edit_product_expiration_date),
            photoPath = value(R.id.edit_product_photo),
            minStock = minStock
        )
    }

    private fun showAddProductDialog() = showProductDialog(null)
    private fun showEditProductDialog(product: Product) = showProductDialog(product)

    private fun showProductDialog(product: Product?) {
        val form = createProductForm(product)
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (product == null) "Добавление товара" else "Редактирование товара")
            .setView(form).setPositiveButton("Сохранить", null).setNegativeButton("Отмена", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = readProduct(form, product?.id ?: 0) ?: return@setOnClickListener
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val dao = AppDatabase.getDatabase(requireContext()).productDao()
                        if (product == null) dao.insertProduct(value) else dao.updateProduct(value)
                    }
                    loadProducts()
                    Toast.makeText(requireContext(), if (product == null) "Товар добавлен" else "Товар обновлён", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    @Deprecated("Используется для получения результата сканирования ZXing")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val result: IntentResult? = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            if (result.contents != null) {
                barcodeFieldForScan?.setText(result.contents)
                Toast.makeText(requireContext(), "Штрих-код считан", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Сканирование отменено", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(requireContext()).setTitle("Удаление товара")
            .setMessage("Удалить товар «${product.name}»?")
            .setPositiveButton("Удалить") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) { AppDatabase.getDatabase(requireContext()).productDao().deleteProduct(product) }
                    loadProducts()
                }
            }.setNegativeButton("Отмена", null).show()
    }
}
