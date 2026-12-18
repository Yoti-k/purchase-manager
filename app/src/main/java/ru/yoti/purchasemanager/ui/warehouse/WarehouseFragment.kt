package ru.yoti.purchasemanager.ui.warehouse

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import ru.yoti.purchasemanager.data.local.entity.Warehouse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WarehouseFragment : Fragment() {

    private lateinit var adapter: WarehouseAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_warehouse, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = WarehouseAdapter(
            onEditClick = { item -> showWarehouseDialog(item) },
            onDeleteClick = { item -> showDeleteDialog(item) }
        )

        recyclerView = view.findViewById(R.id.warehouse_recycler_view)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@WarehouseFragment.adapter
        }

        view.findViewById<Button>(R.id.add_warehouse_button).setOnClickListener {
            showWarehouseDialog()
        }

        loadItems()
    }

    private fun loadItems() {
        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                database.warehouseDao().getAllWarehouses()
            }
            adapter.updateItems(items)
        }
    }

    private fun showWarehouseDialog(item: Warehouse? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_warehouse, null)
        val productInput = dialogView.findViewById<EditText>(R.id.edit_warehouse_product)
        val quantityInput = dialogView.findViewById<EditText>(R.id.edit_warehouse_quantity)

        item?.let {
            productInput.setText(it.productName)
            quantityInput.setText(it.quantity.toString())
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (item == null) "Добавить остаток" else "Изменить остаток")
            .setView(dialogView)
            .setNegativeButton("Отмена", null)
            .setPositiveButton(if (item == null) "Добавить" else "Сохранить", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val productName = productInput.text.toString().trim()
                val quantity = quantityInput.text.toString().toIntOrNull()

                if (productName.isEmpty()) {
                    productInput.error = "Введите название товара"
                    return@setOnClickListener
                }
                if (quantity == null || quantity < 0) {
                    quantityInput.error = "Количество не может быть отрицательным"
                    return@setOnClickListener
                }

                val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                    .format(Date())
                val warehouse = Warehouse(
                    id = item?.id ?: 0,
                    productName = productName,
                    quantity = quantity,
                    lastUpdated = date
                )
                saveItem(warehouse, item != null)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun saveItem(item: Warehouse, isEditing: Boolean) {
        val database = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (isEditing) database.warehouseDao().updateWarehouse(item)
                else database.warehouseDao().insertWarehouse(item)
            }
            Toast.makeText(
                requireContext(),
                if (isEditing) "Остаток обновлён" else "Остаток добавлен",
                Toast.LENGTH_SHORT
            ).show()
            loadItems()
        }
    }

    private fun showDeleteDialog(item: Warehouse) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление записи")
            .setMessage("Удалить остаток товара «${item.productName}»?")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Удалить") { _, _ -> deleteItem(item) }
            .show()
    }

    private fun deleteItem(item: Warehouse) {
        adapter.animateDelete(item, recyclerView) {
            val appContext = requireContext().applicationContext
            viewLifecycleOwner.lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    AppDatabase.getDatabase(appContext).warehouseDao().deleteWarehouse(item)
                }
                Toast.makeText(requireContext(), "Запись удалена", Toast.LENGTH_SHORT).show()
                loadItems()
            }
        }
    }
}
