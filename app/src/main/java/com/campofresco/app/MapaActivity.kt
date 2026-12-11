package com.campofresco.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.campofresco.app.databinding.ActivityMapaBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Mapa con GPS para indicar el punto de retiro del pedido.
 *
 * - Muestra un Google Map (SupportMapFragment).
 * - Obtiene la ubicación actual del dispositivo (GPS).
 * - Permite arrastrar el marcador para ajustar el punto de retiro.
 * - Devuelve las coordenadas elegidas a PedidoActivity.
 */
class MapaActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapaBinding
    private lateinit var mapa: GoogleMap
    private lateinit var clienteUbicacion: FusedLocationProviderClient
    private var marcadorRetiro: Marker? = null
    private var puntoElegido: LatLng? = null

    companion object {
        private const val CODIGO_PERMISO_UBICACION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this)

        // Cargar el fragmento del mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapa) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Botón: usar mi ubicación actual vía GPS
        binding.btnMiUbicacion.setOnClickListener {
            obtenerUbicacionActual()
        }

        // Botón: confirmar punto y volver a PedidoActivity con las coordenadas
        binding.btnConfirmarUbicacion.setOnClickListener {
            val punto = puntoElegido
            if (punto == null) {
                Toast.makeText(this, "Toca el mapa o usa tu ubicación para elegir el punto", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val resultado = Intent().apply {
                putExtra("latitud", punto.latitude)
                putExtra("longitud", punto.longitude)
            }
            setResult(RESULT_OK, resultado)
            finish()
        }
    }

    /** Se llama cuando el mapa de Google está listo */
    override fun onMapReady(googleMap: GoogleMap) {
        mapa = googleMap

        // Punto inicial: centro de Santiago, Chile
        val santiago = LatLng(-33.4489, -70.6693)
        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(santiago, 13f))

        // Al tocar el mapa se coloca/mueve el marcador de retiro
        mapa.setOnMapClickListener { latLng ->
            colocarMarcador(latLng)
        }

        // El marcador se puede arrastrar para afinar la ubicación
        mapa.setOnMarkerDragListener(object : GoogleMap.OnMarkerDragListener {
            override fun onMarkerDragStart(marker: Marker) {}
            override fun onMarkerDrag(marker: Marker) {}
            override fun onMarkerDragEnd(marker: Marker) {
                puntoElegido = marker.position
                mostrarCoordenadas(marker.position)
            }
        })

        activarMiUbicacionEnMapa()
    }

    private fun colocarMarcador(latLng: LatLng) {
        marcadorRetiro?.remove()
        marcadorRetiro = mapa.addMarker(
            MarkerOptions()
                .position(latLng)
                .title("Punto de retiro")
                .snippet("Arrastra para ajustar")
                .draggable(true)
        )
        puntoElegido = latLng
        mostrarCoordenadas(latLng)
    }

    private fun mostrarCoordenadas(latLng: LatLng) {
        binding.txtCoordenadas.text =
            "Latitud: %.5f   Longitud: %.5f".format(latLng.latitude, latLng.longitude)
    }

    /** GPS: pedir permiso si es necesario y obtener la última ubicación conocida */
    private fun obtenerUbicacionActual() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                CODIGO_PERMISO_UBICACION
            )
            return
        }

        clienteUbicacion.lastLocation.addOnSuccessListener { ubicacion ->
            if (ubicacion != null) {
                val latLng = LatLng(ubicacion.latitude, ubicacion.longitude)
                mapa.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                colocarMarcador(latLng)
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación. Activa el GPS.", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Activa el punto azul de "mi ubicación" en el mapa si hay permiso */
    private fun activarMiUbicacionEnMapa() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            mapa.isMyLocationEnabled = true
        }
    }

    /** Resultado del diálogo de permisos de ubicación */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CODIGO_PERMISO_UBICACION &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            obtenerUbicacionActual()
        } else {
            Toast.makeText(this, "Se necesita el permiso de ubicación para usar el GPS", Toast.LENGTH_LONG).show()
        }
    }
}
