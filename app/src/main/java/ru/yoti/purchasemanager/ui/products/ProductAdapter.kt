package ru.yoti.purchasemanager.ui.products

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Product

class ProductAdapter(
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    private var products = listOf<Product>()
    fun updateProducts(newProducts: List<Product>) { products = newProducts; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val p = products[position]
        holder.name.text = p.name
        holder.details.text = "Артикул: ${p.article.ifBlank { "—" }} | ШК: ${p.barcode.ifBlank { "—" }}\nКатегория: ${p.category}\nПроизводитель: ${p.manufacturer.ifBlank { "—" }}\nОписание: ${p.description.ifBlank { "—" }}\nЦена: ${p.price} руб. | Количество: ${p.quantity}\nСрок годности: ${p.expirationDate.ifBlank { "—" }}\nФото: ${p.photoPath.ifBlank { "не указано" }}\nМинимальный остаток: ${p.minStock}"
        holder.edit.setOnClickListener { onEditClick(p) }
        holder.delete.setOnClickListener { onDeleteClick(p) }
    }
    override fun getItemCount() = products.size

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.product_name)
        val details: TextView = view.findViewById(R.id.product_details)
        val edit: Button = view.findViewById(R.id.edit_product_button)
        val delete: Button = view.findViewById(R.id.delete_product_button)
    }
}
