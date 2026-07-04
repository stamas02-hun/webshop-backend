package org.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pictures")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Picture {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private String path;

	@Column(name = "path_sm")
	@JsonProperty("path-sm")
	private String pathSm;

	@Column(name = "path_md")
	@JsonProperty("path-md")
	private String pathMd;

	public Picture(String path, String pathSm, String pathMd) {
		this.path = path;
		this.pathSm = pathSm;
		this.pathMd = pathMd;
	}
}
