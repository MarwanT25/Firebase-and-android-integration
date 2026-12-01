package com.example.navigationcompose

import android.net.Uri
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage

class FirebaseRepository {

    private val profilesRef =
        FirebaseDatabase.getInstance().getReference("profiles")
    private val storageRef = FirebaseStorage.getInstance().reference

    // Upload an image to Firebase Storage and return its download URL
    fun uploadImage(
        profileId: String,
        imageUri: Uri,
        onResult: (String?, String?) -> Unit
    ) {
        val imageRef = storageRef.child("profile_images/$profileId.jpg")
        imageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { uri -> onResult(uri.toString(), null) }
            .addOnFailureListener { error -> onResult(null, error.message) }
    }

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


