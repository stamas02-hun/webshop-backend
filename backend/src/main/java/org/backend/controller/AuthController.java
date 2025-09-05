package org.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.payload.request.LoginRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.payload.response.JwtResponse;
import org.backend.security.jwt.JwtUtils;
import org.backend.service.UserDetailsImpl;
import org.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin
@RequiredArgsConstructor
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final JwtUtils jwtUtils;

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		String token = jwtUtils.generateToken(authentication);
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

		return ResponseEntity.ok(new JwtResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), userDetails.getAuthorities(), token));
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
