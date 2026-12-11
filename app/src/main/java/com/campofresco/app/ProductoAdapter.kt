package com.campofresco.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter del RecyclerView que muestra las ofertas y productos
 * en tarjetas (CardView).
 */
class ProductoAdapter(private val listaProductos: List<Producto>) :
    RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    /** ViewHolder: referencias a los elementos visuales de item_producto.xml */
    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProducto: ImageView = itemView.findViewById(R.id.imgProducto)
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombreProducto)
        val txtPrecio: TextView = itemView.findViewById(R.id.txtPrecioProducto)
        val txtOferta: TextView = itemView.findViewById(R.id.txtEtiquetaOferta)
        val btnAgregar: Button = itemView.findViewById(R.id.btnAgregarProducto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]
        holder.imgProducto.setImageResource(producto.imagenResId)
        holder.txtNombre.text = producto.nombre
        holder.txtPrecio.text = "$${producto.precio} / ${producto.unidad}"

        // Etiqueta amarilla de oferta
        if (producto.enOferta) {
            holder.txtOferta.visibility = View.VISIBLE
            holder.txtOferta.text = "-${producto.descuento}% OFERTA"
        } else {
            holder.txtOferta.visibility = View.GONE
        }

        holder.btnAgregar.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "${producto.nombre} agregado al carrito 🛒",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int = listaProductos.size
}
