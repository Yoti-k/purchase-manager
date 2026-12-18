package ru.yoti.purchasemanager.ui.products

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Product
import ru.yoti.purchasemanager.ui.common.CardAnimations
import java.io.File

class ProductAdapter(
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var products = listOf<Product>()
    private val pendingAnimationIds = mutableSetOf<Int>()

    fun updateProducts(newProducts: List<Product>) {
        val oldProducts = products
        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = oldProducts.size
            override fun getNewListSize() = newProducts.size
            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean =
                oldProducts[oldItemPosition].id == newProducts[newItemPosition].id
            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean =
                oldProducts[oldItemPosition] == newProducts[newItemPosition]
        })

        val insertedIds = mutableSetOf<Int>()
        for (position in newProducts.indices) {
            if (oldProducts.none { it.id == newProducts[position].id }) {
                insertedIds.add(newProducts[position].id)
            }
        }
        products = newProducts
        pendingAnimationIds.clear()
        pendingAnimationIds.addAll(insertedIds)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.name.text = product.name
        holder.details.text =
            "Артикул: ${product.article.ifBlank { "—" }} | ШК: ${product.barcode.ifBlank { "—" }}\n" +
            "Категория: ${product.category}\n" +
            "Производитель: ${product.manufacturer.ifBlank { "—" }}\n" +
            "Описание: ${product.description.ifBlank { "—" }}\n" +
            "Цена: ${product.price} руб. | Количество: ${product.quantity}\n" +
            "Срок годности: ${product.expirationDate.ifBlank { "—" }}\n" +
            "Минимальный остаток: ${product.minStock}"

        val photoFile = product.photoPath.takeIf { it.isNotBlank() }?.let { File(it) }
        val bitmap = if (photoFile?.exists() == true) BitmapFactory.decodeFile(photoFile.absolutePath) else null
        if (bitmap != null) {
            holder.photo.setImageBitmap(bitmap)
            holder.photo.visibility = View.VISIBLE
        } else {
            holder.photo.setImageDrawable(null)
            holder.photo.visibility = View.GONE
        }

        holder.edit.setOnClickListener { onEditClick(product) }
        holder.delete.setOnClickListener { onDeleteClick(product) }

        if (pendingAnimationIds.remove(product.id)) {
            CardAnimations.show(holder.itemView)
        } else {
            holder.itemView.animate().cancel()
            holder.itemView.alpha = 1f
            holder.itemView.translationY = 0f
        }
    }

    fun animateDelete(product: Product, recyclerView: RecyclerView, onRemoved: () -> Unit) {
        val position = products.indexOfFirst { it.id == product.id }
        if (position < 0) {
            onRemoved()
            return
        }
        val finish = {
            val currentPosition = products.indexOfFirst { it.id == product.id }
            if (currentPosition >= 0) {
                products = products.toMutableList().also { it.removeAt(currentPosition) }
                notifyItemRemoved(currentPosition)
            }
            onRemoved()
        }
        val holder = recyclerView.findViewHolderForAdapterPosition(position)
        if (holder == null) finish() else CardAnimations.hide(holder.itemView, finish)
    }

    override fun getItemCount() = products.size

    override fun onViewRecycled(holder: ProductViewHolder) {
        CardAnimations.reset(holder.itemView)
        holder.photo.setImageDrawable(null)
        super.onViewRecycled(holder)
    }

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val photo: ImageView = view.findViewById(R.id.product_photo)
        val name: TextView = view.findViewById(R.id.product_name)
        val details: TextView = view.findViewById(R.id.product_details)
        val edit: Button = view.findViewById(R.id.edit_product_button)
        val delete: Button = view.findViewById(R.id.delete_product_button)
    }
}
