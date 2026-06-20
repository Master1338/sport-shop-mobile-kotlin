package com.example.myapplication.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.R
import com.example.myapplication.model.Product

class DBHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "sport_shop.db"
        private const val DB_VERSION = 5 // Увеличена версия: иконки заменены на фото-заглушки (photo_*)

        const val TABLE_PRODUCTS = "products"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_PRICE = "price"
        const val COL_DESCRIPTION = "description"
        const val COL_FAVORITE = "is_favorite"
        const val COL_CART_QTY = "cart_quantity"
        const val COL_IMAGE_NAME = "image_name"

        // Карта: имя файла в res/drawable -> R.drawable.***
        // Чтобы заменить фото товара — просто открой res/drawable/photo_xxx.jpg
        // в Android Studio и перетащи туда своё фото с ТЕМ ЖЕ ИМЕНЕМ ФАЙЛА.
        // Менять код или базу данных при этом не нужно.
        private val IMAGE_MAP = mapOf(
            "photo_football"  to R.drawable.photo_football,
            "photo_running"   to R.drawable.photo_running,
            "photo_dumbbell"  to R.drawable.photo_dumbbell,
            "photo_bicycle"   to R.drawable.photo_bicycle,
            "photo_jumprope"  to R.drawable.photo_jumprope,
            "photo_boxing"    to R.drawable.photo_boxing,
            "photo_yoga"      to R.drawable.photo_yoga,
            "photo_tennis"    to R.drawable.photo_tennis,
            "photo_backpack"  to R.drawable.photo_backpack,
            "photo_helmet"    to R.drawable.photo_helmet
        )
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_PRODUCTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_PRICE REAL NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_FAVORITE INTEGER NOT NULL DEFAULT 0,
                $COL_CART_QTY INTEGER NOT NULL DEFAULT 0,
                $COL_IMAGE_NAME TEXT NOT NULL DEFAULT 'photo_football'
            )
            """.trimIndent()
        )
        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        val products = listOf(
            Pair(Product(0, "Футбольный мяч", "Командные виды спорта", 1499.0, "Профессиональный футбольный мяч", false, 0, 0), "photo_football"),
            Pair(Product(0, "Беговые кроссовки", "Бег", 4990.0, "Лёгкие кроссовки", false, 0, 0), "photo_running"),
            Pair(Product(0, "Гантели 10 кг", "Силовые тренировки", 3200.0, "Виниловые гантели", false, 0, 0), "photo_dumbbell"),
            Pair(Product(0, "Горный велосипед", "Велоспорт", 24990.0, "Велосипед с алюминиевой рамой", false, 0, 0), "photo_bicycle"),
            Pair(Product(0, "Скакалка", "Кардио", 590.0, "Скоростная скакалка", false, 0, 0), "photo_jumprope"),
            Pair(Product(0, "Боксёрские перчатки", "Бокс", 1990.0, "Перчатки из кожи", false, 0, 0), "photo_boxing"),
            Pair(Product(0, "Коврик для йоги", "Йога и фитнес", 1290.0, "Нескользящий коврик", false, 0, 0), "photo_yoga"),
            Pair(Product(0, "Теннисная ракетка", "Теннис", 5490.0, "Графитовая рама", false, 0, 0), "photo_tennis"),
            Pair(Product(0, "Спортивный рюкзак", "Аксессуары", 2190.0, "Вместительный рюкзак", false, 0, 0), "photo_backpack"),
            Pair(Product(0, "Велошлем", "Велоспорт", 1790.0, "Защитный шлем", false, 0, 0), "photo_helmet")
        )

        for ((product, imageName) in products) {
            val values = ContentValues().apply {
                put(COL_NAME, product.name)
                put(COL_CATEGORY, product.category)
                put(COL_PRICE, product.price)
                put(COL_DESCRIPTION, product.description)
                put(COL_FAVORITE, if (product.isFavorite) 1 else 0)
                put(COL_CART_QTY, product.cartQuantity)
                put(COL_IMAGE_NAME, imageName)
            }
            db.insert(TABLE_PRODUCTS, null, values)
        }
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val cursor = readableDatabase.query(TABLE_PRODUCTS, null, null, null, null, null, "$COL_ID ASC")
        cursor.use { while (it.moveToNext()) list.add(cursorToProduct(it)) }
        return list
    }

    fun getFavoriteProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val cursor = readableDatabase.query(
            TABLE_PRODUCTS, null, "$COL_FAVORITE = 1", null, null, null, "$COL_ID ASC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToProduct(it)) }
        return list
    }

    fun getCartProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val cursor = readableDatabase.query(
            TABLE_PRODUCTS, null, "$COL_CART_QTY > 0", null, null, null, "$COL_ID ASC"
        )
        cursor.use { while (it.moveToNext()) list.add(cursorToProduct(it)) }
        return list
    }

    fun getProductById(id: Int): Product? {
        val cursor = readableDatabase.query(
            TABLE_PRODUCTS, null, "$COL_ID = ?", arrayOf(id.toString()), null, null, null
        )
        cursor.use { if (it.moveToFirst()) return cursorToProduct(it) }
        return null
    }

    fun setFavorite(id: Int, isFavorite: Boolean) {
        val values = ContentValues().apply { put(COL_FAVORITE, if (isFavorite) 1 else 0) }
        writableDatabase.update(TABLE_PRODUCTS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun addToCart(id: Int) {
        val current = getProductById(id)?.cartQuantity ?: 0
        setCartQuantity(id, current + 1)
    }

    fun setCartQuantity(id: Int, quantity: Int) {
        val safeQuantity = if (quantity < 0) 0 else quantity
        val values = ContentValues().apply { put(COL_CART_QTY, safeQuantity) }
        writableDatabase.update(TABLE_PRODUCTS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun removeFromCart(id: Int) = setCartQuantity(id, 0)

    private fun cursorToProduct(cursor: Cursor): Product {
        val imageName = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_NAME))
        return Product(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
            isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE)) == 1,
            cartQuantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_QTY)),
            imageRes = IMAGE_MAP[imageName] ?: R.drawable.photo_football
        )
    }
}