
package ru.yoti.purchasemanager.ui.suppliers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import ru.yoti.purchasemanager.data.local.entity.Supplier

class SuppliersFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var supplierAdapter: SupplierAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_suppliers,
            container,
            false
        )

        recyclerView = view.findViewById(R.id.suppliers_recycler_view)

        supplierAdapter = SupplierAdapter(
            onEditClick = { supplier ->
                showSupplierDialog(supplier)
            },
            onDeleteClick = { supplier ->
                showDeleteDialog(supplier)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = supplierAdapter

        val addButton = view.findViewById<Button>(
            R.id.add_supplier_button
        )

        addButton.setOnClickListener {
            showSupplierDialog()
        }

        loadSuppliers()

        return view
    }

    private fun showSupplierDialog(supplier: Supplier? = null) {

        val dialogView = layoutInflater.inflate(
            R.layout.dialog_add_supplier,
            null
        )

        val nameField = dialogView.findViewById<EditText>(
            R.id.edit_supplier_name
        )

        val phoneField = dialogView.findViewById<EditText>(
            R.id.edit_supplier_phone
        )

        val addressField = dialogView.findViewById<EditText>(
            R.id.edit_supplier_address
        )

        val emailField = dialogView.findViewById<EditText>(
            R.id.edit_supplier_email
        )

        if (supplier != null) {
            nameField.setText(supplier.name)
            phoneField.setText(supplier.phone)
            addressField.setText(supplier.address)
            emailField.setText(supplier.email)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(
                if (supplier == null) {
                    "Добавить поставщика"
                } else {
                    "Редактировать поставщика"
                }
            )
            .setView(dialogView)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val name = nameField.text.toString().trim()
                    val phone = phoneField.text.toString().trim()
                    val address = addressField.text.toString().trim()
                    val email = emailField.text.toString().trim()

                    if (name.isEmpty()) {
                        nameField.error = "Введите название поставщика"
                        return@setOnClickListener
                    }

                    if (supplier == null) {
                        saveSupplier(name, phone, address, email)
                    } else {
                        updateSupplier(
                            supplier,
                            name,
                            phone,
                            address,
                            email
                        )
                    }

                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    private fun saveSupplier(
        name: String,
        phone: String,
        address: String,
        email: String
    ) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.supplierDao().insertSupplier(
                    Supplier(
                        name = name,
                        phone = phone,
                        address = address,
                        email = email
                    )
                )
            }

            Toast.makeText(
                requireContext(),
                "Поставщик добавлен",
                Toast.LENGTH_SHORT
            ).show()

            loadSuppliers()
        }
    }

    private fun updateSupplier(
        supplier: Supplier,
        name: String,
        phone: String,
        address: String,
        email: String
    ) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.supplierDao().updateSupplier(
                    supplier.copy(
                        name = name,
                        phone = phone,
                        address = address,
                        email = email
                    )
                )
            }

            Toast.makeText(
                requireContext(),
                "Данные поставщика обновлены",
                Toast.LENGTH_SHORT
            ).show()

            loadSuppliers()
        }
    }

    private fun showDeleteDialog(supplier: Supplier) {

        AlertDialog.Builder(requireContext())
            .setTitle("Удаление поставщика")
            .setMessage(
                "Вы действительно хотите удалить поставщика «${supplier.name}»?"
            )
            .setPositiveButton("Удалить") { _, _ ->
                deleteSupplier(supplier)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun deleteSupplier(supplier: Supplier) {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            withContext(Dispatchers.IO) {
                database.supplierDao().deleteSupplier(supplier)
            }

            Toast.makeText(
                requireContext(),
                "Поставщик удалён",
                Toast.LENGTH_SHORT
            ).show()

            loadSuppliers()
        }
    }

    private fun loadSuppliers() {

        val database = AppDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            val suppliers = withContext(Dispatchers.IO) {
                database.supplierDao().getAllSuppliers()
            }

            supplierAdapter.updateSuppliers(suppliers)
        }
    }
}
