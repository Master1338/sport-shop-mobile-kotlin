package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.ProductAdapter
import com.example.myapplication.db.DBHelper

class FavoritesActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        dbHelper = DBHelper(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewFavorites)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ProductAdapter(emptyList()) { product ->
            val intent = Intent(this, ItemActivity::class.java)
            intent.putExtra("product_id", product.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        findViewById<ImageButton>(R.id.btnBackFavorites).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val favorites = dbHelper.getFavoriteProducts()
        adapter.updateData(favorites)
        findViewById<TextView>(R.id.tvEmptyFavorites).visibility =
            if (favorites.isEmpty()) View.VISIBLE else View.GONE
    }
}
