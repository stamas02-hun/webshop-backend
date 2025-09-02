package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.model.ERole;
import org.backend.model.Role;
import org.backend.repository.RoleRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
	private final RoleRepository roleRepository;

	@Override
	public Role getRole(ERole role) {
		return roleRepository.findByRole(role).orElse(null);
	}
}
