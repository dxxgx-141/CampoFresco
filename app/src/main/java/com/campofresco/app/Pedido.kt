package com.campofresco.app

/**
 * Modelo del pedido que se guarda en Firebase Realtime Database.
 * Firebase serializa automáticamente las propiedades públicas.
 */
data class Pedido(
    val cliente: String = "",
    val producto: String = "",
    val cantidad: String = "",
    val comentario: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val estado: String = "pendiente"
)
