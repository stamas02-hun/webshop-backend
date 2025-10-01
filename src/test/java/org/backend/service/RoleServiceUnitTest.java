package org.backend.service;

import org.backend.exception.RoleNotFoundException;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class RoleServiceUnitTest {

	@Mock
	private RoleRepository roleRepository;

	@InjectMocks
	private RoleServiceImpl roleService;

	private Role role;

	@BeforeEach
	public void initialize() {
		MockitoAnnotations.openMocks(this);
		role = new Role();
		role.setId(1);
		role.setRole(ERole.ROLE_USER);
	}

	@Test
	public void RoleServiceShouldReturnRole() {
		when(roleRepository.findByRole(ERole.ROLE_USER)).thenReturn(Optional.of(role));

		Role response = roleService.getRole(ERole.ROLE_USER);

		assertNotNull(response);
		assertEquals(ERole.ROLE_USER, response.getRole());
		assertEquals(role.getId(), response.getId());
	}

	@Test
	public void RoleServiceShouldReturnNullIfRoleNotFound() {
		when(roleRepository.findByRole(ERole.ROLE_USER)).thenReturn(Optional.empty());

		assertThrows(RoleNotFoundException.class, () -> {
			roleService.getRole(ERole.ROLE_USER);
		});
	}
}