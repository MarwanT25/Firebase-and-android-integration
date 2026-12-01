    package com.example.navigationcompose

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProfileScreen() {
    val repository = remember { FirebaseRepository() }

    var name by remember { mutableStateOf("") }
    var major by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Holds the retrieved profile for display
    var retrievedProfile by remember {
        mutableStateOf<Profile?>(null)
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Student Profile",
            style = MaterialTheme.typography.h5
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Student Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = major,
            onValueChange = { major = it },
            label = { Text("Major") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { imagePicker.launch("image/*") },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Image")
        }

        selectedImageUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Selected image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
        }

        Button(
            onClick = {
                val existingImageUrl = retrievedProfile?.imageUrl.orEmpty()
                val uriToUpload = selectedImageUri

                fun saveWithImageUrl(imageUrl: String) {
                    val profile = Profile(
                        name = name,
                        major = major,
                        imageUrl = imageUrl
                    )
                    repository.saveProfile("student1", profile) { success, error ->
                        isLoading = false
                        result = if (success) {
                            "Profile and image saved successfully!"
                        } else {
                            "Save failed: $error"
                        }
                    }
                }

                if (name.isBlank() || major.isBlank()) {
                    result = "Please enter both fields."
                } else if (uriToUpload == null && existingImageUrl.isBlank()) {
                    result = "Please select an image."
                } else if (uriToUpload != null) {
                    isLoading = true
                    result = "Uploading image..."
                    repository.uploadImage("student1", uriToUpload) { url, error ->
                        if (url == null) {
                            isLoading = false
                            result = "Image upload failed: $error"
                        } else {
                            saveWithImageUrl(url)
                        }
                    }
                } else {
                    isLoading = true
                    result = "Saving profile..."
                    saveWithImageUrl(existingImageUrl)
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile")
        }

        Button(
            onClick = {
                repository.getProfile("student1") { profile, error ->
                    if (profile != null) {
                        retrievedProfile = profile
                        name = profile.name
                        major = profile.major
                        selectedImageUri = null
                        result = "Profile retrieved successfully!"
                    } else {
                        retrievedProfile = null
                        result = "Retrieval failed: ${error ?: "Profile not found"}"
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retrieve Profile")
        }

        Text(text = result)

        // Display retrieved data in a separate card
        retrievedProfile?.let { profile ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Retrieved Student Profile",
                        style = MaterialTheme.typography.h6
                    )

                    Divider()

                    Text(
                        text = "Name: ${profile.name}",
                        style = MaterialTheme.typography.body1
                    )

                    Text(
                        text = "Major: ${profile.major}",
                        style = MaterialTheme.typography.body1
                    )

                    if (profile.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = profile.imageUrl,
                            contentDescription = "Profile image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Text(
                        text = "Data retrieved from Firebase",
                        color = MaterialTheme.colors.primary,
                        style = MaterialTheme.typography.caption
                    )
                }
            }
        }
    }
}
