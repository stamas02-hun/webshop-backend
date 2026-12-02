package org.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.backend.model.User;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
public class AuthSecurityIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper mapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void setup() {
		userRepository.deleteAll();
	}

	@Test
	public void shouldLoginSuccessfully() throws Exception {
		LoginRequest request = new LoginRequest("testUser", "testPassword");
		User user = saveTestUser();

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId()))
				.andExpect(jsonPath("$.username").value(user.getUsername()))
				.andExpect(jsonPath("$.email").value(user.getEmail()))
				.andExpect(jsonPath("$.roles").isArray())
				.andExpect(jsonPath("$.roles", hasSize(user.getRoles().size())))
				.andExpect(jsonPath("$.token").exists())
				.andExpect(jsonPath("$.type").value("Bearer"))
				.andExpect(cookie().exists("refreshToken"));
	}

	@Test
	public void shouldNotLoginWithBadCredentials() throws Exception {
		LoginRequest request = new LoginRequest("testUser", "testPassword");

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isUnauthorized());
	}

	@Test
	public void shouldRegisterSuccessfully() throws Exception {
		RegisterRequest request = new RegisterRequest(
				"testUser",
				"testPassword",
				"test@mail.com"
		);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(request.getUsername()))
				.andExpect(jsonPath("$.userId").isNumber());

		assertTrue(userRepository.findByUsername(request.getUsername()).isPresent());
	}

	@Test
	public void shouldNotRegisterIfEmailIsTaken() throws Exception {
		User user = saveTestUser();
		RegisterRequest request = new RegisterRequest(
				"testUser2",
				"testPassword",
				user.getEmail()
		);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Email is already registered"))
				.andExpect(jsonPath("$.field").value("email"));
	}

	@Test
	public void shouldNotRegisterIfUsernameIsTaken() throws Exception {
		User user = saveTestUser();
		RegisterRequest request = new RegisterRequest(
			user.getUsername(),
			"testPassword",
			"test2@mail.com"
		);

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(request))
				)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Username is already taken"))
				.andExpect(jsonPath("$.field").value("username"));
	}

	private User saveTestUser() {
		User testUser = new User(
				"testUser",
				passwordEncoder.encode("testPassword"),
				"test@mail.com"
		);

		return userRepository.save(testUser);
	}
}
