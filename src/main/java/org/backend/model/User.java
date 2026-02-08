package org.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(	name = "users",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = "username"),
				@UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@NotBlank(message = "Missing username!")
	@Length(min = 5, max = 30, message = "The length of the username must be between 5 and 30 characters!")
	private String username;

	@JsonIgnore
	@NotBlank(message = "Missing password!")
	private String password;

	@NotBlank(message = "Missing e-mail address!")
	@Length(min = 5, max = 50, message = "The length of the e-mail address must be between 5 and 50 characters!")
	@Pattern(regexp = "[a-zA-Z0-9.]{3,}@[a-zA-Z]{3,}.[a-zA-Z]{2,}", message = "Invalid e-mail address!")
	private String email;

	@ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.DETACH)
	@JoinTable(
			name = "users_roles",
			joinColumns = {@JoinColumn(name = "USER_ID", referencedColumnName = "ID")},
			inverseJoinColumns = {@JoinColumn(name = "ROLE_ID", referencedColumnName = "ID")}
	)
	private Set<Role> roles = new HashSet<>();

	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
	@JoinTable(
			name = "users_addresses",
			joinColumns = {@JoinColumn(name = "USER_ID", referencedColumnName = "ID")},
			inverseJoinColumns = {@JoinColumn(name = "ADDRESS_ID", referencedColumnName = "ID")}
	)
	private Set<Address> addresses = new HashSet<>();

	public User(String username, String password, String email) {
		this.username = username;
		this.password = password;
		this.email = email;
	}
}
