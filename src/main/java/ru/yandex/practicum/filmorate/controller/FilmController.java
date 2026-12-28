package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.Exceptions.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private static int nextFilmId = 1;
    public static LocalDate firstFilmReleaseDate = LocalDate.of(1895, 12, 28);
    private final Map<Integer, Film> films = new HashMap<>();

    @GetMapping
    public synchronized Collection<Film> findAll() {
        log.info("Получили запрос на все фильмы");
        List<Film> result = List.copyOf(films.values());
        log.info("Отдали все фильмы");
        return result;
    }

    @PostMapping
    public synchronized Film addFilm(@RequestBody Film film) {
        if (hasInvalidFields(film)) {
            throw new ValidationException("Переданы неправильные значения фильма с Id - " + film.getId() +
                    "\nСмотри лог");
        }

        film.setId(nextFilmId);
        films.put(film.getId(), film);
        nextFilmId++;

        return film;
    }

    @PutMapping
    public Film updateFilm(@RequestBody Film newFilm) {
        log.info("Запрос на обновление фильма");

        Integer id = newFilm.getId();
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите положительный id фильма");
        }

        Film oldFilm = films.get(id);
        if (oldFilm == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильм с id = " + id + " не найден");
        }

        Film updatedFilm = new Film();
        updatedFilm.setId(id);
        updatedFilm.setName(newFilm.getName() != null ? newFilm.getName() : oldFilm.getName());
        updatedFilm.setDescription(newFilm.getDescription() != null
                ? newFilm.getDescription() : oldFilm.getDescription());
        updatedFilm.setReleaseDate(newFilm.getReleaseDate() != null
                ? newFilm.getReleaseDate() : oldFilm.getReleaseDate());
        updatedFilm.setDuration(newFilm.getDuration() != null ? newFilm.getDuration() : oldFilm.getDuration());

        if (hasInvalidFields(updatedFilm)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Переданы неправильные значения фильма");
        }

        films.replace(id, updatedFilm);
        return updatedFilm;
    }

    private boolean hasInvalidFields(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.debug("Имя фильма отсутствует или пустое. ID - " + film.getId());
            return false;
        }

        if (film.getDescription() == null) {
            log.debug("Попытка добавить фильм с пустым описанием. ID - " + film.getId());
            return false;
        }

        if (film.getDescription().length() > 200) {
            log.debug("Попытка добавить фильм с описанием длиннее 200 символов. ID - " + film.getId());
            return false;
        }

        if (film.getReleaseDate() == null) {
            log.debug("Попытка добавить фильм без даты выхода. ID - " + film.getId());
            return false;
        }

        if (film.getReleaseDate().isBefore(firstFilmReleaseDate)) {
            log.debug("Попытка добавить фильм с датой выхода до 28 декабря 1895. ID - " + film.getId());
            return false;
        }

        if (film.getDuration() == null || film.getDuration() <= 0) {
            log.debug("Попытка добавить фильм с отсутствующей или нулевой длительностью. ID - " + film.getId());
            return false;
        }

        return true;
    }
}
