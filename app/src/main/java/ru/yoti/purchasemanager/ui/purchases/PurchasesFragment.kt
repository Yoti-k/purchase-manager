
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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_purchases, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(
            R.id.purchases_recycler_view
        )

        adapter = PurchaseAdapter(
            onEditClick = { purchase ->
                showPurchaseDialog(purchase)
            },
            onDeleteClick = { purchase ->
                showDeleteDialog(purchase)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<Button>(R.id.add_purchase_button)
            .setOnClickListener {
                showPurchaseDialog()
            }

        loadPurchases()
    }

    private fun loadPurchases() {
        viewLifecycleOwner.lifecycleScope.launch {
            val purchases = withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(requireContext())
                    .purchaseDao()
                    .getAllPurchases()
            }

            adapter.updatePurchases(purchases)
        }
    }

    private fun showPurchaseDialog(purchase: Purchase? = null) {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_add_purchase,
            null
        )

        val productInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_product
        )

        val supplierInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_supplier
        )

        val quantityInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_quantity
        )

        val priceInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_total_price
        )

        val dateInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_date
        )

        val statusInput = dialogView.findViewById<EditText>(
            R.id.edit_purchase_status
        )

        if (purchase != null) {
            productInput.setText(purchase.productName)
            supplierInput.setText(purchase.supplierName)
            quantityInput.setText(purchase.quantity.toString())
            priceInput.setText(purchase.totalPrice.toString())
            dateInput.setText(purchase.date)
            statusInput.setText(purchase.status)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(
                if (purchase == null) "Новая закупка"
                else "Редактирование закупки"
            )
            .setView(dialogView)
            .setNegativeButton("Отмена", null)
            .setPositiveButton(
                if (purchase == null) "Добавить" else "Сохранить",
                null
            )
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val product = productInput.text.toString().trim()
                    val supplier = supplierInput.text.toString().trim()
                    val quantity = quantityInput.text.toString().toIntOrNull()
                    val price = priceInput.text.toString().toDoubleOrNull()
                    val date = dateInput.text.toString().trim()
                    val status = statusInput.text.toString().trim()

                    if (product.isEmpty() || supplier.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "Укажи товар и поставщика",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    if (quantity == null || quantity <= 0) {
                        Toast.makeText(
                            requireContext(),
                            "Количество должно быть больше нуля",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    if (price == null || price < 0) {
                        Toast.makeText(
                            requireContext(),
                            "Укажи корректную стоимость",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    if (date.isEmpty() || status.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "Заполни дату и статус",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val newPurchase = Purchase(
                        id = purchase?.id ?: 0,
                        productName = product,
                        supplierName = supplier,
                        quantity = quantity,
                        totalPrice = price,
                        date = date,
                        status = status
                    )

                    savePurchase(newPurchase, purchase != null)
                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    private fun savePurchase(purchase: Purchase, isEditing: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val dao = AppDatabase.getDatabase(requireContext())
                    .purchaseDao()

                if (isEditing) {
                    dao.updatePurchase(purchase)
                } else {
                    dao.insertPurchase(purchase)
                }
            }

            Toast.makeText(
                requireContext(),
                if (isEditing) "Закупка обновлена"
                else "Закупка добавлена",
                Toast.LENGTH_SHORT
            ).show()

            loadPurchases()
        }
    }

    private fun showDeleteDialog(purchase: Purchase) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление закупки")
            .setMessage(
                "Удалить закупку товара «${purchase.productName}»?"
            )
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Удалить") { _, _ ->
                deletePurchase(purchase)
            }
            .show()
    }

    private fun deletePurchase(purchase: Purchase) {
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(requireContext())
                    .purchaseDao()
                    .deletePurchase(purchase)
            }

            Toast.makeText(
                requireContext(),
                "Закупка удалена",
                Toast.LENGTH_SHORT
            ).show()

            loadPurchases()
        }
    }
}
