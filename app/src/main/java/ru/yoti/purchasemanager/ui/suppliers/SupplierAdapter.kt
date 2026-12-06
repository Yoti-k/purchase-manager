package ru.yoti.purchasemanager.ui.suppliers

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Supplier

class SupplierAdapter(
    private val onEditClick: (Supplier) -> Unit,
    private val onDeleteClick: (Supplier) -> Unit
) : RecyclerView.Adapter<SupplierAdapter.SupplierViewHolder>() {
    private var suppliers = emptyList<Supplier>()
    fun updateSuppliers(values: List<Supplier>) { suppliers = values; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupplierViewHolder {
        return SupplierViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_supplier, parent, false))
    }
    override fun onBindViewHolder(holder: SupplierViewHolder, position: Int) {
        val s = suppliers[position]
        holder.name.text = s.name
        holder.details.text = "ИНН: ${s.inn.ifBlank { "—" }}\nТелефон: ${s.phone}\nEmail: ${s.email}\nАдрес: ${s.address}\nРейтинг: ${s.rating} / 5"
        holder.edit.setOnClickListener { onEditClick(s) }
        holder.delete.setOnClickListener { onDeleteClick(s) }
    }
    override fun getItemCount() = suppliers.size

    class SupplierViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.supplier_name)
        val details: TextView = view.findViewById(R.id.supplier_details)
        val edit: Button = view.findViewById(R.id.edit_supplier_button)
        val delete: Button = view.findViewById(R.id.delete_supplier_button)
    }
}
