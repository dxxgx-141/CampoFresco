package com.campofresco.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

class PedidoActivity : AppCompatActivity() {

    private val catalogoProductos = listOf(
        Producto("Manzanas", 1500, R.drawable.manzanas),
        Producto("Papas", 1200, R.drawable.papas),
        Producto("Plátanos", 1400, R.drawable.platanos),
        Producto("Tomates", 1800, R.drawable.tomates),
        Producto("Zanahorias", 1000, R.drawable.zanahorias),
        Producto("Lechuga", 900, R.drawable.lechuga)
    )

    private var productoActual: Producto = catalogoProductos.first()
    private var totalActual: Int = 0
    private var puntoRetiroSeleccionado: String = "Punto de retiro principal"

    private lateinit var ivProductoPedido: ImageView
    private lateinit var spProductos: Spinner
    private lateinit var tvPrecioKilo: TextView
    private lateinit var etKilos: EditText
    private lateinit var btnMenosKilo: Button
    private lateinit var btnMasKilo: Button
    private lateinit var tvDetalleCalculo: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvPuntoRetiro: TextView
    private lateinit var btnSeleccionarMapa: Button
    private lateinit var btnConfirmarPedido: Button

    private val mapaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val punto = result.data?.getStringExtra("PUNTO_RETIRO")
        if (!punto.isNullOrBlank()) {
            puntoRetiroSeleccionado = punto
            tvPuntoRetiro.text = "Retiro en: $puntoRetiroSeleccionado"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedido)

        ivProductoPedido = findViewById(R.id.ivProductoPedido)
        spProductos = findViewById(R.id.spProductos)
        tvPrecioKilo = findViewById(R.id.tvPrecioKilo)
        etKilos = findViewById(R.id.etKilos)
        btnMenosKilo = findViewById(R.id.btnMenosKilo)
        btnMasKilo = findViewById(R.id.btnMasKilo)
        tvDetalleCalculo = findViewById(R.id.tvDetalleCalculo)
        tvTotal = findViewById(R.id.tvTotal)
        tvPuntoRetiro = findViewById(R.id.tvPuntoRetiro)
        btnSeleccionarMapa = findViewById(R.id.btnSeleccionarMapa)
        btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido)

        val opcionesSpinner = catalogoProductos.map {
            "${it.nombre} (${formatearPesos(it.precioPorKilo)} / kg)"
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, opcionesSpinner)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spProductos.adapter = adapter

        val productoRecibido = intent.getStringExtra("EXTRA_PRODUCTO")
        if (productoRecibido != null) {
            val indice = catalogoProductos.indexOfFirst {
                it.nombre.equals(productoRecibido, ignoreCase = true)
            }
            if (indice >= 0) {
                spProductos.setSelection(indice)
            }
        }

        spProductos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                productoActual = catalogoProductos[position]
                ivProductoPedido.setImageResource(productoActual.imagenResId)
                tvPrecioKilo.text = "Precio por kilo: ${formatearPesos(productoActual.precioPorKilo)}"
                recalcularTotal()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        etKilos.doAfterTextChanged {
            recalcularTotal()
        }

        btnMenosKilo.setOnClickListener {
            val kilosActuales = obtenerKilosIngresados()
            val nuevosKilos = max(0.5, ((kilosActuales - 0.5) * 10).roundToInt() / 10.0)
            etKilos.setText(formatearKilos(nuevosKilos))
            etKilos.setSelection(etKilos.text.length)
        }

        btnMasKilo.setOnClickListener {
            val kilosActuales = obtenerKilosIngresados()
            val nuevosKilos = ((kilosActuales + 0.5) * 10).roundToInt() / 10.0
            etKilos.setText(formatearKilos(nuevosKilos))
            etKilos.setSelection(etKilos.text.length)
        }

        btnSeleccionarMapa.setOnClickListener {
            mapaLauncher.launch(Intent(this, MapaActivity::class.java))
        }

        btnConfirmarPedido.setOnClickListener {
            guardarPedidoEnFirebase()
        }

        etKilos.setText("1")
    }

    private fun obtenerKilosIngresados(): Double {
        val texto = etKilos.text.toString().replace(",", ".").trim()
        return texto.toDoubleOrNull() ?: 0.0
    }

    private fun recalcularTotal() {
        val kilos = obtenerKilosIngresados()
        totalActual = (kilos * productoActual.precioPorKilo).roundToInt()

        tvDetalleCalculo.text = "${formatearKilos(kilos)} kg × ${formatearPesos(productoActual.precioPorKilo)}"
        tvTotal.text = "Total: ${formatearPesos(totalActual)}"
    }

    private fun guardarPedidoEnFirebase() {
        val kilos = obtenerKilosIngresados()
        if (kilos <= 0.0) {
            Toast.makeText(this, "Ingresa una cantidad de kilos mayor a 0", Toast.LENGTH_SHORT).show()
            return
        }

        btnConfirmarPedido.isEnabled = false
        val dbRef = FirebaseDatabase.getInstance().getReference("pedidos")
        val pedidoId = dbRef.push().key ?: System.currentTimeMillis().toString()
        val emailUsuario = FirebaseAuth.getInstance().currentUser?.email ?: "invitado@campofresco.cl"

        val nuevoPedido = Pedido(
            id = pedidoId,
            usuarioEmail = emailUsuario,
            producto = productoActual.nombre,
            precioPorKilo = productoActual.precioPorKilo,
            kilos = kilos,
            total = totalActual,
            puntoRetiro = puntoRetiroSeleccionado,
            estado = "Pendiente"
        )

        dbRef.child(pedidoId).setValue(nuevoPedido)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Pedido confirmado: ${formatearKilos(kilos)} kg de ${productoActual.nombre} (${formatearPesos(totalActual)})",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
            .addOnFailureListener { e ->
                btnConfirmarPedido.isEnabled = true
                Toast.makeText(this, "Error al guardar pedido: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun formatearKilos(kilos: Double): String {
        return if (kilos % 1.0 == 0.0) {
            kilos.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", kilos)
        }
    }

    private fun formatearPesos(monto: Int): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        formato.maximumFractionDigits = 0
        return formato.format(monto)
    }
}