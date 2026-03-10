package org.backend.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.backend.exception.EmailAlreadyRegisteredException;
import org.backend.exception.UserNotFoundException;
import org.backend.exception.UsernameAlreadyRegisteredException;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.model.User;
import org.backend.payload.request.PasswordEditRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.payload.response.UserDTO;
import org.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository;
	private final RoleService roleService;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final PageableHandlerMethodArgumentResolverCustomizer pageableCustomizer;

	@Override
	public UserDTO registerUser(RegisterRequest registerRequest) {
		if (userRepository.existsByUsername(registerRequest.getUsername())) {
			throw new UsernameAlreadyRegisteredException("Username is already taken");
		}

		if (userRepository.existsByEmail(registerRequest.getEmail())) {
			throw new EmailAlreadyRegisteredException("Email is already registered");
		}

		User user = new User(registerRequest.getUsername(), passwordEncoder.encode(registerRequest.getPassword()), registerRequest.getEmail());
		Set<Role> roles = new HashSet<>();
		Role userRole = roleService.getRole(ERole.ROLE_USER);
		roles.add(userRole);
		user.setRoles(roles);
		return userToUserDTO(userRepository.save(user));
	}

	@Override
	public Response editPassword(PasswordEditRequest passwordEditRequest) {
		User user = userRepository.findById(passwordEditRequest.getUserId()).orElse(null);
		if (user == null) return new Response(HttpStatus.BAD_REQUEST, "User not found");

		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), passwordEditRequest.getOldPassword()));
			user.setPassword(passwordEncoder.encode(passwordEditRequest.getNewPassword()));
			userRepository.save(user);
			return new Response(HttpStatus.OK, "Password changed successfully");
		}
		catch (AuthenticationException e) {
			return new Response(HttpStatus.UNAUTHORIZED, "Invalid password");
		}
	}

	@Override
	public Response grantRole(long userId, ERole role) {
		Role newRole = roleService.getRole(role);
		User user = userRepository.findById(userId).orElse(null);

		if (user == null) {
			return new Response(HttpStatus.BAD_REQUEST, "User doesn't exist");
		} else if (newRole == null) {
			return new Response(HttpStatus.BAD_REQUEST, "Role doesn't exist");
		} else {
			Set<Role> updatedRoles = user.getRoles();
			if (updatedRoles.contains(newRole)) {
				return new Response(HttpStatus.BAD_REQUEST, "Role already exists");
			}
			updatedRoles.add(newRole);
			user.setRoles(updatedRoles);
			userRepository.save(user);
			return new Response(HttpStatus.OK, "Role " + newRole.getRole() + " granted successfully to user: " + user.getUsername());
		}
	}

	@Override
	public Response revokeRole(long userId, ERole role) {
		Role oldRole = roleService.getRole(role);
		User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User (ID=" + userId + ") not found in database."));

		if (!user.getRoles().contains(oldRole)) {
			return new Response(HttpStatus.BAD_REQUEST, "User (" + user.getUsername() + ") does not have role: " + oldRole.getRole());
		} else if (user.getRoles().size() == 1) {
			if (role.name().equals("ROLE_USER")) {
				return new Response(HttpStatus.BAD_REQUEST, "Cannot remove USER role from " + user.getUsername() + " as it is their only role.");
			}
			else {
				Set<Role> updatedRoles = new HashSet<>();
				updatedRoles.add(roleService.getRole(ERole.ROLE_USER));
				user.setRoles(updatedRoles);
				userRepository.save(user);
				return new Response(HttpStatus.OK, "Role " + oldRole.getRole() + " revoked from: " + user.getUsername() + ", user role granted.");
			}
		} else {
			Set<Role> updatedRoles = user.getRoles();
			updatedRoles.remove(oldRole);
			user.setRoles(updatedRoles);
			userRepository.save(user);
			return new Response(HttpStatus.OK, "Role " + oldRole.getRole() + " revoked from: " + user.getUsername());
		}
	}

	@Override
	public Response deleteUser(long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User (ID=" + userId + ") not found in database."));
		userRepository.delete(user);
		return new Response(HttpStatus.OK, "User deleted successfully: " + user.getUsername());
	}

	@Override
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	@Override
	public Page<User> getAllUsersPaginated(Pageable pageable) {
		return userRepository.findAll(pageable);
	}

	@Override
	public User getUser(long userId) {
		return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User (ID=" + userId + ") not found in database."));
	}

	@Override
	public User updateUser(User user) {
		return userRepository.save(user);
	}

	@Override
	public Page<User> searchByUsernamePaginated(String username, Pageable pageable) {
		return userRepository.findByUsernameContainingIgnoreCase(username, pageable);
	}

	@Override
	public Page<User> getAllUsersByRolePaginated(ERole role, Pageable pageable) {
		return userRepository.findByRoles_Role(role, pageable);
	}

	@Override
	public Page<User> searchByUsernameAndRolePaginated(String username, ERole role, Pageable pageable) {
		return userRepository.findByRoles_RoleAndUsernameContainingIgnoreCase(role, username, pageable);
	}

	private UserDTO userToUserDTO(User user) {
		return new UserDTO(user.getId(), user.getUsername());
	}
}
