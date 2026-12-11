package com.campofresco.app

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class ProductoAdapter(
    private val listaProductos: List<Producto>
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProducto: ImageView = view.findViewById(R.id.ivProducto)
        val tvNombreProducto: TextView = view.findViewById(R.id.tvNombreProducto)
        val tvPrecioProducto: TextView = view.findViewById(R.id.tvPrecioProducto)
        val btnPedirProducto: Button = view.findViewById(R.id.btnPedirProducto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]
        holder.ivProducto.setImageResource(producto.imagenResId)
        holder.tvNombreProducto.text = producto.nombre
        holder.tvPrecioProducto.text = "${formatearPesos(producto.precioPorKilo)} / kg"

        holder.btnPedirProducto.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, PedidoActivity::class.java).apply {
                putExtra("EXTRA_PRODUCTO", producto.nombre)
                putExtra("EXTRA_PRECIO_KILO", producto.precioPorKilo)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listaProductos.size

    private fun formatearPesos(monto: Int): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        formato.maximumFractionDigits = 0
        return formato.format(monto)
    }
}