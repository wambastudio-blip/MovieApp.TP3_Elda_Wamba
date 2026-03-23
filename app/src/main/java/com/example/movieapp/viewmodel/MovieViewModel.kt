package com.example.movieapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.datastore.UserPreferences
import com.example.movieapp.data.local.MovieDatabase
import com.example.movieapp.data.local.MovieEntity
import com.example.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MovieRepository
    private val userPreferences: UserPreferences

    val isDarkMode: StateFlow<Boolean>
    val showFavoritesOnly: StateFlow<Boolean>

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val movies: StateFlow<List<MovieEntity>>

    init {
        val dao = MovieDatabase.getDatabase(application).movieDao()
        repository    = MovieRepository(dao)
        userPreferences = UserPreferences(application)

        isDarkMode = userPreferences.isDarkMode
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

        showFavoritesOnly = userPreferences.showFavoritesOnly
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

        movies = combine(showFavoritesOnly, _searchQuery) { fav, q -> Pair(fav, q) }
            .flatMapLatest { (fav, query) ->
                when {
                    query.isNotBlank() -> repository.searchByTitle(query)
                    fav                -> repository.favorites
                    else               -> repository.allMovies
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun toggleDarkMode(enabled: Boolean) = viewModelScope.launch {
        userPreferences.setDarkMode(enabled)
    }

    fun toggleShowFavoritesOnly(enabled: Boolean) = viewModelScope.launch {
        userPreferences.setShowFavoritesOnly(enabled)
    }

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun addMovie(title: String, subtitle: String, rating: Float) = viewModelScope.launch {
        repository.insert(MovieEntity(title = title, subtitle = subtitle, rating = rating))
    }

    fun updateMovie(movie: MovieEntity) = viewModelScope.launch { repository.update(movie) }
    fun deleteMovie(movie: MovieEntity) = viewModelScope.launch { repository.delete(movie) }

    fun toggleFavorite(movie: MovieEntity) = viewModelScope.launch {
        repository.update(movie.copy(isFavorite = !movie.isFavorite))
    }

    fun seedIfEmpty() = viewModelScope.launch {
        movies.first().let { list ->
            if (list.isEmpty()) {
                listOf(
                    MovieEntity(title = "Inception",                subtitle = "Science-Fiction · 2010", rating = 8.8f),
                    MovieEntity(title = "The Dark Knight",          subtitle = "Action · 2008",          rating = 9.0f),
                    MovieEntity(title = "Interstellar",             subtitle = "Science-Fiction · 2014", rating = 8.6f),
                    MovieEntity(title = "Parasite",                 subtitle = "Thriller · 2019",        rating = 8.6f),
                    MovieEntity(title = "The Shawshank Redemption", subtitle = "Drame · 1994",           rating = 9.3f),
                    MovieEntity(title = "Spirited Away",            subtitle = "Animation · 2001",       rating = 8.6f),
                    MovieEntity(title = "The Godfather",            subtitle = "Crime · 1972",           rating = 9.2f),
                    MovieEntity(title = "Pulp Fiction",             subtitle = "Crime · 1994",           rating = 8.9f),
                ).forEach { repository.insert(it) }
            }
        }
    }
}