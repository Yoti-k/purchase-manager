package ru.yoti.purchasemanager.ui.purchases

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
import ru.yoti.purchasemanager.data.local.entity.Purchase

class PurchasesFragment : Fragment() {
    private lateinit var adapter: PurchaseAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_purchases, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = PurchaseAdapter({ showPurchaseDialog(it) }, { showDeleteDialog(it) })
        recyclerView = view.findViewById(R.id.purchases_recycler_view)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PurchasesFragment.adapter
        }
        view.findViewById<Button>(R.id.add_purchase_button).setOnClickListener { showPurchaseDialog() }
        loadPurchases()
    }

    private fun showPurchaseDialog(purchase: Purchase? = null) {
        val form = layoutInflater.inflate(R.layout.dialog_add_purchase, null)
        fun field(id: Int) = form.findViewById<EditText>(id)
        field(R.id.edit_purchase_product).setText(purchase?.productName.orEmpty())
        field(R.id.edit_purchase_supplier).setText(purchase?.supplierName.orEmpty())
        field(R.id.edit_purchase_date).setText(purchase?.date.orEmpty())
        field(R.id.edit_purchase_quantity).setText(purchase?.quantity?.toString().orEmpty())
        field(R.id.edit_purchase_unit_price).setText(purchase?.unitPrice?.toString().orEmpty())
        field(R.id.edit_purchase_total_price).setText(purchase?.totalPrice?.toString().orEmpty())
        field(R.id.edit_purchase_invoice_number).setText(purchase?.invoiceNumber.orEmpty())
        field(R.id.edit_purchase_delivery_date).setText(purchase?.deliveryDate.orEmpty())
        field(R.id.edit_purchase_status).setText(purchase?.status.orEmpty())

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (purchase == null) getString(R.string.add_purchase_title) else getString(R.string.edit_purchase_title))
            .setView(form).setNegativeButton(getString(R.string.cancel), null).setPositiveButton(getString(R.string.save), null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val product = field(R.id.edit_purchase_product).text.toString().trim()
                val supplier = field(R.id.edit_purchase_supplier).text.toString().trim()
                val date = field(R.id.edit_purchase_date).text.toString().trim()
                val quantity = field(R.id.edit_purchase_quantity).text.toString().toIntOrNull()
                val unitPrice = field(R.id.edit_purchase_unit_price).text.toString().trim().replace(',', '.').toDoubleOrNull()
                val total = field(R.id.edit_purchase_total_price).text.toString().trim().replace(',', '.').toDoubleOrNull()
                if (product.isBlank() || supplier.isBlank() || date.isBlank()) {
                    Toast.makeText(requireContext(), getString(R.string.purchase_required_fields), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (quantity == null || quantity <= 0 || unitPrice == null || unitPrice < 0 || total == null || total < 0) {
                    Toast.makeText(requireContext(), getString(R.string.purchase_numeric_fields), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val value = Purchase(
                    id = purchase?.id ?: 0,
                    productName = product,
                    supplierName = supplier,
                    date = date,
                    quantity = quantity,
                    unitPrice = unitPrice,
                    totalPrice = total,
                    invoiceNumber = field(R.id.edit_purchase_invoice_number).text.toString().trim(),
                    deliveryDate = field(R.id.edit_purchase_delivery_date).text.toString().trim(),
                    status = field(R.id.edit_purchase_status).text.toString().trim()
                )
                savePurchase(value, purchase != null)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun savePurchase(value: Purchase, editing: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val dao = AppDatabase.getDatabase(requireContext()).purchaseDao()
                if (editing) dao.updatePurchase(value) else dao.insertPurchase(value)
            }
            Toast.makeText(requireContext(), if (editing) getString(R.string.purchase_updated) else getString(R.string.purchase_added), Toast.LENGTH_SHORT).show()
            loadPurchases()
        }
    }

    private fun loadPurchases() {
        viewLifecycleOwner.lifecycleScope.launch {
            val values = withContext(Dispatchers.IO) { AppDatabase.getDatabase(requireContext()).purchaseDao().getAllPurchases() }
            adapter.updatePurchases(values)
        }
    }

    private fun showDeleteDialog(value: Purchase) {
        AlertDialog.Builder(requireContext()).setTitle(getString(R.string.delete_purchase_title))
            .setMessage(getString(R.string.confirm_delete_purchase, value.productName))
            .setNegativeButton(getString(R.string.cancel), null).setPositiveButton(getString(R.string.delete)) { _, _ ->
                adapter.animateDelete(value, recyclerView) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        val appContext = requireContext().applicationContext
                        withContext(Dispatchers.IO) { AppDatabase.getDatabase(appContext).purchaseDao().deletePurchase(value) }
                        loadPurchases()
                    }
                }
            }.show()
    }
}
