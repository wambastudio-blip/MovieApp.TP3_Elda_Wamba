package com.example.movieapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movieapp.data.local.MovieEntity
import com.example.movieapp.ui.screen.AddEditMovieScreen
import com.example.movieapp.ui.screen.MovieScreen
import com.example.movieapp.ui.theme.MovieAppTheme
import com.example.movieapp.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MovieViewModel = viewModel()

            LaunchedEffect(Unit) { viewModel.seedIfEmpty() }

            val isDarkMode by viewModel.isDarkMode.collectAsState()

            var movieToEdit  by remember { mutableStateOf<MovieEntity?>(null) }
            var showAddEdit  by remember { mutableStateOf(false) }

            MovieAppTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
                    if (showAddEdit) {
                        AddEditMovieScreen(
                            viewModel    = viewModel,
                            movieToEdit  = movieToEdit,
                            onNavigateBack = {
                                showAddEdit = false
                                movieToEdit = null
                            }
                        )
                    } else {
                        MovieScreen(
                            viewModel = viewModel,
                            onNavigateToAddEdit = { movie ->
                                movieToEdit = movie
                                showAddEdit = true
                            }
                        )
                    }
                }
            }
        }
    }
}