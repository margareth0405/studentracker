package com.example.myfirstapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.myfirstapp.utils.NotificationHelper
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return

        if (geofencingEvent.hasError()) {
            Log.e("GeofenceReceiver", "Error: ${geofencingEvent.errorCode}")
            return
        }

        val geofenceTransition = geofencingEvent.geofenceTransition
        val studentId = intent.getStringExtra("studentId") ?: "UNKNOWN"

        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            Log.d("GeofenceReceiver", "Student $studentId EXITED campus")
            
            NotificationHelper.showNotification(
                context,
                "Boundary Alert!",
                "You have stepped outside the 200m school perimeter."
            )
            
            updateFirestoreStatus(studentId, true)
            
        } else if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            Log.d("GeofenceReceiver", "Student $studentId ENTERED campus")
            NotificationHelper.showNotification(
                context,
                "Welcome Back",
                "You are back within the school campus."
            )
            updateFirestoreStatus(studentId, false)
        }
    }

    private fun updateFirestoreStatus(studentId: String, exited: Boolean) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("passes")
            .whereEqualTo("studentId", studentId)
            .get()
            .addOnSuccessListener { query ->
                for (doc in query.documents) {
                    val currentStatus = doc.getString("status") ?: ""
                    // Terminate tracking only if actually returned/absent
                    val isTerminal = currentStatus in listOf("Returned On Time", "Returned Late", "Absent")
                    
                    if (!isTerminal && doc.getLong("returnTime") == null) {
                        doc.reference.update(
                            "campusExited", exited,
                            "status", if (exited) "Outside Perimeter" else "Inside Campus"
                        )
                    }
                }
            }
    }
}
