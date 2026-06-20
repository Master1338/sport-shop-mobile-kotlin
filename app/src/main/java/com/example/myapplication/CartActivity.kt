package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CartAdapter
import com.example.myapplication.db.DBHelper
import java.text.NumberFormat
import java.util.Locale
import android.widget.Button

class CartActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        dbHelper = DBHelper(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewCart)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = CartAdapter(
            emptyList(),
            onIncrease = { product ->
                dbHelper.addToCart(product.id)
                refreshCart()
            },
            onDecrease = { product ->
                dbHelper.setCartQuantity(product.id, product.cartQuantity - 1)
                refreshCart()
            },
            onRemove = { product ->
                dbHelper.removeFromCart(product.id)
                refreshCart()
            }
        )
        recyclerView.adapter = adapter

        findViewById<ImageButton>(R.id.btnBackCart).setOnClickListener {
            finish()
        }

        // Кнопка "Купить" — пока ничего не делает, заглушка под будущую логику оформления заказа
        findViewById<Button>(R.id.btnBuy).setOnClickListener {
            // TODO: добавить логику оформления заказа
        }
    }

    override fun onResume() {
        super.onResume()
        refreshCart()
    }

    private fun refreshCart() {
        val cartItems = dbHelper.getCartProducts()
        adapter.updateData(cartItems)

        findViewById<TextView>(R.id.tvEmptyCart).visibility =
            if (cartItems.isEmpty()) View.VISIBLE else View.GONE

        val total = cartItems.sumOf { it.price * it.cartQuantity }
        val format = NumberFormat.getNumberInstance(Locale("ru", "RU"))
        findViewById<TextView>(R.id.tvCartTotal).text = "Итого: ${format.format(total)} ₽"
    }
}