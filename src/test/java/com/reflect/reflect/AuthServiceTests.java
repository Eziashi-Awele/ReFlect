package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTests {

	private final UserRepository userRepository = mock(UserRepository.class);
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	private final AuthService authService = new AuthService(userRepository, passwordEncoder);

	@Test
	void hashesPasswordBeforeSavingUser() {
		RegisterRequest request = new RegisterRequest("Ada", "Lovelace", "ada@example.com", "Computing",
				"secure-pass");
		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		authService.register(request);

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(userCaptor.capture());
		assertTrue(passwordEncoder.matches(request.password(), userCaptor.getValue().getPasswordHash()));
	}

	@Test
	void rejectsAlreadyRegisteredEmailWithoutSaving() {
		RegisterRequest request = new RegisterRequest("Ada", "Lovelace", "ada@example.com", "Computing",
				"secure-pass");
		when(userRepository.existsByEmail(request.email())).thenReturn(true);

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> authService.register(request));

		assertEquals(409, exception.getStatusCode().value());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void returnsConflictForConcurrentDuplicateEmail() {
		RegisterRequest request = new RegisterRequest("Ada", "Lovelace", "ada@example.com", "Computing",
				"secure-pass");
		when(userRepository.existsByEmail(request.email())).thenReturn(false, true);
		when(userRepository.save(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> authService.register(request));

		assertEquals(409, exception.getStatusCode().value());
	}
}
