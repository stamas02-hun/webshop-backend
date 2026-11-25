package org.backend.service;

import org.backend.model.ERole;
import org.backend.model.User;
import org.backend.payload.request.PasswordEditRequest;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;
import org.backend.payload.response.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
	public UserDTO registerUser(RegisterRequest registerRequest);

	public Response editPassword(PasswordEditRequest passwordEditRequest, long userId);

	public Response grantRole(long userId, ERole role);

	public Response revokeRole(long userId, ERole role);

	public Response deleteUser(long userId);

	public List<User> getAllUsers();

	public User getUser(long userId);

	public User updateUser(User user);

	public Page<User> getAllUsersPaginated(Pageable pageable);

	public Page<User> searchByUsernamePaginated(String username, Pageable pageable);

	public Page<User> getAllUsersByRolePaginated(ERole role, Pageable pageable);

	public Page<User> searchByUsernameAndRolePaginated(String username, ERole role, Pageable pageable);
}
