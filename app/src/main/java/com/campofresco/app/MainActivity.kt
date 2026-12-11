package com.campofresco.app

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campofresco.app.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

/**
 * Activity de inicio (pantalla principal) de Campo Fresco.
 *
 * Incluye:
 *  - Navegación a las demás pantallas (procesos).
 *  - Trabajo con sensores: Sensor de LUZ (TYPE_LIGHT) que muestra la
 *    iluminación ambiental y ajusta el brillo de la pantalla.
 */
class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sensorManager: SensorManager
    private var sensorLuz: Sensor? = null
    private var auth: FirebaseAuth? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Seguridad: si no hay sesión iniciada, ir al Login ---
        if (FirebaseHelper.estaDisponible(this)) {
            auth = FirebaseAuth.getInstance()
            if (auth?.currentUser == null) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return
            }
            binding.txtBienvenida.text = "¡Hola, ${auth?.currentUser?.email}!"
        } else {
            binding.txtBienvenida.text = "¡Bienvenido a Campo Fresco!"
        }

        // --- Configuración del sensor de luz ---
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (sensorLuz == null) {
            binding.txtSensorLuz.text = "Sensor de luz no disponible en este dispositivo"
        }

        // --- Botones / procesos de navegación ---
        binding.btnOfertas.setOnClickListener {
            startActivity(Intent(this, OfertasActivity::class.java))
        }
        binding.btnPedido.setOnClickListener {
            startActivity(Intent(this, PedidoActivity::class.java))
        }
        binding.btnMapa.setOnClickListener {
            startActivity(Intent(this, MapaActivity::class.java))
        }
        binding.btnSalir.setOnClickListener {
            auth?.signOut()
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // Registrar el listener del sensor de luz
        sensorLuz?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        // Ahorro de batería: dejar de escuchar el sensor
        sensorManager.unregisterListener(this)
    }

    /** Llega un nuevo valor del sensor de luz (lux) */
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            val lux = event.values[0]
            binding.txtSensorLuz.text = "Iluminación ambiental: %.1f lux".format(lux)
            // Ajustar brillo: ambiente oscuro -> pantalla más brillante
            val brillo = when {
                lux < 10f -> 1.0f
                lux < 100f -> 0.8f
                else -> 0.6f
            }
            val params = window.attributes
            params.screenBrightness = brillo
            window.attributes = params
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se necesita implementación para este examen
    }
}
