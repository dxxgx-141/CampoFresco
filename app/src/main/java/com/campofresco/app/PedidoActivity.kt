package com.campofresco.app

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.campofresco.app.databinding.ActivityPedidoBinding
import com.google.firebase.database.FirebaseDatabase

/**
 * Realización de pedidos.
 *
 * Elementos demostrados:
 *  - ScrollView (layout con desplazamiento)
 *  - Spinner (selección del producto)
 *  - TableLayout (resumen del pedido)
 *  - Envío del pedido a Firebase Realtime Database
 *  - Recepción de coordenadas GPS desde MapaActivity
 */
class PedidoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPedidoBinding
    private var latitudRetiro: Double? = null
    private var longitudRetiro: Double? = null

    // Lanzador moderno para recibir el resultado del mapa (Activity Result API)
    private val lanzadorMapa =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == RESULT_OK) {
                val data = resultado.data
                latitudRetiro = data?.getDoubleExtra("latitud", 0.0)
                longitudRetiro = data?.getDoubleExtra("longitud", 0.0)
                binding.txtUbicacionElegida.text =
                    "Retiro en: %.5f, %.5f".format(latitudRetiro, longitudRetiro)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPedidoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Spinner con los productos disponibles ---
        val productos = arrayOf(
            "Tomates Frescos", "Lechuga Romana", "Zanahorias",
            "Manzanas Rojas", "Plátanos", "Papas"
        )
        val adaptadorSpinner = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            productos
        )
        binding.spinnerProductos.adapter = adaptadorSpinner

        // --- Botón: abrir el mapa para elegir el punto de retiro ---
        binding.btnElegirUbicacion.setOnClickListener {
            lanzadorMapa.launch(Intent(this, MapaActivity::class.java))
        }

        // --- Botón: confirmar y guardar el pedido en Firebase ---
        binding.btnConfirmarPedido.setOnClickListener {
            val nombre = binding.edtNombre.text.toString().trim()
            val producto = binding.spinnerProductos.selectedItem.toString()
            val cantidad = binding.edtCantidad.text.toString().trim()
            val comentario = binding.edtComentario.text.toString().trim()

            if (nombre.isEmpty() || cantidad.isEmpty()) {
                Toast.makeText(this, "Completa tu nombre y la cantidad", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (latitudRetiro == null || longitudRetiro == null) {
                Toast.makeText(this, "Primero elige la ubicación de retiro en el mapa", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (!FirebaseHelper.estaDisponible(this)) {
                Toast.makeText(this, "Conecta Firebase primero (ver PASO_A_PASO)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val pedido = Pedido(
                cliente = nombre,
                producto = producto,
                cantidad = cantidad,
                comentario = comentario,
                latitud = latitudRetiro!!,
                longitud = longitudRetiro!!
            )

            // Guardar en Realtime Database bajo el nodo "pedidos"
            val referencia = FirebaseDatabase.getInstance().getReference("pedidos")
            val idPedido = referencia.push().key  // id único generado por Firebase
            if (idPedido != null) {
                referencia.child(idPedido).setValue(pedido)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "¡Pedido #$idPedido registrado con éxito!",
                            Toast.LENGTH_LONG
                        ).show()
                        limpiarFormulario()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    private fun limpiarFormulario() {
        binding.edtNombre.text?.clear()
        binding.edtCantidad.text?.clear()
        binding.edtComentario.text?.clear()
        latitudRetiro = null
        longitudRetiro = null
        binding.txtUbicacionElegida.text = getString(R.string.ubicacion_no_elegida)
    }
}
