package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.exception.GlobalExceptionHandler;
import org.backend.exception.UserNotFoundException;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.backend.payload.response.Response;
import org.backend.service.UserService;
import org.backend.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

	@Mock
	private UserService userService;

	@InjectMocks
	private UserController userController;

	private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

	private MockMvc mockMvc;

	private static List<User> users;

	@BeforeAll
	static void init() {
		User user = new User();
		user.setId(1);
		user.setUsername("testuser");
		user.setEmail("test@mail.com");
		user.setPassword("******");
		user.setRoles(Set.of(new Role(1, ERole.ROLE_USER, Set.of())));
		users = List.of(user);
	}

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders
				.standaloneSetup(userController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.alwaysDo(print())
				.build();
	}

	@Test
	public void shouldReturnAllUsers() throws Exception {
		when(userService.getAllUsers()).thenReturn(users);

		mockMvc.perform(get("/users/all"))
				.andExpect(status().isOk())
				.andExpectAll(userListMatchers());

		verify(userService).getAllUsers();
	}

	@Test
	public void shouldReturnUserById() throws Exception {
		when(userService.getUser(1)).thenReturn(users.getFirst());

		mockMvc.perform(get("/users/user")
				.param("id", "1")
		)
				.andExpect(status().isOk())
				.andExpectAll(userMatchers());

		verify(userService).getUser(1);
	}

	@Test
	public void shouldNotReturnUserByIdIfIdIsMissing() throws Exception {
		mockMvc.perform(get("/users/user"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotReturnUserByIdIfUserNotFound() throws Exception {
		when(userService.getUser(1)).thenThrow(new UserNotFoundException("User not found"));

		mockMvc.perform(get("/users/user")
				.param("id", "1")
		)
				.andExpectAll(userNotFoundMatchers());

		verify(userService).getUser(1);
	}

	@Test
	public void shouldDeleteUser() throws Exception {
		when(userService.deleteUser(1)).thenReturn(new Response(HttpStatus.OK, "User deleted"));

		mockMvc.perform(delete("/users/delete")
				.param("id", "1")
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value("User deleted"));

		verify(userService).deleteUser(1);
	}

	@Test
	public void shouldNotDeleteUserIfUserNotFound() throws Exception {
		when(userService.deleteUser(1)).thenThrow(new UserNotFoundException("User not found"));

		mockMvc.perform(delete("/users/delete")
				.param("id", "1")
		)
				.andExpectAll(userNotFoundMatchers());

		verify(userService).deleteUser(1);
	}

	@Test
	public void shouldNotDeleteUserIfIdIsMissing() throws Exception {
		mockMvc.perform(delete("/users/delete"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotDeleteUserIfIdIsInvalid() throws Exception {
		mockMvc.perform(delete("/users/delete")
				.param("id", "asd")
		)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldGrantRoleToUser() throws Exception {
		when(userService.grantRole(1, ERole.ROLE_ADMIN)).thenReturn(new Response(HttpStatus.OK, "User granted role"));
		when(userService.getUser(1)).thenReturn(users.getFirst());

		mockMvc.perform(post("/users/grant-role")
				.param("id", "1")
				.param("role", "ROLE_ADMIN")
		)
				.andExpect(status().isOk())
				.andExpectAll(userMatchers());

		verify(userService).grantRole(1, ERole.ROLE_ADMIN);
		verify(userService).getUser(1);
	}

	@Test
	public void shouldNotGrantRoleToUserIfUserNotFound() throws Exception {
		when(userService.grantRole(1, ERole.ROLE_ADMIN)).thenThrow(new UserNotFoundException("User not found"));

		mockMvc.perform(post("/users/grant-role")
						.param("id", "1")
						.param("role", "ROLE_ADMIN")
				)
				.andExpectAll(userNotFoundMatchers());

		verify(userService).grantRole(1, ERole.ROLE_ADMIN);
		verifyNoMoreInteractions(userService);
	}

	@Test
	public void shouldNotGrantRoleToUserIfIdIsMissing() throws Exception {
		mockMvc.perform(post("/users/grant-role")
				.param("role", "ROLE_ADMIN")
		)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotGrantRoleToUserIfIdIsInvalid() throws Exception {
		mockMvc.perform(post("/users/grant-role")
						.param("id", "asd")
						.param("role", "ROLE_ADMIN")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotGrantRoleToUserIfRoleIsMissing() throws Exception {
		mockMvc.perform(post("/users/grant-role")
						.param("id", "1")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotGrantRoleToUserIfRoleIsInvalid() throws Exception {
		mockMvc.perform(post("/users/grant-role")
						.param("id", "1")
						.param("role", "asd")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldRevokeRoleToUser() throws Exception {
		when(userService.revokeRole(1, ERole.ROLE_ADMIN)).thenReturn(new Response(HttpStatus.OK, "User revokeed role"));
		when(userService.getUser(1)).thenReturn(users.getFirst());

		mockMvc.perform(post("/users/revoke-role")
						.param("id", "1")
						.param("role", "ROLE_ADMIN")
				)
				.andExpect(status().isOk())
				.andExpectAll(userMatchers());

		verify(userService).revokeRole(1, ERole.ROLE_ADMIN);
		verify(userService).getUser(1);
	}

	@Test
	public void shouldNotRevokeRoleToUserIfUserNotFound() throws Exception {
		when(userService.revokeRole(1, ERole.ROLE_ADMIN)).thenThrow(new UserNotFoundException("User not found"));

		mockMvc.perform(post("/users/revoke-role")
						.param("id", "1")
						.param("role", "ROLE_ADMIN")
				)
				.andExpectAll(userNotFoundMatchers());

		verify(userService).revokeRole(1, ERole.ROLE_ADMIN);
		verifyNoMoreInteractions(userService);
	}

	@Test
	public void shouldNotRevokeRoleToUserIfIdIsMissing() throws Exception {
		mockMvc.perform(post("/users/revoke-role")
						.param("role", "ROLE_ADMIN")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotRevokeRoleToUserIfIdIsInvalid() throws Exception {
		mockMvc.perform(post("/users/revoke-role")
						.param("id", "asd")
						.param("role", "ROLE_ADMIN")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotRevokeRoleToUserIfRoleIsMissing() throws Exception {
		mockMvc.perform(post("/users/revoke-role")
						.param("id", "1")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	@Test
	public void shouldNotRevokeRoleToUserIfRoleIsInvalid() throws Exception {
		mockMvc.perform(post("/users/revoke-role")
						.param("id", "1")
						.param("role", "asd")
				)
				.andExpect(status().isBadRequest());

		verifyNoInteractions(userService);
	}

	/*
	* search endpoint(s)
	* */

	private ResultMatcher[] userListMatchers() {
		return new ResultMatcher[] {
				jsonPath("$").isArray(),
				jsonPath("$").isNotEmpty(),
				jsonPath("$", hasSize(users.size())),
				jsonPath("$[0].id").value(users.getFirst().getId()),
				jsonPath("$[0].username").value(users.getFirst().getUsername()),
				jsonPath("$[0].email").value(users.getFirst().getEmail()),
				jsonPath("$[0].password").doesNotExist(),
				jsonPath("$[0].roles").isArray(),
				jsonPath("$[0].roles", hasSize(1))
		};
	}

	private ResultMatcher[] userMatchers() {
		return new ResultMatcher[] {
				jsonPath("$.id").value(users.size()),
				jsonPath("$.username").value(users.getFirst().getUsername()),
				jsonPath("$.email").value(users.getFirst().getEmail()),
				jsonPath("$.password").doesNotExist(),
				jsonPath("$.roles").isArray(),
				jsonPath("$.roles", hasSize(1))
		};
	}

	private ResultMatcher[] userNotFoundMatchers() {
		return new ResultMatcher[] {
				status().isNotFound(),
				jsonPath("$.status").value("NOT_FOUND"),
				jsonPath("$.message").value("User not found"),
		};
	}
}
