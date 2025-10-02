package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.model.User;
import org.backend.payload.response.Response;
import org.backend.service.UserServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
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
	public ResponseEntity<User> grantRole(@RequestParam int id, @RequestParam ERole role) {
		Response response = userService.grantRole(id, role);
		//return ResponseEntity.status(response.getStatus()).body(response.getMessage());
		return ResponseEntity.status(response.getStatus()).body(userService.getUser(id));
	}

	@PostMapping("/revoke-role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<User> revokeRole(@RequestParam int id, @RequestParam ERole role) {
		Response response = userService.revokeRole(id, role);
		return ResponseEntity.status(response.getStatus()).body(userService.getUser(id));

	}

	@GetMapping("/page")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<Page<User>> getUsersByPage(@RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(userService.getAllUsersPaginated(PageRequest.of(page, size)));
	}

	@GetMapping("/search")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<Page<User>> getUsersBySearch(@RequestParam String u, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(userService.searchByUsernamePaginated(u, PageRequest.of(page, size)));
	}

	@GetMapping("/role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<Page<User>> getUsersByRole(@RequestParam ERole r, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(userService.getAllUsersByRolePaginated(r, PageRequest.of(page, size)));
	}

	@GetMapping("/search-with-role")
	@PreAuthorize("hasRole('ROLE_ADMIN')")
	public ResponseEntity<Page<User>> getUsersByUsernameAndRole(@RequestParam String u, @RequestParam ERole r, @RequestParam int page, @RequestParam int size) {
		return ResponseEntity.ok(userService.searchByUsernameAndRolePaginated(u, r, PageRequest.of(page, size)));
	}
}
