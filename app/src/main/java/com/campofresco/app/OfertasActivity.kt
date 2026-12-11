package com.campofresco.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class OfertasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ofertas)

        val rvProductos = findViewById<RecyclerView>(R.id.rvProductos)
        rvProductos.layoutManager = LinearLayoutManager(this)

        val productos = listOf(
            Producto("Manzanas", 1500, R.drawable.manzanas),
            Producto("Papas", 1200, R.drawable.papas),
            Producto("Plátanos", 1400, R.drawable.platanos),
            Producto("Tomates", 1800, R.drawable.tomates),
            Producto("Zanahorias", 1000, R.drawable.zanahorias),
            Producto("Lechuga", 900, R.drawable.lechuga)
        )

        rvProductos.adapter = ProductoAdapter(productos)
    }
}