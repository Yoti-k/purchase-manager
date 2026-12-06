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

    private var purchases = listOf<Purchase>()

    fun updatePurchases(newPurchases: List<Purchase>) {
        purchases = newPurchases
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_purchase, parent, false)

        return PurchaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: PurchaseViewHolder, position: Int) {
        holder.bind(purchases[position])
    }

    override fun getItemCount(): Int {
        return purchases.size
    }

    inner class PurchaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val product: TextView = itemView.findViewById(R.id.purchase_product)
        private val supplier: TextView = itemView.findViewById(R.id.purchase_supplier)
        private val quantity: TextView = itemView.findViewById(R.id.purchase_quantity)
        private val totalPrice: TextView = itemView.findViewById(R.id.purchase_total_price)
        private val date: TextView = itemView.findViewById(R.id.purchase_date)
        private val status: TextView = itemView.findViewById(R.id.purchase_status)

        private val editButton: Button = itemView.findViewById(R.id.edit_purchase_button)
        private val deleteButton: Button = itemView.findViewById(R.id.delete_purchase_button)

        fun bind(purchase: Purchase) {
            product.text = "Товар: ${purchase.productName}"
            supplier.text = "Поставщик: ${purchase.supplierName}"
            quantity.text = "Количество: ${purchase.quantity}"
            totalPrice.text = "Стоимость: ${purchase.totalPrice} руб."
            date.text = "Дата: ${purchase.date}"
            status.text = "Статус: ${purchase.status}"

            editButton.setOnClickListener {
                onEditClick(purchase)
            }

            deleteButton.setOnClickListener {
                onDeleteClick(purchase)
            }
        }
    }
}