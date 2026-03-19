package org.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.exception.UserNotFoundException;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.backend.payload.request.RegisterRequest;
import org.backend.repository.RoleRepository;
import org.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserServiceIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void init() {
		userRepository.deleteAll();
		Role userRole = roleRepository.findByRole(ERole.ROLE_USER).orElseThrow();
		Role adminRole = roleRepository.findByRole(ERole.ROLE_ADMIN).orElseThrow();

		/*User testUser = new User();
		testUser.setUsername("testUser");
		testUser.setPassword("123456");
		testUser.setEmail("testuser@mail.com");
		testUser.setRoles(Set.of(userRole));
		testUser = userRepository.save(testUser);*/

		User testAdmin = new User();
		testAdmin.setUsername("testAdmin");
		testAdmin.setPassword("123456");
		testAdmin.setEmail("testadmin@mail.com");
		testAdmin.setRoles(Set.of(adminRole));
		testAdmin = userRepository.save(testAdmin);	}

	@Test
	public void registrationShouldBeSuccessful() throws Exception {
		RegisterRequest request = new RegisterRequest("testuser", "pw", "user@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isOk());
	}

	@Test
	public void registrationShouldFailIfUsernameOrEmailIsTaken() throws Exception {
		//registering first new user
		RegisterRequest newUser = new RegisterRequest("testuser", "pw", "test@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(newUser)));

		//register attempt with an already registered username
		RegisterRequest requestWithTakenUsername = new RegisterRequest("testuser", "pw", "test2@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(requestWithTakenUsername))).andExpect(status().isBadRequest());

		//register attempt with an already registered email
		RegisterRequest requestWithTakenEmail = new RegisterRequest("testuser2", "pw", "test@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(requestWithTakenEmail))).andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testAdmin")
	public void shouldGrantRoleToUserUnlessUserAlreadyHasSaidRole() throws Exception {
		RegisterRequest request = new RegisterRequest("GrantRoleTest", "pw", "grt@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		User user = userRepository.findByUsername("GrantRoleTest").orElseThrow(() -> new UserNotFoundException("User not found"));
		mockMvc.perform(post("/users/grant-role?id=" + user.getId() + "&role=ROLE_ADMIN")).andExpect(status().isOk());

		User updatedUser = userRepository.findByUsername("GrantRoleTest").orElseThrow(() -> new UserNotFoundException("User not found"));
		boolean hasAdminRole = updatedUser.getRoles().stream().anyMatch(role -> role.getRole().equals(ERole.ROLE_ADMIN));
		assertTrue(hasAdminRole, "User should now have admin role.");

		//Second call with same role should fail
		mockMvc.perform(post("/users/grant-role?id=" + user.getId() + "&role=ROLE_ADMIN")).andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testAdmin")
	public void shouldFailToGrantRoleIfRoleNotFound() throws Exception {
		RegisterRequest request = new RegisterRequest("GrantRoleTest2", "pw", "grt2@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		User user = userRepository.findByUsername("GrantRoleTest2").orElseThrow(() -> new UserNotFoundException("User not found"));
		mockMvc.perform(post("/users/grant-role?id=" + user.getId() + "&role=ROLE_UNKNOWN")).andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testAdmin")
	public void shouldRevokeRoleFromUserIfUserHasSaidRole() throws Exception {
		RegisterRequest request = new RegisterRequest("RevokeRoleTest", "pw", "rrt@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		User user = userRepository.findByUsername("RevokeRoleTest").orElseThrow(() -> new UserNotFoundException("User not found"));
		mockMvc.perform(post("/users/grant-role?id=" + user.getId() + "&role=ROLE_ADMIN"));
		mockMvc.perform(post("/users/revoke-role?id=" + user.getId() + "&role=ROLE_ADMIN")).andExpect(status().isOk());

		User updatedUser = userRepository.findByUsername("RevokeRoleTest").orElseThrow(() -> new UserNotFoundException("User not found"));
		boolean hasAdminRole = updatedUser.getRoles().stream().anyMatch(role -> role.getRole().equals(ERole.ROLE_ADMIN));
		assertFalse(hasAdminRole, "User should no longer have admin role.");

		//Second call with same role should fail
		mockMvc.perform(post("/users/revoke-role?id=" + user.getId() + "&role=ROLE_ADMIN")).andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testAdmin")
	public void shouldDeleteUserIfExists() throws Exception {
		RegisterRequest request = new RegisterRequest("DeleteUserTest", "pw", "delete@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		User user = userRepository.findByUsername("DeleteUserTest").orElseThrow(() -> new UserNotFoundException("User not found"));
		mockMvc.perform(delete("/users/delete?id=" + user.getId())).andExpect(status().isOk());

		User updatedUser = userRepository.findByUsername("DeleteUserTest").orElse(null);
		assertNull(updatedUser, "User should be deleted");

		//Call should fail if no user exists by provided ID
		mockMvc.perform(delete("/users/delete?id=" + user.getId())).andExpect(status().isBadRequest());
	}

	@Test
	@WithUserDetails(value = "testAdmin")
	public void shouldListAndSearchUsersPaginated() throws Exception {
		//empty user page
		mockMvc.perform(get("/users/page").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));

		RegisterRequest request = new RegisterRequest("testuser1", "pw", "test1@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		request = new RegisterRequest("testuser2", "pw", "test2@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		request = new RegisterRequest("testuser3", "pw", "test3@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		request = new RegisterRequest("testuser4", "pw", "test4@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
		request = new RegisterRequest("testuser4_2", "pw", "test42@mail.com");
		mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));

		//User page with 5 users
		mockMvc.perform(get("/users/page").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(5));

		//Search result with 1 user
		mockMvc.perform(get("/users/search").param("u", "testuser1").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].username").value("testuser1"));

		//Search result with multiple users
		mockMvc.perform(get("/users/search").param("u", "user4").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].username").value("testuser4"))
				.andExpect(jsonPath("$.content[1].username").value("testuser4_2"));
	}
}