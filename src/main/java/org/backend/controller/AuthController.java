package org.backend.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.payload.response.JwtResponse;
import org.backend.security.jwt.JwtUtils;
import org.backend.service.UserDetailServiceImpl;
import org.backend.service.UserDetailsImpl;
import org.backend.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UserDetailServiceImpl userDetailService;
	private final UserService userService;
	private final JwtUtils jwtUtils;
	private final UserDetailServiceImpl userDetailServiceImpl;

	@Value("${webshop.app.jwtRefreshExpMs}")
	private int cookieMaxAge;

	/*@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		String token = jwtUtils.generateToken(authentication);
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

		return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), userDetails.getAuthorities(), token));
	}*/

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest, HttpServletResponse response) {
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

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
		String refreshToken = Arrays.stream(request.getCookies()).filter(c -> c.getName().equals("refreshToken")).findFirst().map(Cookie::getValue).orElseThrow(() -> new RuntimeException("Refresh token not found"));

		if (!jwtUtils.validateToken(refreshToken)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String username = jwtUtils.getUsernameFromToken(refreshToken);
		UserDetailsImpl userDetails = (UserDetailsImpl) userDetailServiceImpl.loadUserByUsername(username);

		String accessToken = jwtUtils.generateToken(userDetails);
		//return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), userDetails.getAuthorities(), accessToken));
		return ResponseEntity.ok(accessToken);
	}

	@PostMapping("/register")
	public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
		Response response = userService.registerUser(registerRequest);
		return ResponseEntity.status(response.getStatus()).body(response.getMessage());
	}

	@PostMapping("/grant-role")
	public ResponseEntity<String> grantRole(@RequestParam int userId, @RequestParam ERole role) {
		Response response = userService.grantRole(userId, role);
		return ResponseEntity.status(response.getStatus()).body(response.getMessage());
	}
}
