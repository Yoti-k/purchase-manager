package ru.yoti.purchasemanager.ui.warehouse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Warehouse

class WarehouseAdapter(
    private val onEditClick: (Warehouse) -> Unit,
    private val onDeleteClick: (Warehouse) -> Unit
) : RecyclerView.Adapter<WarehouseAdapter.WarehouseViewHolder>() {

    private var items: List<Warehouse> = emptyList()

    fun updateItems(newItems: List<Warehouse>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WarehouseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_warehouse, parent, false)
        return WarehouseViewHolder(view)
    }

    override fun onBindViewHolder(holder: WarehouseViewHolder, position: Int) {
        val item = items[position]
        holder.productName.text = item.productName
        holder.quantity.text = "Количество: ${item.quantity}"
        holder.lastUpdated.text = "Обновлено: ${item.lastUpdated}"
        holder.editButton.setOnClickListener { onEditClick(item) }
        holder.deleteButton.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = items.size

    class WarehouseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val productName: TextView = itemView.findViewById(R.id.warehouse_product_name)
        val quantity: TextView = itemView.findViewById(R.id.warehouse_quantity)
        val lastUpdated: TextView = itemView.findViewById(R.id.warehouse_last_updated)
        val editButton: Button = itemView.findViewById(R.id.edit_warehouse_button)
        val deleteButton: Button = itemView.findViewById(R.id.delete_warehouse_button)
    }
}
