package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository;
	private final RoleService roleService;
	private final PasswordEncoder passwordEncoder;

	@Override
	public Response registerUser(RegisterRequest registerRequest) {
		if (userRepository.existsByUsername(registerRequest.getUsername())) {
			return new Response(HttpStatus.BAD_REQUEST, "Username already registered");
		} else if (userRepository.existsByEmail(registerRequest.getEmail())) {
			return new Response(HttpStatus.BAD_REQUEST, "Email already registered");
		}

		User user = new User(registerRequest.getUsername(), passwordEncoder.encode(registerRequest.getPassword()), registerRequest.getEmail());
		Set<Role> roles = new HashSet<>();
		Role userRole = roleService.getRole(ERole.ROLE_USER);
		roles.add(userRole);
		user.setRoles(roles);
		userRepository.save(user);
		return new Response(HttpStatus.OK, "User registered successfully: " + user.getUsername());
	}

	@Override
	public Response grantRole(long userId, ERole role) {
		return null;
	}

	@Override
	public Response revokeRole(long userId, ERole role) {
		return null;
	}

	@Override
	public Response deleteUser(long userId) {
		User user = userRepository.findById(userId).orElse(null);
		if (user != null) {
			userRepository.delete(user);
			return new Response(HttpStatus.OK, "User deleted successfully: " + user.getUsername());
		} else {
			return new Response(HttpStatus.BAD_REQUEST, "User not found with id: " + userId);
		}
	}
}
