package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView // Добавлен импорт
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Product
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private var items: List<Product>,
    private val onIncrease: (Product) -> Unit,
    private val onDecrease: (Product) -> Unit,
    private val onRemove: (Product) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvCartName)
        val unitPrice: TextView = view.findViewById(R.id.tvCartUnitPrice)
        val quantity: TextView = view.findViewById(R.id.tvCartQuantity)
        val subtotal: TextView = view.findViewById(R.id.tvCartSubtotal)
        val btnIncrease: Button = view.findViewById(R.id.btnIncrease)
        val btnDecrease: Button = view.findViewById(R.id.btnDecrease)
        val btnRemove: TextView = view.findViewById(R.id.tvCartRemove)
        val image: ImageView = view.findViewById(R.id.ivProductImage) // Ищем imageView
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val product = items[position]

        // Установка иконки
        holder.image.setImageResource(product.imageRes)

        holder.name.text = product.name
        holder.unitPrice.text = "Цена за шт.: ${formatPrice(product.price)}"
        holder.quantity.text = product.cartQuantity.toString()
        holder.subtotal.text = formatPrice(product.price * product.cartQuantity)

        holder.btnIncrease.setOnClickListener { onIncrease(product) }
        holder.btnDecrease.setOnClickListener { onDecrease(product) }
        holder.btnRemove.setOnClickListener { onRemove(product) }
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