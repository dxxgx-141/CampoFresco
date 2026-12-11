package com.campofresco.app

/**
 * Modelo de datos de un producto agrícola de la verdulería.
 * Se usa dentro del RecyclerView (con CardView).
 */
data class Producto(
    val nombre: String,
    val precio: Int,          // precio en pesos por kg o unidad
    val unidad: String,       // "kg" o "unidad"
    val imagenResId: Int,     // recurso drawable de la imagen
    val enOferta: Boolean,
    val descuento: Int = 0    // porcentaje de descuento (0 si no hay oferta)
)
