package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.*
import android.text.*
import android.text.InputType
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ProductAdapter

    private lateinit var etSearch: EditText
    private lateinit var spCategory: Spinner
    private lateinit var rvProducts: RecyclerView

    private val categories = listOf(
        "All", "Mobile", "Electronics", "Fashion"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        etSearch = findViewById(R.id.etSearch)
        spCategory = findViewById(R.id.spCategory)
        rvProducts = findViewById(R.id.rvProducts)

        val btnAdd = findViewById<Button>(R.id.btnAdd)

        // RecyclerView
        rvProducts.layoutManager = LinearLayoutManager(this)

        adapter = ProductAdapter(
            arrayListOf(),
            onEdit = { product ->
                showProductDialog(product)
            },
            onDelete = { product ->
                deleteProduct(product)
            }
        )

        rvProducts.adapter = adapter

        // Category Spinner
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategory.adapter = spinnerAdapter

        // Search listener
        etSearch.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?, start: Int,
                count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int,
                before: Int, count: Int
            ) {
                loadProducts()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Category filter listener
        spCategory.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    loadProducts()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }

        btnAdd.setOnClickListener {
            showProductDialog()
        }

        loadProducts()
    }

    // READ + FILTER
    private fun loadProducts() {

        val name = etSearch.text.toString()
        val category = spCategory.selectedItem.toString()

        val products = dbHelper.getProducts(name, category)

        adapter = ProductAdapter(
            products,
            onEdit = { showProductDialog(it) },
            onDelete = { deleteProduct(it) }
        )

        rvProducts.adapter = adapter
    }

    // ADD + EDIT
    private fun showProductDialog(product: Product? = null) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 10)
        }

        val etName = EditText(this).apply {
            hint = "Product Name"
            setText(product?.name ?: "")
        }

        val categorySpinner = Spinner(this)

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories.drop(1)
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = categoryAdapter

        if (product != null) {
            categorySpinner.setSelection(
                categories.drop(1).indexOf(product.category)
                    .coerceAtLeast(0)
            )
        }

        val etPrice = EditText(this).apply {
            hint = "Price"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(product?.price?.toString() ?: "")
        }

        val etQuantity = EditText(this).apply {
            hint = "Quantity"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(product?.quantity?.toString() ?: "")
        }

        layout.addView(etName)
        layout.addView(categorySpinner)
        layout.addView(etPrice)
        layout.addView(etQuantity)

        AlertDialog.Builder(this)
            .setTitle(if (product == null) "Add Product" else "Edit Product")
            .setView(layout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
            .apply {

                setOnShowListener {

                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {

                            val name = etName.text.toString().trim()
                            val category =
                                categorySpinner.selectedItem.toString()
                            val price =
                                etPrice.text.toString().toDoubleOrNull()
                            val quantity =
                                etQuantity.text.toString().toIntOrNull()

                            if (name.isEmpty() ||
                                price == null ||
                                quantity == null ||
                                price < 0 ||
                                quantity < 0
                            ) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Enter valid product details",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnClickListener
                            }

                            if (product == null) {

                                dbHelper.insertProduct(
                                    name, category, price, quantity
                                )

                            } else {

                                dbHelper.updateProduct(
                                    Product(
                                        product.id,
                                        name,
                                        category,
                                        price,
                                        quantity
                                    )
                                )
                            }

                            loadProducts()
                            dismiss()
                        }
                }

                show()
            }
    }

    // DELETE
    private fun deleteProduct(product: Product) {

        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.name}?")
            .setPositiveButton("Delete") { _, _ ->

                dbHelper.deleteProduct(product.id)
                loadProducts()

                Toast.makeText(
                    this,
                    "Product deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}