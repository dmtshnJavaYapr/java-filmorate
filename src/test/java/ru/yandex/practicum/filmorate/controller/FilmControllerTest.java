package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.Exceptions.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmControllerTest {

    private FilmController filmController;
    private Film film;

    @BeforeEach
    void setUp() {
        filmController = new FilmController();
        film = new Film();
        film.setName("Строгая мачеха снова напилась и устроила мне...");
        film.setDescription("");
        film.setReleaseDate(LocalDate.of(2022, 11, 6));
        film.setDuration(42);
    }

    @Test
    void shouldRejectEmptyName() {
        film.setName("");
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
        film.setName("   ");
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
    }

    @Test
    void shouldRejectDescriptionLongerThan200Characters() {
        film.setDescription("а".repeat(201));
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
    }

    @Test
    void shouldRejectReleaseDateBeforeFirstFilm() {
        film.setReleaseDate(LocalDate.of(1895, 12, 27));
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
    }

    @Test
    void shouldRejectNonPositiveDuration() {
        film.setDuration(-1);
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
        film.setDuration(0);
        assertThrows(ValidationException.class, () -> filmController.addFilm(film));
    }

    @Test
    void shouldAcceptFilmWithBoundaryValues() {
        film.setDescription("а".repeat(200));
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1);
        assertDoesNotThrow(() -> filmController.addFilm(film));
    }
}
