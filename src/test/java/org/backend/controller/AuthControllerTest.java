package org.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.backend.exception.*;
import org.backend.model.Address;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.PasswordEditRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.request.UserAddressRequest;
import org.backend.payload.response.Response;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

	@Test
	public void shouldEditPassword() throws Exception {
		PasswordEditRequest request = createPasswordEditRequest();
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(userService.editPassword(any(PasswordEditRequest.class), eq(userDetails.getId()))).thenReturn(new Response(HttpStatus.OK, "Password changed successfully"));

		mockMvc.perform(post("/auth/edit-password")
				.principal(authentication)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value("Password changed successfully"));
	}

	@Test
	public void shouldNotEditPasswordIfPasswordIsInvalid() throws Exception {
		PasswordEditRequest request = createPasswordEditRequest();
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(userService.editPassword(any(PasswordEditRequest.class), anyLong())).thenReturn(new Response(HttpStatus.UNAUTHORIZED, "Invalid password"));

		mockMvc.perform(post("/auth/edit-password")
				.principal(authentication)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$").value("Invalid password"));
	}

	@Test
	public void shouldNotEditPasswordIfRequestBodyIsMissing() throws Exception {
		mockMvc.perform(post("/auth/edit-password"))
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotEditPasswordIfRequestBodyIsInvalid() throws Exception {
		PasswordEditRequest request = createInvalidPasswordEditRequest();

		mockMvc.perform(post("/auth/edit-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Missing old password"))
				.andExpect(jsonPath("$.field").value("oldPasswordInput"));
	}

	@Test
	public void shouldGetUserAddresses() throws Exception {
		Set<Address> addresses = createAddresses();

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(addressService.getUserAddresses(anyLong())).thenReturn(addresses);

		mockMvc.perform(get("/auth/get-addresses")
				.principal(authentication)
		)
				.andExpect(status().isOk())
				.andExpectAll(addressListMatchers());
	}

	@Test
	public void shouldReturnEmptyArrayIfUserHasNoAddresses() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(addressService.getUserAddresses(anyLong())).thenReturn(Set.of());

		mockMvc.perform(get("/auth/get-addresses")
				.principal(authentication)
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	public void shouldNotGetUserAddressesIfUserIsNotFound() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(addressService.getUserAddresses(anyLong())).thenThrow(new UserNotFoundException("User not found"));

		mockMvc.perform(get("/auth/get-addresses")
				.principal(authentication)
		)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value("NOT_FOUND"))
				.andExpect(jsonPath("$.message").value("User not found"));
	}

	@Test
	public void shouldSaveNewUserAddress() throws Exception {
		UserAddressRequest request = new UserAddressRequest(
				"Test county",
				"01234",
				"Test City",
				"Test street",
				"1/A",
				"Test info"
		);

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		Set<Address> addresses = createAddresses();

		when(addressService.saveUserAddress(any(UserAddressRequest.class), eq(1L))).thenReturn(addresses);

		mockMvc.perform(post("/auth/new-address")
				.principal(authentication)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isOk())
				.andExpectAll(addressListMatchers());
	}

	@Test
	public void shouldNotSaveNewUserAddressIfRequestIsInvalid() throws Exception {
		UserAddressRequest request = new UserAddressRequest(
				"",
				"01234",
				"Test City",
				"Test street",
				"1/A",
				"Test info"
		);

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		mockMvc.perform(post("/auth/new-address")
				.principal(authentication)
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(request))
		)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("countyInput"))
				.andExpect(jsonPath("$.message").value("Missing address county"));
	}

	@Test
	public void shouldNotSaveNewUserAddressIfRequestBodyIsMissing() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		mockMvc.perform(post("/auth/new-address").principal(authentication))
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldDeleteUserAddress() throws Exception {
		Set<Address> addresses = createAddresses();

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(addressService.deleteUserAddress(anyLong(), anyLong())).thenReturn(addresses);

		mockMvc.perform(delete("/auth/delete-address")
				.principal(authentication)
				.param("addressId", "2")
		)
				.andExpect(status().isOk())
				.andExpectAll(addressListMatchers());
	}

	@Test
	public void shouldNotDeleteUserAddressIfUserIsNotFound() throws Exception {
		when(addressService.deleteUserAddress(anyLong(), anyLong())).thenThrow(new UserNotFoundException("User not found"));

		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		mockMvc.perform(delete("/auth/delete-address")
				.principal(authentication)
				.param("addressId", "2")
		)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value("NOT_FOUND"))
				.andExpect(jsonPath("$.message").value("User not found"));
	}

	@Test
	public void shouldNotDeleteUserAddressIfAddressIdIsMissing() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		mockMvc.perform(delete("/auth/delete-address")
				.principal(authentication)
		)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotDeleteUserAddressIfAddressIdIsInvalid() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		mockMvc.perform(delete("/auth/delete-address")
				.principal(authentication)
				.param("addressId", "asd")
		)
				.andExpect(status().isBadRequest());
	}

	@Test
	public void shouldNotDeleteUserAddressIfAddressIsNotFound() throws Exception {
		UserDetailsImpl userDetails = createUserDetails();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

		when(addressService.deleteUserAddress(anyLong(), anyLong())).thenThrow(new AddressNotFoundException("Address not found"));

		mockMvc.perform(delete("/auth/delete-address")
						.principal(authentication)
						.param("addressId", "2")
				)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$").value("Address not found"));
	}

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
		return new LoginRequest("testuser", "password");
	}

	private RegisterRequest createRegisterRequest() {
		return new RegisterRequest(
				"testuser",
				"password",
				"test@mail.com"
		);
	}

	private PasswordEditRequest createPasswordEditRequest() {
		return new PasswordEditRequest(
				"oldPassword",
				"newPassword"
		);
	}

	private PasswordEditRequest createInvalidPasswordEditRequest() {
		return new PasswordEditRequest(
				null,
				"newPassword"
		);
	}

	private Set<Address> createAddresses() {
		Set<Address> addresses = new HashSet<>();

		for (int i = 0; i < 3; i++) {
			addresses.add(new Address(
					i,
					"Test County",
					"01234",
					"Test City",
					"Test Street",
					i + "/A",
					"Test additional info"
			));
		}

		return addresses;
	}

	private ResultMatcher[] addressListMatchers() {
		return new ResultMatcher[] {
				jsonPath("$").isArray(),
				jsonPath("$[*].id").exists(),
				jsonPath("$[*].county").exists(),
				jsonPath("$[*].postalCode").exists(),
				jsonPath("$[*].city").exists(),
				jsonPath("$[*].street").exists(),
				jsonPath("$[*].houseNumber").exists(),
				jsonPath("$[*].additionalInfo").exists()
		};
	}
}
