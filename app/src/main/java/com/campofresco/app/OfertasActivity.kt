package com.campofresco.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.campofresco.app.databinding.ActivityOfertasBinding

/**
 * Catálogo de ofertas y productos.
 * Demuestra: RecyclerView + CardView + Adapter personalizado.
 */
class OfertasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfertasBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOfertasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productos = listOf(
            Producto("Tomates Frescos", 1290, "kg", R.drawable.tomates, enOferta = true, descuento = 20),
            Producto("Lechuga Romana", 990, "unidad", R.drawable.lechuga, enOferta = false),
            Producto("Zanahorias", 790, "kg", R.drawable.zanahorias, enOferta = true, descuento = 15),
            Producto("Manzanas Rojas", 1490, "kg", R.drawable.manzanas, enOferta = false),
            Producto("Plátanos", 1190, "kg", R.drawable.platanos, enOferta = true, descuento = 10),
            Producto("Papas", 890, "kg", R.drawable.papas, enOferta = false)
        )

        binding.recyclerProductos.layoutManager = LinearLayoutManager(this)
        binding.recyclerProductos.adapter = ProductoAdapter(productos)
    }
}
