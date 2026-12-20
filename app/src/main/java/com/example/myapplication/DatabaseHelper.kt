package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "ProductDB", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        val query = """
            CREATE TABLE products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                category TEXT,
                price REAL,
                quantity INTEGER
            )
        """

        db.execSQL(query)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS products")
        onCreate(db)
    }

    // CREATE
    fun insertProduct(
        name: String,
        category: String,
        price: Double,
        quantity: Int
    ): Boolean {

        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("category", category)
            put("price", price)
            put("quantity", quantity)
        }

        return db.insert("products", null, values) != -1L
    }

    // READ + FILTER
    fun getProducts(
        searchName: String = "",
        category: String = "All"
    ): ArrayList<Product> {

        val products = ArrayList<Product>()
        val db = readableDatabase

        val query = StringBuilder(
            "SELECT * FROM products WHERE name LIKE ?"
        )

        val args = ArrayList<String>()
        args.add("%$searchName%")

        if (category != "All") {
            query.append(" AND category = ?")
            args.add(category)
        }

        val cursor = db.rawQuery(query.toString(), args.toTypedArray())

        while (cursor.moveToNext()) {

            products.add(
                Product(
                    id = cursor.getInt(0),
                    name = cursor.getString(1),
                    category = cursor.getString(2),
                    price = cursor.getDouble(3),
                    quantity = cursor.getInt(4)
                )
            )
        }

        cursor.close()
        return products
    }

    // UPDATE
    fun updateProduct(product: Product): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("name", product.name)
            put("category", product.category)
            put("price", product.price)
            put("quantity", product.quantity)
        }

        return db.update(
            "products",
            values,
            "id = ?",
            arrayOf(product.id.toString())
        ) > 0
    }

    // DELETE
    fun deleteProduct(id: Int): Boolean {

        val db = writableDatabase

        return db.delete(
            "products",
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }
}