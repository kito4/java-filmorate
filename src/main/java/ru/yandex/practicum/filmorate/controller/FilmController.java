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
import ru.yandex.practicum.filmorate.model.Film;

/**
 * Контроллер для работы с фильмами.
 */
@RestController
@Slf4j
public class FilmController {
	private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);
	private static final int MAX_DESCRIPTION_LENGTH = 200;

	private final Map<Integer, Film> films = new LinkedHashMap<>();
	private int nextId = 1;

	@PostMapping("/films")
	public Film create(@RequestBody Film film) {
		validate(film);
		film.setId(nextId++);
		films.put(film.getId(), film);
		log.info("Добавлен фильм: {}", film);
		return film;
	}

	@PutMapping("/films")
	public Film update(@RequestBody Film film) {
		if (!films.containsKey(film.getId())) {
			log.warn("Обновление не выполнено: фильм с id {} не найден", film.getId());
			throw new RuntimeException("Фильм с id " + film.getId() + " не найден");
		}
		validate(film);
		films.put(film.getId(), film);
		log.info("Обновлён фильм: {}", film);
		return film;
	}

	@GetMapping("/films")
	public Collection<Film> getAll() {
		log.info("Получен список всех фильмов, количество: {}", films.size());
		return films.values();
	}

	private void validate(Film film) {
		if (film == null) {
			log.warn("Валидация не пройдена: тело запроса не содержит фильм");
			throw new ValidationException("Тело запроса не содержит фильм");
		}
		if (film.getName() == null || film.getName().isBlank()) {
			log.warn("Валидация не пройдена: название фильма не может быть пустым");
			throw new ValidationException("Название фильма не может быть пустым");
		}
		if (film.getDescription() != null && film.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
			log.warn("Валидация не пройдена: длина описания фильма {} больше {}", film.getName(), MAX_DESCRIPTION_LENGTH);
			throw new ValidationException("Максимальная длина описания фильма — " + MAX_DESCRIPTION_LENGTH + " символов");
		}
		if (film.getReleaseDate() == null || film.getReleaseDate().isBefore(MIN_RELEASE_DATE)) {
			log.warn("Валидация не пройдена: дата релиза фильма {} раньше {}", film.getName(), MIN_RELEASE_DATE);
			throw new ValidationException("Дата релиза не может быть раньше " + MIN_RELEASE_DATE);
		}
		if (film.getDuration() <= 0) {
			log.warn("Валидация не пройдена: продолжительность фильма {} должна быть положительной", film.getName());
			throw new ValidationException("Продолжительность фильма должна быть положительной");
		}
	}
}
