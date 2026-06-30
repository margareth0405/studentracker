package com.example.myfirstapp.utils

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.location.Location
import com.example.myfirstapp.receivers.GeofenceBroadcastReceiver
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Tasks
import java.util.concurrent.TimeUnit

object LocationHelper {
    const val SCHOOL_LAT = 13.7517503263
    const val SCHOOL_LNG = 121.0550
    const val GEOFENCE_RADIUS_METERS = 200.0 // 200 meters radius
    private const val GEOFENCE_ID = "SCHOOL_GEOFENCE"

    @SuppressLint("MissingPermission")
    fun startGeofence(context: Context, studentId: String) {
        val geofencingClient = LocationServices.getGeofencingClient(context)

        val geofence = Geofence.Builder()
            .setRequestId(GEOFENCE_ID)
            .setCircularRegion(SCHOOL_LAT, SCHOOL_LNG, GEOFENCE_RADIUS_METERS.toFloat())
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        val intent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
            putExtra("studentId", studentId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        geofencingClient.addGeofences(request, pendingIntent).addOnSuccessListener {
            android.util.Log.d("LocationHelper", "Geofence Added Successfully")
        }.addOnFailureListener {
            android.util.Log.e("LocationHelper", "Failed to add geofence: ${it.message}")
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun isWithinSchool(context: Context): Boolean {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        return try {
            val location: Location? = Tasks.await(
                fusedLocationClient.lastLocation,
                5,
                TimeUnit.SECONDS
            )
            if (location != null) {
                val results = FloatArray(1)
                Location.distanceBetween(
                    location.latitude, location.longitude,
                    SCHOOL_LAT, SCHOOL_LNG,
                    results
                )
                results[0] <= GEOFENCE_RADIUS_METERS
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun getDistanceToSchool(location: Location): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            location.latitude, location.longitude,
            SCHOOL_LAT, SCHOOL_LNG,
            results
        )
        return results[0]
    }
}
