package ru.yoti.purchasemanager.ui.warehouse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Warehouse
import ru.yoti.purchasemanager.ui.common.CardAnimations

class WarehouseAdapter(
    private val onEditClick: (Warehouse) -> Unit,
    private val onDeleteClick: (Warehouse) -> Unit
) : RecyclerView.Adapter<WarehouseAdapter.WarehouseViewHolder>() {

    private var items: List<Warehouse> = emptyList()
    private val pendingAnimationIds = mutableSetOf<Int>()

    fun updateItems(newItems: List<Warehouse>) {
        pendingAnimationIds.clear()
        pendingAnimationIds.addAll(newItems.filter { newItem -> items.none { it.id == newItem.id } }.map { it.id })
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
        holder.quantity.text = holder.itemView.context.getString(R.string.warehouse_quantity, item.quantity)
        holder.lastUpdated.text = holder.itemView.context.getString(R.string.warehouse_last_updated, item.lastUpdated)
        holder.editButton.setOnClickListener { onEditClick(item) }
        holder.deleteButton.setOnClickListener { onDeleteClick(item) }
        if (pendingAnimationIds.remove(item.id)) {
            CardAnimations.show(holder.itemView)
        }
    }


    fun animateDelete(value: Warehouse, recyclerView: RecyclerView, onRemoved: () -> Unit) {
        val position = items.indexOfFirst { it.id == value.id }
        if (position < 0) {
            onRemoved()
            return
        }
        val finish = {
            val currentPosition = items.indexOfFirst { it.id == value.id }
            if (currentPosition >= 0) {
                items = items.toMutableList().also { it.removeAt(currentPosition) }
                notifyItemRemoved(currentPosition)
            }
            onRemoved()
        }
        val holder = recyclerView.findViewHolderForAdapterPosition(position)
        if (holder == null) finish() else CardAnimations.hide(holder.itemView, finish)
    }

    override fun onViewRecycled(holder: WarehouseViewHolder) {
        CardAnimations.reset(holder.itemView)
        super.onViewRecycled(holder)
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
