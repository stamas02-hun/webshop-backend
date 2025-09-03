package org.backend.service;

import org.backend.model.ERole;
import org.backend.payload.request.RegisterRequest;
import org.backend.payload.response.Response;

public interface UserService {
	public Response registerUser(RegisterRequest registerRequest);

	public Response grantRole(long userId, ERole role);

	public Response revokeRole(long userId, ERole role);

	public Response deleteUser(long userId);
}
