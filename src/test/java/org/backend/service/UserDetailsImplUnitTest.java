package org.backend.service;

import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserDetailsImplUnitTest {

	private User user;

	private Role userRole;

	private UserDetailsImpl userDetails;

	@BeforeEach
	public void initialize() {
		userRole = new Role();
		userRole.setId(1);
		userRole.setRole(ERole.ROLE_USER);

		user = new User();
		user.setId(1);
		user.setUsername("user");
		user.setPassword("password");
		user.setEmail("user@email.com");
		user.setRoles(Set.of(userRole));
	}

	@Test
	public void userDetailsBuildShouldCreateUserCorrectly() {
		userDetails = UserDetailsImpl.build(user);

		assertEquals(user.getId(), userDetails.getId());
		assertEquals(user.getUsername(), userDetails.getUsername());
		assertEquals(user.getPassword(), userDetails.getPassword());
		assertEquals(user.getEmail(), userDetails.getEmail());
		assertEquals(1, userDetails.getAuthorities().size());
		assertTrue(userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList().contains("ROLE_USER"));
	}

	@Test
	public void userDetailsAuthoritiesShouldBeEmptyWhenNoRoles() {
		user.setRoles(new HashSet<>());
		userDetails = UserDetailsImpl.build(user);

		assertTrue(userDetails.getAuthorities().isEmpty());
	}

	@Test
	public void userDetailsAuthoritiesShouldReturnAllRoles() {
		HashSet<Role> roles = new HashSet<>();
		roles.add(userRole);
		roles.add(new Role(2, ERole.ROLE_WORKER, new HashSet<>()));
		roles.add(new Role(3, ERole.ROLE_ADMIN, new HashSet<>()));
		user.setRoles(roles);
		userDetails = UserDetailsImpl.build(user);
		Set<String> userDetailsAuthorities = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());

		assertEquals(3, user.getRoles().size());
		assertTrue(userDetailsAuthorities.contains("ROLE_USER"));
		assertTrue(userDetailsAuthorities.contains("ROLE_WORKER"));
		assertTrue(userDetailsAuthorities.contains("ROLE_ADMIN"));
	}
}
