package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AuthService authService;

	@Test
	void registersUserWithoutReturningPasswordFields() throws Exception {
		when(authService.register(any(RegisterRequest.class)))
				.thenReturn(new RegisterResponse(UUID.randomUUID(), "Ada", "Lovelace", "ada@example.com", "Computing"));

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","programme":"Computing","password":"secure-pass"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.firstName").value("Ada"))
				.andExpect(jsonPath("$.lastName").value("Lovelace"))
				.andExpect(jsonPath("$.email").value("ada@example.com"))
				.andExpect(jsonPath("$.programme").value("Computing"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void rejectsInvalidRegistrationData() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"","lastName":"Lovelace","email":"invalid","programme":"","password":"short"}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returnsConflictWhenEmailAlreadyExists() throws Exception {
		when(authService.register(any(RegisterRequest.class)))
				.thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered"));

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","programme":"Computing","password":"secure-pass"}
						"""))
				.andExpect(status().isConflict());
	}
}
