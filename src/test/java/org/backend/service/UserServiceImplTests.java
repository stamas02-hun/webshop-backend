package org.backend.service;

import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class UserServiceImplTests {

	@Mock
	private UserRepository userRepository;

	@Mock
	private RoleService roleService;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserServiceImpl userService;

	private RegisterRequest registerRequest;

	private User user;

	private Role role;


	@BeforeEach
	public void initialize() {
		MockitoAnnotations.openMocks(this);

		role = new Role();
		role.setId(1);
		role.setRole(ERole.ROLE_USER);
		Set<Role> roles = new HashSet<>();
		roles.add(role);

		user = new User();
		user.setUsername("testuser");
		user.setPassword("123456");
		user.setEmail("testuser@gmail.com");
		user.setRoles(roles);

		registerRequest = new RegisterRequest(user.getUsername(), user.getPassword(), user.getEmail());
	}

	@Test
	public void userServiceShouldSaveNewUser() {
		when(userRepository.existsByUsername(user.getUsername())).thenReturn(false);
		when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
		when(userRepository.save(user)).thenReturn(user);
		when(passwordEncoder.encode(user.getPassword())).thenReturn("encoded123456");

		Response response = userService.registerUser(registerRequest);

		assertEquals(response.getStatus(), HttpStatus.OK);
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	public void userServiceShouldNotSaveUserIfUsernameAlreadyExists() {
		when(userRepository.existsByUsername(user.getUsername())).thenReturn(true);

		Response response = userService.registerUser(registerRequest);

		assertEquals(response.getStatus(), HttpStatus.BAD_REQUEST);
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	public void userServiceShouldNotSaveUserIfEmailAlreadyExists() {
		when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

		Response response = userService.registerUser(registerRequest);

		assertEquals(response.getStatus(), HttpStatus.BAD_REQUEST);
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	public void userServiceShouldGrantRoleToUser() {
		Role adminRole = new Role();
		adminRole.setId(2);
		adminRole.setRole(ERole.ROLE_ADMIN);

		when(roleService.getRole(ERole.ROLE_ADMIN)).thenReturn(adminRole);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.grantRole(user.getId(), ERole.ROLE_ADMIN);

		assertEquals(response.getStatus(), HttpStatus.OK);
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	public void userServiceShouldNotGrantRoleToUserIfRoleNotFound() {
		when(roleService.getRole(ERole.ROLE_ADMIN)).thenReturn(null);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.grantRole(1, ERole.ROLE_ADMIN);

		assertEquals(response.getStatus(), HttpStatus.BAD_REQUEST);
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	public void userServiceShouldNotGrantRoleToUserIfRoleAlreadyExists() {
		when(roleService.getRole(ERole.ROLE_USER)).thenReturn(role);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.grantRole(1, ERole.ROLE_USER);

		assertEquals(response.getStatus(), HttpStatus.BAD_REQUEST);
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	public void userServiceShouldRevokeRoleFromUser() {
		Role adminRole = new Role();
		adminRole.setId(2);
		adminRole.setRole(ERole.ROLE_ADMIN);
		user.getRoles().add(adminRole);

		when(roleService.getRole(ERole.ROLE_ADMIN)).thenReturn(adminRole);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.revokeRole(user.getId(), ERole.ROLE_ADMIN);

		assertEquals(response.getStatus(), HttpStatus.OK);
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	public void userServiceShouldReplaceRoleFromUserWithUserRoleIfLastRole() {
		Role adminRole = new Role();
		adminRole.setId(2);
		adminRole.setRole(ERole.ROLE_ADMIN);
		user.setRoles(Set.of(adminRole));

		when(roleService.getRole(ERole.ROLE_ADMIN)).thenReturn(adminRole);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.revokeRole(user.getId(), ERole.ROLE_ADMIN);

		assertEquals(response.getStatus(), HttpStatus.OK);
		verify(userRepository, times(1)).save(any(User.class));
	}

	@Test
	public void userServiceShouldNotRevokeUserRoleIfLastRole() {
		when(roleService.getRole(ERole.ROLE_USER)).thenReturn(role);
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.revokeRole(user.getId(), ERole.ROLE_USER);

		assertEquals(response.getStatus(), HttpStatus.BAD_REQUEST);
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	public void userServiceShouldDeleteUser() {
		when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

		Response response = userService.deleteUser(user.getId());

		assertEquals(response.getStatus(), HttpStatus.OK);
		verify(userRepository, times(1)).delete(user);
	}
}
