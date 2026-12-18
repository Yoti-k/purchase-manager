package ru.yoti.purchasemanager.ui.products

import android.content.Intent
import android.graphics.Color
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.DatePickerDialog
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import ru.yoti.purchasemanager.data.local.entity.Product
import ru.yoti.purchasemanager.data.remote.ProductGuruApi
import ru.yoti.purchasemanager.data.remote.ProductLookupResult
import ru.yoti.purchasemanager.notifications.ExpirationNotificationHelper
import ru.yoti.purchasemanager.ui.products.ClosableCaptureActivity

class ProductsFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private var barcodeFieldForScan: EditText? = null
    private var activeProductForm: View? = null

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
        activeProductForm = form
        form.findViewById<EditText>(R.id.edit_product_name).setText(product?.name.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_article).setText(product?.article.orEmpty())
        val barcodeField = form.findViewById<EditText>(R.id.edit_product_barcode)
        barcodeField.setText(product?.barcode.orEmpty())
        barcodeFieldForScan = barcodeField

        form.findViewById<Button>(R.id.scan_product_barcode_button).setOnClickListener {
            IntentIntegrator.forSupportFragment(this)
                .setCaptureActivity(ClosableCaptureActivity::class.java)
                .setDesiredBarcodeFormats(listOf("EAN_13"))
                .setPrompt("Наведите камеру на обычный штрих-код EAN-13.")
                .setBeepEnabled(true)
                .setOrientationLocked(false)
                .initiateScan()
        }

        val lookupButton = form.findViewById<Button>(R.id.lookup_product_button)
        val apiStatus = form.findViewById<TextView>(R.id.product_api_status)
        lookupButton.setOnClickListener {
            searchProductByBarcode(form, lookupButton, apiStatus)
        }

        form.findViewById<EditText>(R.id.edit_product_category).setText(product?.category.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_manufacturer).setText(product?.manufacturer.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_description).setText(product?.description.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_price).setText(product?.price?.toString().orEmpty())
        form.findViewById<EditText>(R.id.edit_product_quantity).setText(product?.quantity?.toString().orEmpty())
        val expirationDateField = form.findViewById<EditText>(R.id.edit_product_expiration_date)
        expirationDateField.setText(product?.expirationDate.orEmpty())
        expirationDateField.setOnClickListener {
            val calendar = Calendar.getInstance()
            val currentDate = expirationDateField.text.toString().trim()

            // Если у товара уже указана дата, открываем календарь на ней.
            if (currentDate.isNotBlank()) {
                try {
                    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    formatter.isLenient = false
                    val parsedDate = formatter.parse(currentDate)
                    if (parsedDate != null) {
                        calendar.time = parsedDate
                    }
                } catch (_: Exception) {
                    // Если дата введена в старом или неверном формате, используем текущую.
                }
            }

            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    expirationDateField.setText(
                        String.format(Locale.getDefault(), "%02d.%02d.%04d", dayOfMonth, month + 1, year)
                    )
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        form.findViewById<EditText>(R.id.edit_product_photo).setText(product?.photoPath.orEmpty())
        form.findViewById<EditText>(R.id.edit_product_min_stock).setText(product?.minStock?.toString() ?: "0")
        return form
    }

    private fun searchProductByBarcode(form: View, button: Button, status: TextView) {
        val barcode = form.findViewById<EditText>(R.id.edit_product_barcode)
            .text.toString().trim()

        if (barcode.isBlank()) {
            status.visibility = View.VISIBLE
            status.setTextColor(Color.RED)
            status.text = "Сначала отсканируйте штрих-код камерой или введите его вручную."
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            button.isEnabled = false
            status.visibility = View.VISIBLE
            status.setTextColor(Color.DKGRAY)
            status.text = "Ищем штрих-код $barcode в каталоге ProductGuru..."
            try {
                val result = withContext(Dispatchers.IO) {
                    ProductGuruApi.findProduct(barcode)
                }

                when (result) {
                    is ProductLookupResult.Found -> {
                        val apiProduct = result.product
                        if (apiProduct.name.isNotBlank()) {
                            form.findViewById<EditText>(R.id.edit_product_name).setText(apiProduct.name)
                        }
                        if (apiProduct.category.isNotBlank()) {
                            form.findViewById<EditText>(R.id.edit_product_category).setText(apiProduct.category)
                        }
                        if (apiProduct.manufacturer.isNotBlank()) {
                            form.findViewById<EditText>(R.id.edit_product_manufacturer).setText(apiProduct.manufacturer)
                        }
                        if (apiProduct.description.isNotBlank()) {
                            form.findViewById<EditText>(R.id.edit_product_description).setText(apiProduct.description)
                        }
                        if (apiProduct.photoUrl.isNotBlank()) {
                            form.findViewById<EditText>(R.id.edit_product_photo).setText(apiProduct.photoUrl)
                        }
                        status.setTextColor(Color.rgb(27, 120, 55))
                        status.text = "Товар найден в ProductGuru. Данные подставлены в форму. Проверьте категорию, цену, количество и срок годности."
                    }

                    ProductLookupResult.NotFound -> {
                        status.setTextColor(Color.RED)
                        status.text = "В каталоге ProductGuru товар с таким штрих-кодом не найден. Можно заполнить карточку вручную."
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                status.setTextColor(Color.RED)
                status.text = exception.message ?: "Проверьте штрих-код EAN-13."
            } catch (exception: Exception) {
                status.setTextColor(Color.RED)
                val details = exception.localizedMessage?.takeIf { it.isNotBlank() } ?: exception.javaClass.simpleName
                status.text = "Ошибка ProductGuru: $details"
            } finally {
                button.isEnabled = true
            }
        }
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
            .setView(form)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnDismissListener {
            if (activeProductForm === form) {
                activeProductForm = null
                barcodeFieldForScan = null
            }
        }

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = readProduct(form, product?.id ?: 0) ?: return@setOnClickListener
                val context = requireContext().applicationContext
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val dao = AppDatabase.getDatabase(context).productDao()
                        if (product == null) dao.insertProduct(value) else dao.updateProduct(value)
                    }
                    loadProducts()
                    // Проверяем сроки сразу после сохранения, не ожидая суточного таймера.
                    ExpirationNotificationHelper.scheduleExpirationCheckNow(context)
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
                Toast.makeText(requireContext(), "Штрих-код считан. Ищем товар...", Toast.LENGTH_SHORT).show()

                // После сканирования сразу выполняем поиск; отдельное нажатие не требуется.
                val form = activeProductForm
                if (form != null) {
                    val lookupButton = form.findViewById<Button>(R.id.lookup_product_button)
                    val status = form.findViewById<TextView>(R.id.product_api_status)
                    searchProductByBarcode(form, lookupButton, status)
                }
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
                    withContext(Dispatchers.IO) {
                        AppDatabase.getDatabase(requireContext()).productDao().deleteProduct(product)
                    }
                    loadProducts()
                }
            }.setNegativeButton("Отмена", null).show()
    }
}
