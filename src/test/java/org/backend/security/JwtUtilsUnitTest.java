package org.backend.security;

import org.backend.security.jwt.JwtUtils;
import org.backend.service.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilsUnitTest {

	private static JwtUtils jwtUtils;

	@BeforeEach
	void initialize() {
		jwtUtils = new JwtUtils();
		ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "01234567890123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
		ReflectionTestUtils.setField(jwtUtils, "jwtExpInMs", 360000000);
	}

	@Test
	void jwtUtilsGenerateAndValidateTokenShouldWork() {
		UserDetailsImpl userDetails = new UserDetailsImpl(1, "testuser", "******", "test@mail.com", Collections.emptySet());
		String token = jwtUtils.generateToken(userDetails);

		assertNotNull(token);
		assertTrue(jwtUtils.validateToken(token));
		assertEquals(jwtUtils.getUsernameFromToken(token), userDetails.getUsername());
	}

	@Test
	void jwtUtilsValidateTokenShouldReturnFalseForInvalidToken() {
		assertFalse(jwtUtils.validateToken("InvalidToken"));
	}

	@Test
	void validateTokenShouldReturnFalseForExpiredToken() throws InterruptedException {
		ReflectionTestUtils.setField(jwtUtils, "jwtExpInMs", 50);
		UserDetailsImpl userDetails = new UserDetailsImpl(1, "testuser", "******", "test@mail.com", Collections.emptySet());
		String token = jwtUtils.generateToken(userDetails);
		Thread.sleep(100);
		assertFalse(jwtUtils.validateToken(token));
	}
}
