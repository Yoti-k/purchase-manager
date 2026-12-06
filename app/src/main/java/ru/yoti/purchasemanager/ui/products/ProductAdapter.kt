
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

    // Обновляем список товаров
    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    // Создаём карточку товара
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)

        return ProductViewHolder(view)
    }

    // Заполняем карточку данными
    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {

        val product = products[position]

        holder.name.text = product.name
        holder.category.text = product.category
        holder.quantity.text = "Количество: ${product.quantity}"
        holder.price.text = "Цена: ${product.price} руб."

        // Обработка нажатия на изменение
        holder.editButton.setOnClickListener {
            onEditClick(product)
        }

        // Обработка нажатия на удаление
        holder.deleteButton.setOnClickListener {
            onDeleteClick(product)
        }
    }

    // Количество товаров
    override fun getItemCount(): Int {
        return products.size
    }

    // Хранит элементы карточки
    class ProductViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val name: TextView = itemView.findViewById(R.id.product_name)
        val category: TextView = itemView.findViewById(R.id.product_category)
        val quantity: TextView = itemView.findViewById(R.id.product_quantity)
        val price: TextView = itemView.findViewById(R.id.product_price)

        val editButton: Button = itemView.findViewById(R.id.edit_product_button)
        val deleteButton: Button = itemView.findViewById(R.id.delete_product_button)
    }
}
