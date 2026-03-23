package com.example.movieapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.movieapp.data.local.MovieDao
import com.example.movieapp.data.local.MovieDatabase
import com.example.movieapp.data.local.MovieEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieDaoTest {

    private lateinit var database: MovieDatabase
    private lateinit var dao: MovieDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            MovieDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.movieDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndReadMovie() = runTest {
        val movie = MovieEntity(
            title    = "Inception",
            subtitle = "Sci-Fi · 2010",
            rating   = 8.8f
        )
        dao.insert(movie)
        val result = dao.getAllMovies().first()
        assertEquals(1, result.size)
        assertEquals("Inception", result[0].title)
    }

    @Test
    fun deleteMovie() = runTest {
        val movie = MovieEntity(
            title    = "Parasite",
            subtitle = "Thriller · 2019",
            rating   = 8.6f
        )
        dao.insert(movie)
        val inserted = dao.getAllMovies().first().first()
        dao.delete(inserted)
        val result = dao.getAllMovies().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun updateMovie() = runTest {
        val movie = MovieEntity(
            title    = "Interstellar",
            subtitle = "Sci-Fi · 2014",
            rating   = 8.5f
        )
        dao.insert(movie)
        val inserted = dao.getAllMovies().first().first()
        dao.update(inserted.copy(rating = 9.0f))
        val updated = dao.getAllMovies().first().first()
        assertEquals(9.0f, updated.rating)
    }

    @Test
    fun getFavoritesOnly() = runTest {
        dao.insert(MovieEntity(
            title = "Film A", subtitle = "Genre · 2020",
            rating = 7f, isFavorite = true
        ))
        dao.insert(MovieEntity(
            title = "Film B", subtitle = "Genre · 2021",
            rating = 8f, isFavorite = false
        ))
        val favs = dao.getFavorites().first()
        assertEquals(1, favs.size)
        assertEquals("Film A", favs[0].title)
    }

    @Test
    fun searchByTitle() = runTest {
        dao.insert(MovieEntity(
            title = "The Dark Knight",
            subtitle = "Action · 2008",
            rating = 9.0f
        ))
        dao.insert(MovieEntity(
            title = "Inception",
            subtitle = "Sci-Fi · 2010",
            rating = 8.8f
        ))
        val result = dao.searchByTitle("dark").first()
        assertEquals(1, result.size)
        assertEquals("The Dark Knight", result[0].title)
    }
}