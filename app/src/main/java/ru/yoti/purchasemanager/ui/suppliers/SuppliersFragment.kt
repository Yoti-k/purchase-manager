package ru.yoti.purchasemanager.ui.suppliers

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
import ru.yoti.purchasemanager.data.local.entity.Supplier

class SuppliersFragment : Fragment() {
    private lateinit var adapter: SupplierAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_suppliers, container, false)
        adapter = SupplierAdapter({ showSupplierDialog(it) }, { showDeleteDialog(it) })
        recyclerView = view.findViewById(R.id.suppliers_recycler_view)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SuppliersFragment.adapter
        }
        view.findViewById<Button>(R.id.add_supplier_button).setOnClickListener { showSupplierDialog() }
        loadSuppliers()
        return view
    }

    private fun showSupplierDialog(supplier: Supplier? = null) {
        val form = layoutInflater.inflate(R.layout.dialog_add_supplier, null)
        fun field(id: Int) = form.findViewById<EditText>(id)
        field(R.id.edit_supplier_name).setText(supplier?.name.orEmpty())
        field(R.id.edit_supplier_inn).setText(supplier?.inn.orEmpty())
        field(R.id.edit_supplier_phone).setText(supplier?.phone.orEmpty())
        field(R.id.edit_supplier_email).setText(supplier?.email.orEmpty())
        field(R.id.edit_supplier_address).setText(supplier?.address.orEmpty())
        field(R.id.edit_supplier_rating).setText(supplier?.rating?.toString() ?: "0")
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (supplier == null) getString(R.string.add_supplier_title) else getString(R.string.edit_supplier_title))
            .setView(form).setPositiveButton(getString(R.string.save), null).setNegativeButton(getString(R.string.cancel), null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = field(R.id.edit_supplier_name).text.toString().trim()
                val rating = field(R.id.edit_supplier_rating).text.toString().trim().replace(',', '.').toDoubleOrNull()
                if (name.isBlank()) { field(R.id.edit_supplier_name).error = getString(R.string.supplier_name_required); return@setOnClickListener }
                if (rating == null || rating !in 0.0..5.0) { field(R.id.edit_supplier_rating).error = getString(R.string.supplier_rating_invalid); return@setOnClickListener }
                val value = Supplier(
                    id = supplier?.id ?: 0,
                    name = name,
                    inn = field(R.id.edit_supplier_inn).text.toString().trim(),
                    phone = field(R.id.edit_supplier_phone).text.toString().trim(),
                    email = field(R.id.edit_supplier_email).text.toString().trim(),
                    address = field(R.id.edit_supplier_address).text.toString().trim(),
                    rating = rating
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val dao = AppDatabase.getDatabase(requireContext()).supplierDao()
                        if (supplier == null) dao.insertSupplier(value) else dao.updateSupplier(value)
                    }
                    loadSuppliers()
                    Toast.makeText(requireContext(), if (supplier == null) getString(R.string.supplier_added) else getString(R.string.supplier_updated), Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun loadSuppliers() {
        viewLifecycleOwner.lifecycleScope.launch {
            val values = withContext(Dispatchers.IO) { AppDatabase.getDatabase(requireContext()).supplierDao().getAllSuppliers() }
            adapter.updateSuppliers(values)
        }
    }

    private fun showDeleteDialog(supplier: Supplier) {
        AlertDialog.Builder(requireContext()).setTitle(getString(R.string.delete_supplier_title))
            .setMessage(getString(R.string.confirm_delete_supplier, supplier.name))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                adapter.animateDelete(supplier, recyclerView) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        val appContext = requireContext().applicationContext
                        withContext(Dispatchers.IO) { AppDatabase.getDatabase(appContext).supplierDao().deleteSupplier(supplier) }
                        loadSuppliers()
                    }
                }
            }.setNegativeButton(getString(R.string.cancel), null).show()
    }
}
