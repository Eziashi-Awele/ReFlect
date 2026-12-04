package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = DashboardController.class, properties = {
		"reflect.supabase.jwt.issuer-uri=https://project.example.supabase.co/auth/v1",
		"reflect.supabase.jwt.jwk-set-uri=https://project.example.supabase.co/auth/v1/.well-known/jwks.json"
})
@Import(SecurityConfig.class)
class DashboardControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DashboardService dashboardService;

	@Test
	void requiresAuthenticationForDashboard() throws Exception {
		mockMvc.perform(get("/api/dashboard"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void returnsBackendDashboardForAuthenticatedStudent() throws Exception {
		UUID profileId = UUID.randomUUID();
		Profile profile = new Profile(profileId, "Ada", "Lovelace", "ada@example.com", "Computing");
		DashboardResponse response = new DashboardResponse(ProfileResponse.from(profile), 2, List.of(), 0, 0, 0,
				List.of(), List.of(), 0);
		when(dashboardService.getDashboard(org.mockito.ArgumentMatchers.any())).thenReturn(response);

		mockMvc.perform(get("/api/dashboard")
				.with(jwt().jwt(jwt -> jwt.subject(profileId.toString()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.student.firstName").value("Ada"))
				.andExpect(jsonPath("$.activeGoalCount").value(2));
	}
}
