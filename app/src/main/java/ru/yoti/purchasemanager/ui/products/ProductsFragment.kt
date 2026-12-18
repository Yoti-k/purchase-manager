package ru.yoti.purchasemanager.ui.products

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import ru.yoti.purchasemanager.data.local.entity.Product
import ru.yoti.purchasemanager.data.remote.ProductGuruApi
import ru.yoti.purchasemanager.data.remote.ProductLookupResult
import ru.yoti.purchasemanager.notifications.ExpirationNotificationHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProductsFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private var barcodeFieldForScan: EditText? = null
    private var activeProductForm: View? = null
    private var pendingCameraFile: File? = null

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                launchCameraCapture()
            } else {
                Toast.makeText(requireContext(), getString(R.string.camera_permission_required), Toast.LENGTH_LONG).show()
            }
        }

    private val photoPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) saveSelectedPhoto(uri)
    }

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = pendingCameraFile

        // Некоторые приложения камеры возвращают RESULT_CANCELED,
        // даже если фотография уже была записана в переданный файл.
        val photoWasSaved = file != null &&
            file.exists() &&
            file.length() > 0L &&
            BitmapFactory.decodeFile(file.absolutePath) != null

        if (photoWasSaved) {
            showPhotoInForm(file!!.absolutePath)
        } else {
            file?.takeIf { it.exists() }?.delete()
            if (!success) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.photo_capture_cancelled),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.photo_save_error, getString(R.string.photo_read_error)),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        pendingCameraFile = null
    }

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
                .setPrompt(getString(R.string.scanner_prompt))
                .setBeepEnabled(true)
                .setOrientationLocked(false)
                .initiateScan()
        }

        val lookupButton = form.findViewById<Button>(R.id.lookup_product_button)
        val apiStatus = form.findViewById<TextView>(R.id.product_api_status)
        lookupButton.setOnClickListener { searchProductByBarcode(form, lookupButton, apiStatus) }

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
            if (currentDate.isNotBlank()) {
                try {
                    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    formatter.isLenient = false
                    formatter.parse(currentDate)?.let { calendar.time = it }
                } catch (_: Exception) {
                    // При неверной дате открываем календарь на сегодняшнем числе.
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
        form.findViewById<Button>(R.id.take_product_photo_button).setOnClickListener { openCamera() }
        form.findViewById<Button>(R.id.select_product_photo_button).setOnClickListener {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        form.findViewById<Button>(R.id.remove_product_photo_button).setOnClickListener {
            clearPhotoInForm()
        }
        product?.photoPath?.takeIf { it.isNotBlank() }?.let { showPhotoInForm(it) }

        form.findViewById<EditText>(R.id.edit_product_min_stock).setText(product?.minStock?.toString() ?: "0")
        return form
    }

    private fun openCamera() {
        val permission = android.Manifest.permission.CAMERA
        if (ContextCompat.checkSelfPermission(requireContext(), permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(permission)
            return
        }
        launchCameraCapture()
    }

    private fun launchCameraCapture() {
        try {
            val directory = File(requireContext().filesDir, "product_photos")
            if (!directory.exists()) directory.mkdirs()
            val photoFile = File(directory, "product_${System.currentTimeMillis()}.jpg")
            pendingCameraFile = photoFile
            val photoUri = FileProvider.getUriForFile(
                requireContext(),
                "ru.yoti.purchasemanager.fileprovider",
                photoFile
            )
            takePhoto.launch(photoUri)
        } catch (exception: Exception) {
            Toast.makeText(requireContext(), getString(R.string.camera_open_error, exception.localizedMessage.orEmpty()), Toast.LENGTH_LONG).show()
        }
    }

    private fun saveSelectedPhoto(uri: Uri) {
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val savedPath = withContext(Dispatchers.IO) {
                    val directory = File(appContext.filesDir, "product_photos")
                    if (!directory.exists()) directory.mkdirs()
                    val destination = File(directory, "product_${System.currentTimeMillis()}.jpg")
                    appContext.contentResolver.openInputStream(uri).use { input ->
                        if (input == null) throw IllegalStateException(appContext.getString(R.string.photo_read_error))
                        destination.outputStream().use { output -> input.copyTo(output) }
                    }
                    destination.absolutePath
                }
                showPhotoInForm(savedPath)
            } catch (exception: Exception) {
                Toast.makeText(requireContext(), getString(R.string.photo_save_error, exception.localizedMessage.orEmpty()), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showPhotoInForm(path: String) {
        val form = activeProductForm ?: return
        val preview = form.findViewById<ImageView>(R.id.product_photo_preview)
        val file = File(path)
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            if (bitmap != null) {
                preview.setImageBitmap(bitmap)
                preview.scaleType = ImageView.ScaleType.CENTER_CROP
                form.findViewById<EditText>(R.id.edit_product_photo).setText(file.absolutePath)
                form.findViewById<Button>(R.id.remove_product_photo_button).isEnabled = true
            }
        }
    }

    private fun clearPhotoInForm() {
        val form = activeProductForm ?: return
        form.findViewById<EditText>(R.id.edit_product_photo).setText("")
        form.findViewById<ImageView>(R.id.product_photo_preview).apply {
            setImageResource(android.R.drawable.ic_menu_camera)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        form.findViewById<Button>(R.id.remove_product_photo_button).isEnabled = false
    }

    private fun searchProductByBarcode(form: View, button: Button, status: TextView) {
        val barcode = form.findViewById<EditText>(R.id.edit_product_barcode).text.toString().trim()
        if (barcode.isBlank()) {
            status.visibility = View.VISIBLE
            status.setTextColor(Color.RED)
            status.text = getString(R.string.barcode_enter_first)
            return
        }

        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            button.isEnabled = false
            status.visibility = View.VISIBLE
            status.setTextColor(Color.DKGRAY)
            status.text = getString(R.string.barcode_searching, barcode)
            try {
                val result = withContext(Dispatchers.IO) { ProductGuruApi.findProduct(appContext, barcode) }
                when (result) {
                    is ProductLookupResult.Found -> {
                        val apiProduct = result.product
                        if (apiProduct.name.isNotBlank()) form.findViewById<EditText>(R.id.edit_product_name).setText(apiProduct.name)
                        if (apiProduct.category.isNotBlank()) form.findViewById<EditText>(R.id.edit_product_category).setText(apiProduct.category)
                        if (apiProduct.manufacturer.isNotBlank()) form.findViewById<EditText>(R.id.edit_product_manufacturer).setText(apiProduct.manufacturer)
                        if (apiProduct.description.isNotBlank()) form.findViewById<EditText>(R.id.edit_product_description).setText(apiProduct.description)
                        if (apiProduct.photoUrl.isNotBlank()) form.findViewById<EditText>(R.id.edit_product_photo).setText(apiProduct.photoUrl)
                        status.setTextColor(Color.rgb(27, 120, 55))
                        status.text = getString(R.string.productguru_found)
                    }
                    ProductLookupResult.NotFound -> {
                        status.setTextColor(Color.RED)
                        status.text = getString(R.string.productguru_not_found)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IllegalArgumentException) {
                status.setTextColor(Color.RED)
                status.text = exception.message ?: getString(R.string.barcode_check_error)
            } catch (exception: Exception) {
                status.setTextColor(Color.RED)
                val details = exception.localizedMessage?.takeIf { it.isNotBlank() } ?: getString(R.string.unexpected_error)
                status.text = getString(R.string.productguru_error, details)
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
            Toast.makeText(requireContext(), getString(R.string.product_required_fields), Toast.LENGTH_SHORT).show()
            return null
        }
        if (price == null || price < 0 || quantity == null || quantity < 0 || minStock == null || minStock < 0) {
            Toast.makeText(requireContext(), getString(R.string.product_numeric_fields), Toast.LENGTH_SHORT).show()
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
            .setTitle(if (product == null) getString(R.string.add_product_title) else getString(R.string.edit_product_title))
            .setView(form)
            .setPositiveButton(getString(R.string.save), null)
            .setNegativeButton(getString(R.string.cancel), null)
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
                    ExpirationNotificationHelper.scheduleExpirationCheckNow(context)
                    Toast.makeText(requireContext(), if (product == null) getString(R.string.product_added) else getString(R.string.product_updated), Toast.LENGTH_SHORT).show()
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
                Toast.makeText(requireContext(), getString(R.string.barcode_scanned), Toast.LENGTH_SHORT).show()
                activeProductForm?.let { form ->
                    searchProductByBarcode(
                        form,
                        form.findViewById(R.id.lookup_product_button),
                        form.findViewById(R.id.product_api_status)
                    )
                }
            } else {
                Toast.makeText(requireContext(), getString(R.string.scan_cancelled), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(requireContext()).setTitle(getString(R.string.delete_product_title))
            .setMessage(getString(R.string.confirm_delete_product, product.name))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                productAdapter.animateDelete(product, recyclerView) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        val appContext = requireContext().applicationContext
                        withContext(Dispatchers.IO) {
                            AppDatabase.getDatabase(appContext).productDao().deleteProduct(product)
                        }
                        loadProducts()
                    }
                }
            }.setNegativeButton(getString(R.string.cancel), null).show()
    }
}
