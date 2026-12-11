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
import ru.yandex.practicum.filmorate.model.User;

/**
 * Тесты валидации данных пользователя.
 */
class UserControllerTest {
	private UserController controller;
	private User user;

	@BeforeEach
	void setUp() {
		controller = new UserController();
		user = new User();
		user.setEmail("mail@mail.ru");
		user.setLogin("dolore");
		user.setName("Nick Name");
		user.setBirthday(LocalDate.of(1946, 8, 20));
	}

	@Test
	void create_validUser_returnsUserWithId() {
		User created = controller.create(user);

		assertEquals(1, created.getId());
		assertEquals(List.of(user), new ArrayList<>(controller.getAll()));
	}

	@Test
	void create_nullUser_throwsValidationException() {
		assertThrows(ValidationException.class, () -> controller.create(null));
	}

	@Test
	void create_emptyName_nameEqualsLogin() {
		user.setName("");

		User created = controller.create(user);

		assertEquals("dolore", created.getName());
	}

	@Test
	void create_nullName_nameEqualsLogin() {
		user.setName(null);

		User created = controller.create(user);

		assertEquals("dolore", created.getName());
	}

	@Test
	void create_nullEmail_throwsValidationException() {
		user.setEmail(null);

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void create_emailWithoutAt_throwsValidationException() {
		user.setEmail("mail.ru");

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void create_nullLogin_throwsValidationException() {
		user.setLogin(null);

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void create_loginWithSpace_throwsValidationException() {
		user.setLogin("dolore ullamco");

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void create_birthdayToday_createsUser() {
		user.setBirthday(LocalDate.now());

		assertDoesNotThrow(() -> controller.create(user));
	}

	@Test
	void create_birthdayInFuture_throwsValidationException() {
		user.setBirthday(LocalDate.now().plusDays(1));

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void create_nullBirthday_throwsValidationException() {
		user.setBirthday(null);

		assertThrows(ValidationException.class, () -> controller.create(user));
	}

	@Test
	void update_existingUser_updatesUser() {
		controller.create(user);
		user.setEmail("mail@yandex.ru");

		User updated = controller.update(user);

		assertEquals("mail@yandex.ru", updated.getEmail());
	}

	@Test
	void update_unknownId_throwsRuntimeException() {
		user.setId(9999);

		assertThrows(RuntimeException.class, () -> controller.update(user));
	}
}
