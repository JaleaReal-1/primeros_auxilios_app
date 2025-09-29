package com.example.firstaid.guide.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.firstaid.guide.data.local.entity.Contact
import com.google.android.gms.location.LocationServices
import java.net.URLEncoder

/**
 * Envía un mensaje por WhatsApp a cada contacto con la ubicación actual.
 * Comprueba permisos antes de intentar obtener la ubicación.
 */
fun sendEmergencyWhatsApp(context: Context, contacts: List<Contact>) {
    // comprobar permisos
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!fineGranted && !coarseGranted) {
        Toast.makeText(
            context,
            "Permiso de ubicación no concedido. Por favor permite la ubicación para enviar la alerta.",
            Toast.LENGTH_LONG
        ).show()
        return
    }

    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            val lat = location?.latitude
            val lon = location?.longitude

            val locationPart = if (lat != null && lon != null) {
                "https://maps.google.com/?q=$lat,$lon"
            } else {
                "Ubicación no disponible"
            }

            val message = "🚨 *Emergencia* 🚨\nNecesito ayuda, por favor revisa mi ubicación:\n$locationPart"

            // encode seguro
            val encoded = try {
                URLEncoder.encode(message, "UTF-8")
            } catch (e: Exception) {
                Uri.encode(message)
            }

            contacts.forEach { contact ->
                // normaliza teléfono (quitar espacios y '+')
                val phone = contact.phone.replace(" ", "").replace("+", "")
                val url = "https://wa.me/$phone?text=$encoded"

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(url)
                    setPackage("com.whatsapp") // intenta abrir WhatsApp
                }

                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "WhatsApp no está instalado en este dispositivo", Toast.LENGTH_SHORT).show()
                }
            }
        }.addOnFailureListener {
            Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show()
        }
    } catch (se: SecurityException) {
        // seguridad: permiso revocado a runtime
        Toast.makeText(context, "Permiso de ubicación denegado (SecurityException)", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error inesperado al obtener ubicación", Toast.LENGTH_SHORT).show()
    }
}
