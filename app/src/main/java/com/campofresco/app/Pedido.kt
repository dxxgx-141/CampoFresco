package com.campofresco.app

data class Pedido(
    val id: String = "",
    val usuarioEmail: String = "",
    val producto: String = "",
    val precioPorKilo: Int = 0,
    val kilos: Double = 0.0,
    val total: Int = 0,
    val puntoRetiro: String = "",
    val estado: String = "Pendiente"
)