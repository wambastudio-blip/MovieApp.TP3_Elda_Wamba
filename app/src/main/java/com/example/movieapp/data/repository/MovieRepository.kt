package com.example.movieapp.data.repository

import com.example.movieapp.data.local.MovieDao
import com.example.movieapp.data.local.MovieEntity
import kotlinx.coroutines.flow.Flow

class MovieRepository(private val dao: MovieDao) {

    val allMovies: Flow<List<MovieEntity>> = dao.getAllMovies()
    val favorites: Flow<List<MovieEntity>> = dao.getFavorites()

    fun searchByTitle(query: String): Flow<List<MovieEntity>> =
        dao.searchByTitle(query)

    suspend fun insert(movie: MovieEntity)  = dao.insert(movie)
    suspend fun update(movie: MovieEntity)  = dao.update(movie)
    suspend fun delete(movie: MovieEntity)  = dao.delete(movie)
}