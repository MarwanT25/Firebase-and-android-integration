package com.example.navigationcompose

import com.google.firebase.database.FirebaseDatabase

class FirebaseRepository {

    private val profilesRef =
        FirebaseDatabase.getInstance().getReference("profiles")

    // Save a profile to Firebase
    fun saveProfile(
        profileId: String,
        profile: Profile,
        onResult: (Boolean, String?) -> Unit
    ) {
        profilesRef.child(profileId).setValue(profile)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { error ->
                onResult(false, error.message)
            }
    }

    // Retrieve a profile from Firebase
    fun getProfile(
        profileId: String,
        onResult: (Profile?, String?) -> Unit
    ) {
        profilesRef.child(profileId).get()
            .addOnSuccessListener { snapshot ->
                val profile = snapshot.getValue(Profile::class.java)
                onResult(profile, null)
            }
            .addOnFailureListener { error ->
                onResult(null, error.message)
            }
    }
}


