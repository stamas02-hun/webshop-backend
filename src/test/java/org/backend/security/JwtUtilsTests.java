package org.backend.security;

import org.backend.security.jwt.JwtUtils;
import org.backend.service.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilsTests {

	private JwtUtils jwtUtils;

	@BeforeEach
	void initialize() {
		jwtUtils = new JwtUtils();
		ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "ABCDEFGHIJKLMNOPQRSTUVWXYZ012345ABCDEFGHIJKLMNOPQRSTUVWXYZ01234501234567890123456789012345678901234567890123456789");
		ReflectionTestUtils.setField(jwtUtils, "jwtExpInMs", 360000000);
	}

	@Test
	void jwtUtilsGenerateAndValidateTokenShouldWork() {
		UserDetailsImpl userDetails = new UserDetailsImpl(1, "testuser", "******", "test@mail.com", Collections.emptySet());
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
		String token = jwtUtils.generateToken(authentication);

		assertNotNull(token);
		assertTrue(jwtUtils.validateToken(token));
		assertEquals(jwtUtils.getUsernameFromToken(token), authentication.getName());
	}

	@Test
	void jwtUtilsValidateTokenShouldReturnFalseForInvalidToken() {
		assertFalse(jwtUtils.validateToken("InvalidToken"));
	}
}
