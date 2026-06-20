package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView // Не забудьте импортировать
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Product
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private var items: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvName)
        val category: TextView = view.findViewById(R.id.tvCategory)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val favoriteMark: TextView = view.findViewById(R.id.tvFavoriteMark)
        val image: ImageView = view.findViewById(R.id.ivProductImage) // Ищем imageView
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = items[position]
        holder.name.text = product.name
        holder.category.text = product.category
        holder.price.text = formatPrice(product.price)
        holder.favoriteMark.visibility = if (product.isFavorite) View.VISIBLE else View.GONE

        // Устанавливаем иконку из объекта Product
        holder.image.setImageResource(product.imageRes)

        holder.itemView.setOnClickListener { onItemClick(product) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Product>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun formatPrice(price: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("ru", "RU"))
        return "${format.format(price)} ₽"
    }
}