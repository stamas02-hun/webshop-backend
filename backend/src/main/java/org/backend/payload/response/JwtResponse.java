package org.backend.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

@Getter
@Setter
public class JwtResponse {
	private long id;
	private String username;
	private String email;
	//private List<String> roles;
	private Collection< ? extends GrantedAuthority> roles;
	private String type = "Bearer";
	private String token;

	public JwtResponse(long id, String username, String email, Collection< ? extends GrantedAuthority> roles, String token) {
		this.id = id;
		this.username = username;
		this.email = email;
		this.roles = roles;
		this.token = token;
	}
}
