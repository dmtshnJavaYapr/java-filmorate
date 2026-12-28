package ru.yandex.practicum.filmorate.controller;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private int nextUserId = 1;
    @Getter
    private final Map<Integer, User> users = new HashMap<>();

    @GetMapping
    public Collection<User> findAll() {
        log.info("Получили запрос на всех пользователей");
        return List.copyOf(users.values());
    }

    @PostMapping
    public User addUser(@RequestBody User user) {
        log.info("Запрос на добавление пользователя с ID - " + nextUserId);
        log.debug(user.toString());

        validateUser(user);
        user.setId(nextUserId++);
        users.put(user.getId(), user);
        return user;
    }

    @PutMapping
    public User updateUser(@RequestBody User newUser) {
        log.info("Запрос на обновление данных пользователя");
        int id = newUser.getId();
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите положительный id пользователя");
        }

        User oldUser = users.get(id);

        if (oldUser == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с id = " + id + " не найден");
        }

        log.info("Нашли пользователя с указанным Id");

        User updatedUser = new User();
        updatedUser.setId(id);
        updatedUser.setEmail(newUser.getEmail() != null ? newUser.getEmail() : oldUser.getEmail());
        updatedUser.setLogin(newUser.getLogin() != null ? newUser.getLogin() : oldUser.getLogin());
        updatedUser.setName(newUser.getName() != null ? newUser.getName() : oldUser.getName());
        updatedUser.setBirthday(newUser.getBirthday() != null ? newUser.getBirthday() : oldUser.getBirthday());

        validateUser(updatedUser);
        users.put(id, updatedUser);
        return updatedUser;
    }

    private void validateUser(User user) {
        log.info("Проверяем переданного пользователя с ID " + user.getId() + " на корректность");

        log.debug("Проверяем на наличие email и '@' в нем. ID " + user.getId());
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            log.debug("Не нашли email или '@' в нем. ID " + user.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Электронная почта должна содержать @");
        }

        String login = user.getLogin();
        log.debug("Проверяем на наличие логина и пробелов внутри него. ID " + user.getId());
        if (login == null || login.isBlank() || login.codePoints().anyMatch(Character::isWhitespace)) {
            log.debug("Не нашли логин или в нем есть пробелы. ID " + user.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите логин без пробелов");
        }

        log.debug("Проверяем на наличие дня рождения и не в будущем ли дата. ID + user.getId()");
        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            log.debug("Не нашли дату или она в будущем. ID " + user.getId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Дата рождения не может быть в будущем");
        }

        log.debug("Не проверка на ошибку! Просто ищем имя пользователя. ID " + user.getId());
        if (user.getName() == null || user.getName().isBlank()) {
            log.debug("Не нашли имя пользователя, подставляем на его место логин");
            user.setName(login);
        }

        log.debug("Проверка пользователя с ID " + user.getId() + " прошла");
    }
}
