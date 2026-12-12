package ru.yandex.practicum.filmorate.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

/**
 * Тесты валидации данных фильма.
 */
class FilmControllerTest {
	private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);

	private FilmController controller;
	private Film film;

	@BeforeEach
	void setUp() {
		controller = new FilmController();
		film = new Film();
		film.setName("nisi eiusmod");
		film.setDescription("adipisicing");
		film.setReleaseDate(LocalDate.of(1967, 3, 25));
		film.setDuration(100);
	}

	@Test
	void create_validFilm_returnsFilmWithId() {
		Film created = controller.create(film);

		assertEquals(1, created.getId());
		assertEquals(List.of(film), new ArrayList<>(controller.getAll()));
	}

	@Test
	void create_nullFilm_throwsValidationException() {
		assertThrows(ValidationException.class, () -> controller.create(null));
	}

	@Test
	void create_nullName_throwsValidationException() {
		film.setName(null);

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void create_blankName_throwsValidationException() {
		film.setName("   ");

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void create_descriptionLength200_createsFilm() {
		film.setDescription("a".repeat(200));

		assertDoesNotThrow(() -> controller.create(film));
	}

	@Test
	void create_descriptionLength201_throwsValidationException() {
		film.setDescription("a".repeat(201));

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void create_releaseDateOnBoundary_createsFilm() {
		film.setReleaseDate(MIN_RELEASE_DATE);

		assertDoesNotThrow(() -> controller.create(film));
	}

	@Test
	void create_releaseDateBeforeBoundary_throwsValidationException() {
		film.setReleaseDate(MIN_RELEASE_DATE.minusDays(1));

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void create_zeroDuration_throwsValidationException() {
		film.setDuration(0);

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void create_negativeDuration_throwsValidationException() {
		film.setDuration(-1);

		assertThrows(ValidationException.class, () -> controller.create(film));
	}

	@Test
	void update_existingFilm_updatesFilm() {
		controller.create(film);
		film.setName("Film Updated");
		film.setDuration(190);

		Film updated = controller.update(film);

		assertEquals("Film Updated", updated.getName());
		assertEquals(1, controller.getAll().size());
	}

	@Test
	void update_unknownId_throwsRuntimeException() {
		film.setId(9999);

		assertThrows(RuntimeException.class, () -> controller.update(film));
	}

	@Test
	void update_invalidFilm_throwsValidationException() {
		controller.create(film);
		film.setDuration(-200);

		assertThrows(ValidationException.class, () -> controller.update(film));
	}
}
