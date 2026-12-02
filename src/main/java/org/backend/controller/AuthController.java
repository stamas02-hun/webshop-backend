package org.backend.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.exception.CookieNotFoundException;
import org.backend.model.Address;
import org.backend.model.ERole;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.PasswordEditRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.request.UserAddressRequest;
import org.backend.payload.response.Response;
import org.backend.payload.response.JwtResponse;
import org.backend.payload.response.UserDTO;
import org.backend.security.jwt.JwtUtils;
import org.backend.service.AddressService;
import org.backend.service.UserDetailServiceImpl;
import org.backend.service.UserDetailsImpl;
import org.backend.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j(topic = "securityLogger")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final JwtUtils jwtUtils;
	private final UserDetailServiceImpl userDetailServiceImpl;
	private final AddressService addressService;

	@Value("${webshop.app.jwtRefreshExpMs}")
	private int cookieMaxAge;

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
			String accessToken = jwtUtils.generateToken(userDetails);
			String refreshToken = jwtUtils.generateRefreshToken(userDetails);
			Cookie cookie = new Cookie("refreshToken", refreshToken);
			cookie.setHttpOnly(true);
			cookie.setSecure(true);
			cookie.setPath("/");
			cookie.setMaxAge(cookieMaxAge);
			response.addCookie(cookie);

			return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), userDetails.getAuthorities(), accessToken));
		}
		catch (AuthenticationException e) {
			log.warn("Failed login attempt: Username={}, Reason={}, IP={}", loginRequest.getUsername(), e.getMessage(), request.getRemoteAddr());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Bad credentials"));
		}
	}

	@GetMapping("/verify")
	@PreAuthorize("hasRole('ROLE_USER') || hasRole('ROLE_WORKER') || hasRole('ROLE_ADMIN')")
	public ResponseEntity<?> verify(Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), userDetails.getAuthorities(), null));
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(HttpServletRequest request) {
		if (request.getCookies() == null) throw new CookieNotFoundException("Missing cookies");
		String refreshToken = Arrays.stream(request.getCookies()).filter(c -> c.getName().equals("refreshToken")).findFirst().map(Cookie::getValue).orElseThrow(() -> new CookieNotFoundException("Refresh token not found"));

		if (!jwtUtils.validateToken(refreshToken)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String username = jwtUtils.getUsernameFromToken(refreshToken);
		UserDetailsImpl userDetails = (UserDetailsImpl) userDetailServiceImpl.loadUserByUsername(username);

		String accessToken = jwtUtils.generateToken(userDetails);
		return ResponseEntity.ok(accessToken);
	}

	@PostMapping("/register")
	public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest registerRequest) {
		UserDTO user = userService.registerUser(registerRequest);
		return ResponseEntity.status(HttpStatus.OK).body(user);
	}

	@PostMapping("/edit-password")
	public ResponseEntity<String> editPassword(@RequestBody @Valid PasswordEditRequest  passwordEditRequest, Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		Response response = userService.editPassword(passwordEditRequest, userDetails.getId());
		return ResponseEntity.status(response.getStatus()).body(response.getMessage());
	}

	@GetMapping("/get-addresses")
	public ResponseEntity<Set<Address>> getSavedAddresses(Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return ResponseEntity.ok(addressService.getUserAddresses(userDetails.getId()));
	}

	@PostMapping("/new-address")
	public ResponseEntity<Set<Address>> addNewAddress(@RequestBody @Valid UserAddressRequest  userAddressRequest, Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return ResponseEntity.ok(addressService.saveUserAddress(userAddressRequest, userDetails.getId()));
	}

	@DeleteMapping("/delete-address")
	public ResponseEntity<Set<Address>> deleteUserAddress(@RequestParam long addressId, Authentication authentication) {
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return ResponseEntity.ok(addressService.deleteUserAddress(userDetails.getId(), addressId));
	}

	@PostMapping("/grant-role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<String> grantRole(@RequestParam int userId, @RequestParam ERole role) {
		Response response = userService.grantRole(userId, role);
		return ResponseEntity.status(response.getStatus()).body(response.getMessage());
	}
}
