package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.model.User;
import org.backend.service.UserServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin
@RequiredArgsConstructor
public class UserController {
	private final UserServiceImpl userService;

	@GetMapping("/all")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<List<User>> getUsers() {
		return ResponseEntity.ok(userService.getAllUsers());
	}

	@GetMapping("/user")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<User> getUser(@RequestParam int id) {
		return ResponseEntity.ok(userService.getUser(id));
	}

	@DeleteMapping("/delete")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<String> deleteUser(@RequestParam int id) {
		return ResponseEntity.ok(userService.deleteUser(id).getMessage());
	}

	@PostMapping("/grant-role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<String> grantRole(@RequestParam int id, @RequestParam ERole role) {
		return ResponseEntity.ok(userService.grantRole(id, role).getMessage());
	}

	@PostMapping("/revoke-role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<String> revokeRole(@RequestParam int id, @RequestParam ERole role) {
		return ResponseEntity.ok(userService.revokeRole(id, role).getMessage());
	}
}
