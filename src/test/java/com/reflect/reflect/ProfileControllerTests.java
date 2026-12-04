package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ProfileController.class, properties = {
		"reflect.supabase.jwt.issuer-uri=https://project.example.supabase.co/auth/v1",
		"reflect.supabase.jwt.jwk-set-uri=https://project.example.supabase.co/auth/v1/.well-known/jwks.json"
})
@Import(SecurityConfig.class)
class ProfileControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProfileService profileService;

	@Test
	void requiresAuthenticationForCurrentProfile() throws Exception {
		mockMvc.perform(get("/api/me"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void returnsProfileForAuthenticatedJwtSubject() throws Exception {
		UUID userId = UUID.randomUUID();
		when(profileService.getOrCreateProfile(any()))
				.thenReturn(new Profile(userId, "Ada", "Lovelace", "ada@example.com", "Computing"));

		mockMvc.perform(get("/api/me").with(jwt().jwt(jwt -> jwt.subject(userId.toString()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userId.toString()))
				.andExpect(jsonPath("$.firstName").value("Ada"))
				.andExpect(jsonPath("$.programme").value("Computing"));

		verify(profileService).getOrCreateProfile(org.mockito.ArgumentMatchers.argThat(
				jwt -> userId.toString().equals(jwt.getSubject())));
	}
}
