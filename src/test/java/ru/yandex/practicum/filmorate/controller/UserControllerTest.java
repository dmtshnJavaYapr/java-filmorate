package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.Exceptions.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Slf4j
class UserControllerTest {

    private UserController userController;
    private User user;

    @BeforeEach
    public void setUp() {
        userController = new UserController();
        user = new User();
        user.setName("Гойда Аят-Оглы");
        user.setBirthday(LocalDate.of(1980, 12, 12));
        user.setEmail("goyda@gmail.com");
        user.setLogin("goyda");
    }


    @Test
    void shouldRejectEmailWithoutAtSign() {
        user.setEmail("goydaslav.com");
        assertThrows(ResponseStatusException.class, () -> userController.addUser(user));
    }

    @Test
    void shouldRejectWithoutLogin() {
        user.setLogin("");
        assertThrows(ResponseStatusException.class, () -> userController.addUser(user));
    }

    @Test
    void shouldBeLoginForNameFieldIfNameShouldEmpty() {
        log.debug("Проверка на пустое имя");
        user.setName("");
        userController.addUser(user);
        log.debug("Сделали имя пустым, должен быть логин на месте имени\n" + user.toString());
        Assertions.assertEquals("goyda", userController.getUsers().get(user.getId()).getName());
    }

    @Test
    void shouldRejectIfLoginEmptyOrContainsSpacesNotAtTheEdges() {
        user.setLogin(null);
        assertThrows(ResponseStatusException.class, () -> userController.addUser(user));
        user.setLogin("I have balls");
        assertThrows(ResponseStatusException.class, () -> userController.addUser(user));
    }

    @Test
    void shouldRejectIfDateOfBirthInFuture() {
        user.setBirthday(LocalDate.of(4562, 11, 2));
        assertThrows(ResponseStatusException.class, () -> userController.addUser(user));
    }
}
