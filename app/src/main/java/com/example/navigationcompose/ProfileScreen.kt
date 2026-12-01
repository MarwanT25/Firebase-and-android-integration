
package com.example.navigationcompose

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen() {
    val repository = remember { FirebaseRepository() }

    var name by remember { mutableStateOf("") }
    var major by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    // Holds the retrieved profile for display
    var retrievedProfile by remember {
        mutableStateOf<Profile?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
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
            onClick = {
                if (name.isBlank() || major.isBlank()) {
                    result = "Please enter both fields."
                } else {
                    val profile = Profile(
                        name = name,
                        major = major
                    )

                    repository.saveProfile("student1", profile) { success, error ->
                        result = if (success) {
                            "Profile saved successfully!"
                        } else {
                            "Save failed: $error"
                        }
                    }
                }
            },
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
                        result = "Profile retrieved successfully!"
                    } else {
                        retrievedProfile = null
                        result = "Retrieval failed: ${error ?: "Profile not found"}"
                    }
                }
            },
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
