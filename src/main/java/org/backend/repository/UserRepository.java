package org.backend.repository;

import org.backend.model.ERole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.backend.model.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

	Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

	Page<User> findByRoles_Role(ERole role, Pageable pageable);

	Page<User> findByRoles_RoleAndUsernameContainingIgnoreCase(ERole role, String name, Pageable pageable);
}
