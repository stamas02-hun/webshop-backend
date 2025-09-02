package org.backend.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.backend.model.User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
public class UserDetailsImpl implements UserDetails {
	@Getter
	private long id;

	private String username;

	@JsonIgnore
	private String password;

	@Getter
	private String email;

	private Collection<? extends GrantedAuthority> authorities;

	//private List<String> roles;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	public static UserDetailsImpl build(User user) {
		List<GrantedAuthority> authoritiesList = user.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getRole().name())).collect(Collectors.toList());
		List<String> rolesList = user.getRoles().stream().map(role -> role.getRole().name()).toList();
		return new UserDetailsImpl(user.getId(), user.getUsername(), user.getPassword(), user.getEmail(), authoritiesList);
	}
}
