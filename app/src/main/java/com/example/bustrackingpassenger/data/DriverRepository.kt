package com.example.bustrackingpassenger.data


import com.google.firebase.firestore.FirebaseFirestore
import com.example.bustrackingpassenger.model.Driver

class DriverRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getDriver(
        driverId: String,
        onSuccess: (Driver) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("drivers")
            .document(driverId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onSuccess(doc.toObject(Driver::class.java)!!)
                }
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }
}
