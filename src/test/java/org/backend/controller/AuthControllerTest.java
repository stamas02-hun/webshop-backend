package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.backend.exception.EmailAlreadyRegisteredException;
import org.backend.exception.GlobalExceptionHandler;
import org.backend.exception.UsernameAlreadyRegisteredException;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.UserDTO;
import org.backend.security.jwt.JwtUtils;
import org.backend.service.AddressService;
import org.backend.service.UserDetailServiceImpl;
import org.backend.service.UserDetailsImpl;
import org.backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Field;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private UserService userService;

	@Mock
	private JwtUtils jwtUtils;

	@Mock
	private UserDetailServiceImpl userDetailServiceImpl;

	@Mock
	private AddressService addressService;

	@InjectMocks
	private AuthController authController;

	private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

	private MockMvc mockMvc;

	@BeforeEach
	void setup() throws NoSuchFieldException, IllegalAccessException {
		Field field = AuthController.class.getDeclaredField("cookieMaxAge");
		field.setAccessible(true);
		field.setInt(authController, 600);

		mockMvc = MockMvcBuilders
				.standaloneSetup(authController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.alwaysDo(print())
				.build();
	}

	@Test
	public void shouldLoginSuccessfully() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();

		Authentication authentication = mock(Authentication.class);

		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
		when(authentication.getPrincipal()).thenReturn(userDetails);
		when(jwtUtils.generateToken(userDetails)).thenReturn("accessToken");
		when(jwtUtils.generateRefreshToken(userDetails)).thenReturn("refreshToken");

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(createLoginRequest()))
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userDetails.getId()))
				.andExpect(jsonPath("$.username").value(userDetails.getUsername()))
				.andExpect(jsonPath("$.email").value(userDetails.getEmail()))
				.andExpect(jsonPath("$.token").value("accessToken"))
				.andExpect(cookie().exists("refreshToken"))
				.andExpect(cookie().value("refreshToken", "refreshToken"));
	}

	@Test
	public void shouldFailToLogin() throws Exception {
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenThrow(new BadCredentialsException("Bad credentials"));

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(createLoginRequest()))
		)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("Bad credentials"));
	}

	@Test
	public void shouldRefreshAccessToken() throws Exception {
		Cookie refreshCookie = new Cookie("refreshToken", "refreshToken");

		UserDetailsImpl userDetails = createUserDetails();

		when(jwtUtils.validateToken("refreshToken")).thenReturn(true);
		when(jwtUtils.getUsernameFromToken("refreshToken")).thenReturn("testuser");
		when(jwtUtils.generateToken(userDetails)).thenReturn("newAccessToken");
		when(userDetailServiceImpl.loadUserByUsername(userDetails.getUsername())).thenReturn(userDetails);

		mockMvc.perform(post("/auth/refresh")
				.cookie(refreshCookie)
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value("newAccessToken"));
	}

	@Test
	public void shouldNotRefreshAccessTokenIsRefreshTokenIsInvalid() throws Exception {
		Cookie refreshCookie = new Cookie("refreshToken", "invalidToken");

		when(jwtUtils.validateToken("invalidToken")).thenReturn(false);

		mockMvc.perform(post("/auth/refresh")
				.cookie(refreshCookie)
		)
				.andExpect(status().isUnauthorized());
	}

	@Test
	public void shouldNotRefreshAccessTokenIfRefreshTokenIsMissing() throws Exception {
		Cookie refreshCookie = new Cookie("asd", "asd");

		mockMvc.perform(post("/auth/refresh")
						.cookie(refreshCookie)
				)
				.andExpect(status().isNotFound());
	}

	@Test
	public void shouldNotRefreshAccessTokenIfCookieIsMissing() throws Exception {
		mockMvc.perform(post("/auth/refresh"))
				.andExpect(status().isNotFound());
	}

	@Test
	public void shouldRegisterUser() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();
		UserDTO userDTO = new UserDTO(1L, "testuser");

		when(userService.registerUser(any(RegisterRequest.class))).thenReturn(userDTO);

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(registerRequest))
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(userDTO.userId()))
				.andExpect(jsonPath("$.username").value(userDTO.username()));
	}

	@Test
	public void shouldNotRegisterUserIfUsernameIsInvalid() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();
		registerRequest.setUsername("");

		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(registerRequest))
		)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotRegisterUserIfUsernameIsTaken() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();

		when(userService.registerUser(any(RegisterRequest.class))).thenThrow(new UsernameAlreadyRegisteredException("Username taken"));

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(registerRequest))
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotRegisterUserIfPasswordIsMissing() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();
		registerRequest.setPassword("");

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(registerRequest))
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotRegisterUserIfEmailIsMissing() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();
		registerRequest.setEmail("");

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(registerRequest))
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotRegisterUserIfEmailIsInvalid() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();
		registerRequest.setEmail("invalidEmail");

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(registerRequest))
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotRegisterUserIfEmailIsTaken() throws Exception {
		RegisterRequest registerRequest = createRegisterRequest();

		when(userService.registerUser(any(RegisterRequest.class))).thenThrow(new EmailAlreadyRegisteredException("Username taken"));

		mockMvc.perform(post("/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(mapper.writeValueAsString(registerRequest))
				)
				.andExpect(status().isBadRequest());
	}

	/*
	* POST /auth/edit-password
	* GET /auth/get-addresses
	* POST /auth/new-address
	* DELETE /auth/delete-address
	* */

	private UserDetailsImpl createUserDetails() {
		return new UserDetailsImpl(
				1L,
				"testuser",
				"password",
				"test@mail.com",
				Set.of()
		);
	}

	private LoginRequest createLoginRequest() {
		LoginRequest loginRequest = new LoginRequest();
		loginRequest.setUsername("testuser");
		loginRequest.setPassword("password");
		return loginRequest;
	}

	private RegisterRequest createRegisterRequest() {
		return new RegisterRequest(
				"testuser",
				"password",
				"test@mail.com"
		);
	}
}
