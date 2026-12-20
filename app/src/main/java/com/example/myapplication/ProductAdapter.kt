package com.example.myapplication

import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val products: ArrayList<Product>,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val name: TextView = view.findViewById(R.id.tvName)
        val category: TextView = view.findViewById(R.id.tvCategory)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val quantity: TextView = view.findViewById(R.id.tvQuantity)

        val edit: Button = view.findViewById(R.id.btnEdit)
        val delete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)

        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {

        val product = products[position]

        holder.name.text = product.name
        holder.category.text = "Category: ${product.category}"
        holder.price.text = "Price: ₹${product.price}"
        holder.quantity.text = "Quantity: ${product.quantity}"

        holder.edit.setOnClickListener {
            onEdit(product)
        }

        holder.delete.setOnClickListener {
            onDelete(product)
        }
    }

    override fun getItemCount(): Int = products.size
}