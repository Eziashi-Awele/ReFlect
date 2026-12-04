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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(value = AuthController.class, properties = {
		"reflect.supabase.jwt.issuer-uri=https://project.example.supabase.co/auth/v1",
		"reflect.supabase.jwt.jwk-set-uri=https://project.example.supabase.co/auth/v1/.well-known/jwks.json"
})
@Import(SecurityConfig.class)
class AuthControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AuthService authService;

	@Test
	void servesLandingPageAtRootWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(forwardedUrl("index.html"));
	}

	@Test
	void servesLandingPageHtml() throws Exception {
		mockMvc.perform(get("/index.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("It's time to")))
				.andExpect(content().string(containsString("Everything you need to stay consistent")))
				.andExpect(content().string(containsString("href=\"/register.html\"")))
				.andExpect(content().string(containsString("href=\"/login.html\"")));
	}

	@Test
	void servesRegistrationPageWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/register.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Create your account")))
				.andExpect(content().string(containsString("name=\"firstName\"")))
				.andExpect(content().string(containsString("name=\"password\"")))
				.andExpect(content().string(containsString("href=\"/login.html\"")))
				.andExpect(content().string(containsString("src=\"./register.js\"")));
	}

	@Test
	void servesLoginPageWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/login.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Welcome back")))
				.andExpect(content().string(containsString("href=\"/register.html\"")))
				.andExpect(content().string(containsString("id=\"togglePassword\"")))
				.andExpect(content().string(containsString("toggle.setAttribute")))
				.andExpect(content().string(containsString("src=\"./login.js\"")));
	}

	@Test
	void servesSupabaseScriptsWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/supabase.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("@supabase/supabase-js@2")));
		mockMvc.perform(get("/supabase-config.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("SUPABASE_PUBLISHABLE_KEY")));
		mockMvc.perform(get("/register.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("auth.signUp")));
		mockMvc.perform(get("/login.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("auth.signInWithPassword")));
	}

	@Test
	void disablesLegacyCustomRegistrationEndpoint() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","programme":"Computing","password":"secure-pass"}
						"""))
				.andExpect(status().isUnauthorized());
	}
}
