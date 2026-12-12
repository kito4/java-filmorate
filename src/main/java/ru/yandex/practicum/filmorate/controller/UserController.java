package ru.yandex.practicum.filmorate.controller;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

/**
 * Контроллер для работы с пользователями.
 */
@RestController
@Slf4j
public class UserController {
	private final Map<Integer, User> users = new LinkedHashMap<>();
	private int nextId = 1;

	@PostMapping("/users")
	public User create(@RequestBody User user) {
		validate(user);
		if (user.getName() == null || user.getName().isBlank()) {
			user.setName(user.getLogin());
		}
		user.setId(nextId++);
		users.put(user.getId(), user);
		log.info("Добавлен пользователь: {}", user);
		return user;
	}

	@PutMapping("/users")
	public User update(@RequestBody User user) {
		if (!users.containsKey(user.getId())) {
			log.warn("Обновление не выполнено: пользователь с id {} не найден", user.getId());
			throw new RuntimeException("Пользователь с id " + user.getId() + " не найден");
		}
		validate(user);
		if (user.getName() == null || user.getName().isBlank()) {
			user.setName(user.getLogin());
		}
		users.put(user.getId(), user);
		log.info("Обновлён пользователь: {}", user);
		return user;
	}

	@GetMapping("/users")
	public Collection<User> getAll() {
		log.info("Получен список всех пользователей, количество: {}", users.size());
		return users.values();
	}

	private void validate(User user) {
		if (user == null) {
			log.warn("Валидация не пройдена: тело запроса не содержит пользователя");
			throw new ValidationException("Тело запроса не содержит пользователя");
		}
		if (user.getEmail() == null || user.getEmail().isBlank()) {
			log.warn("Валидация не пройдена: электронная почта не может быть пустой");
			throw new ValidationException("Электронная почта не может быть пустой");
		}
		if (!user.getEmail().contains("@")) {
			log.warn("Валидация не пройдена: электронная почта {} должна содержать символ @", user.getEmail());
			throw new ValidationException("Электронная почта должна содержать символ @");
		}
		if (user.getLogin() == null || user.getLogin().isBlank()) {
			log.warn("Валидация не пройдена: логин не может быть пустым");
			throw new ValidationException("Логин не может быть пустым");
		}
		if (user.getLogin().contains(" ")) {
			log.warn("Валидация не пройдена: логин {} не должен содержать пробелы", user.getLogin());
			throw new ValidationException("Логин не должен содержать пробелы");
		}
		if (user.getBirthday() == null || user.getBirthday().isAfter(LocalDate.now())) {
			log.warn("Валидация не пройдена: дата рождения {} не может быть в будущем", user.getBirthday());
			throw new ValidationException("Дата рождения не может быть в будущем");
		}
	}
}
