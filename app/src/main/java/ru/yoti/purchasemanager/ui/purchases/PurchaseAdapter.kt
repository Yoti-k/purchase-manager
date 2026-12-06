package ru.yoti.purchasemanager.ui.purchases

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Purchase

class PurchaseAdapter(
    private val onEditClick: (Purchase) -> Unit,
    private val onDeleteClick: (Purchase) -> Unit
) : RecyclerView.Adapter<PurchaseAdapter.PurchaseViewHolder>() {
    private var purchases = emptyList<Purchase>()
    fun updatePurchases(values: List<Purchase>) { purchases = values; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseViewHolder {
        return PurchaseViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_purchase, parent, false))
    }
    override fun onBindViewHolder(holder: PurchaseViewHolder, position: Int) {
        val p = purchases[position]
        holder.product.text = "Товар: ${p.productName}"
        holder.details.text = "Поставщик: ${p.supplierName}\nДата закупки: ${p.date}\nКоличество: ${p.quantity}\nЦена за единицу: ${p.unitPrice} руб.\nОбщая сумма: ${p.totalPrice} руб.\nНомер счёта: ${p.invoiceNumber.ifBlank { "—" }}\nДата поставки: ${p.deliveryDate.ifBlank { "—" }}\nСтатус: ${p.status.ifBlank { "—" }}"
        holder.edit.setOnClickListener { onEditClick(p) }
        holder.delete.setOnClickListener { onDeleteClick(p) }
    }
    override fun getItemCount() = purchases.size

    class PurchaseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val product: TextView = view.findViewById(R.id.purchase_product)
        val details: TextView = view.findViewById(R.id.purchase_details)
        val edit: Button = view.findViewById(R.id.edit_purchase_button)
        val delete: Button = view.findViewById(R.id.delete_purchase_button)
    }
}
