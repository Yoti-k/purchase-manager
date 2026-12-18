package ru.yoti.purchasemanager.ui.suppliers

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Supplier
import ru.yoti.purchasemanager.ui.common.CardAnimations

class SupplierAdapter(
    private val onEditClick: (Supplier) -> Unit,
    private val onDeleteClick: (Supplier) -> Unit
) : RecyclerView.Adapter<SupplierAdapter.SupplierViewHolder>() {
    private var suppliers = emptyList<Supplier>()
    private val pendingAnimationIds = mutableSetOf<Int>()
    fun updateSuppliers(values: List<Supplier>) {
        pendingAnimationIds.clear()
        pendingAnimationIds.addAll(values.filter { newItem -> suppliers.none { it.id == newItem.id } }.map { it.id })
        suppliers = values
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupplierViewHolder {
        return SupplierViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_supplier, parent, false))
    }
    override fun onBindViewHolder(holder: SupplierViewHolder, position: Int) {
        val s = suppliers[position]
        holder.name.text = s.name
        holder.details.text = holder.itemView.context.getString(R.string.supplier_details, s.inn.ifBlank { "—" }, s.phone, s.email, s.address, s.rating)
        holder.edit.setOnClickListener { onEditClick(s) }
        holder.delete.setOnClickListener { onDeleteClick(s) }
        if (pendingAnimationIds.remove(s.id)) {
            CardAnimations.show(holder.itemView)
        }
    }

    fun animateDelete(value: Supplier, recyclerView: RecyclerView, onRemoved: () -> Unit) {
        val position = suppliers.indexOfFirst { it.id == value.id }
        if (position < 0) {
            onRemoved()
            return
        }
        val finish = {
            val currentPosition = suppliers.indexOfFirst { it.id == value.id }
            if (currentPosition >= 0) {
                suppliers = suppliers.toMutableList().also { it.removeAt(currentPosition) }
                notifyItemRemoved(currentPosition)
            }
            onRemoved()
        }
        val holder = recyclerView.findViewHolderForAdapterPosition(position)
        if (holder == null) finish() else CardAnimations.hide(holder.itemView, finish)
    }

    override fun onViewRecycled(holder: SupplierViewHolder) {
        CardAnimations.reset(holder.itemView)
        super.onViewRecycled(holder)
    }

    override fun getItemCount() = suppliers.size

    class SupplierViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.supplier_name)
        val details: TextView = view.findViewById(R.id.supplier_details)
        val edit: Button = view.findViewById(R.id.edit_supplier_button)
        val delete: Button = view.findViewById(R.id.delete_supplier_button)
    }
}
