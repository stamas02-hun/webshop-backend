package org.backend.service;

import org.backend.model.ERole;
import org.backend.model.Role;

public interface RoleService {
	Role getRole(ERole role);
}
