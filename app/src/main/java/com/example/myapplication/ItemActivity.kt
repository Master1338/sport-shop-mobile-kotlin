package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.db.DBHelper

class ItemActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private var productId: Int = -1
    private var isFavorite: Boolean = false
    private var cartQuantity: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item)

        dbHelper = DBHelper(this)
        productId = intent.getIntExtra("product_id", -1)

        loadProduct()

        findViewById<Button>(R.id.btnFavoriteToggle).setOnClickListener {
            isFavorite = !isFavorite
            dbHelper.setFavorite(productId, isFavorite)
            updateFavoriteButton()
        }

        findViewById<Button>(R.id.btnAddToCart).setOnClickListener {
            dbHelper.addToCart(productId)
            cartQuantity += 1
            updateCartButton()
        }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun loadProduct() {
        val product = dbHelper.getProductById(productId)
        if (product == null) {
            finish()
            return
        }
        isFavorite = product.isFavorite
        cartQuantity = product.cartQuantity

        findViewById<TextView>(R.id.tvItemName).text = product.name
        findViewById<TextView>(R.id.tvItemCategory).text = product.category
        findViewById<TextView>(R.id.tvItemPrice).text = "${product.price.toInt()} ₽"
        findViewById<TextView>(R.id.tvItemDescription).text = product.description
        findViewById<ImageView>(R.id.ivItemImage).setImageResource(product.imageRes)

        updateFavoriteButton()
        updateCartButton()
    }

    private fun updateFavoriteButton() {
        val button = findViewById<Button>(R.id.btnFavoriteToggle)
        button.text = if (isFavorite) "Убрать из избранного" else "Добавить в избранное"
    }

    private fun updateCartButton() {
        val button = findViewById<Button>(R.id.btnAddToCart)
        button.text = if (cartQuantity > 0) "В корзине: $cartQuantity — добавить ещё" else "Добавить в корзину"
    }
}