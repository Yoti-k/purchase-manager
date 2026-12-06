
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

    private var suppliers: List<Supplier> = emptyList()

    fun updateSuppliers(newSuppliers: List<Supplier>) {
        suppliers = newSuppliers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SupplierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_supplier, parent, false)

        return SupplierViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SupplierViewHolder,
        position: Int
    ) {
        val supplier = suppliers[position]

        holder.name.text = supplier.name
        holder.phone.text = "Телефон: ${supplier.phone}"
        holder.address.text = "Адрес: ${supplier.address}"
        holder.email.text = "Email: ${supplier.email}"

        holder.editButton.setOnClickListener {
            onEditClick(supplier)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(supplier)
        }
    }

    override fun getItemCount(): Int = suppliers.size

    class SupplierViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val name: TextView = itemView.findViewById(R.id.supplier_name)
        val phone: TextView = itemView.findViewById(R.id.supplier_phone)
        val address: TextView = itemView.findViewById(R.id.supplier_address)
        val email: TextView = itemView.findViewById(R.id.supplier_email)

        val editButton: Button =
            itemView.findViewById(R.id.edit_supplier_button)

        val deleteButton: Button =
            itemView.findViewById(R.id.delete_supplier_button)
    }
}
