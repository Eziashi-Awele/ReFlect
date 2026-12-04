package com.reflect.reflect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"reflect.supabase.jwt.issuer-uri=https://project.example.supabase.co/auth/v1",
		"reflect.supabase.jwt.jwk-set-uri=https://project.example.supabase.co/auth/v1/.well-known/jwks.json"
})
class ReflectApplicationTests {

	@Test
	void contextLoads() {
	}

}
