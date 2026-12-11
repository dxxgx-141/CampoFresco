package com.campofresco.app

import android.content.Context
import com.google.firebase.FirebaseApp

/**
 * Helper que permite que la aplicación funcione AUNQUE Firebase
 * todavía no esté configurado (sin archivo google-services.json).
 *
 * - Si Firebase está inicializado: usa autenticación y base de datos.
 * - Si no: muestra mensajes guía al usuario.
 */
object FirebaseHelper {

    fun estaDisponible(context: Context): Boolean =
        FirebaseApp.getApps(context).isNotEmpty()
}
