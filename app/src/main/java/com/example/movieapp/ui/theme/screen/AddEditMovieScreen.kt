package com.example.movieapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.movieapp.data.local.MovieEntity
import com.example.movieapp.viewmodel.MovieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMovieScreen(
    viewModel: MovieViewModel,
    movieToEdit: MovieEntity?,
    onNavigateBack: () -> Unit
) {
    var title    by remember { mutableStateOf(movieToEdit?.title    ?: "") }
    var subtitle by remember { mutableStateOf(movieToEdit?.subtitle ?: "") }
    var rating   by remember { mutableStateOf(movieToEdit?.rating?.toString() ?: "") }
    var error    by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (movieToEdit == null) "Ajouter un film" else "Modifier le film") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titre du film") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Genre · Année  (ex: Action · 2024)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = { Text("Note (0.0 – 10.0)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            if (error.isNotEmpty()) {
                Text(text = error, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val ratingFloat = rating.toFloatOrNull()
                    when {
                        title.isBlank()    -> error = "Le titre ne peut pas être vide."
                        subtitle.isBlank() -> error = "Le sous-titre ne peut pas être vide."
                        ratingFloat == null || ratingFloat !in 0f..10f ->
                            error = "La note doit être entre 0 et 10."
                        else -> {
                            if (movieToEdit == null) {
                                viewModel.addMovie(title.trim(), subtitle.trim(), ratingFloat)
                            } else {
                                viewModel.updateMovie(
                                    movieToEdit.copy(
                                        title    = title.trim(),
                                        subtitle = subtitle.trim(),
                                        rating   = ratingFloat
                                    )
                                )
                            }
                            onNavigateBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (movieToEdit == null) "Ajouter" else "Sauvegarder")
            }

            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Annuler")
            }
        }
    }
}