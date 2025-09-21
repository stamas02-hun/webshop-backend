package org.backend.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.backend.service.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
	@Value("${webshop.app.jwtSecret}")
	private String jwtSecret;

	@Value("${webshop.app.jwtExpMs}")
	private int jwtExpInMs;

	@Value("${webshop.app.jwtRefreshExpMs}")
	private int jwtRefreshExpInMs;

	public String generateToken(UserDetailsImpl userDetails) {
		return Jwts.builder()
				.setSubject(userDetails.getUsername())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpInMs))
				.signWith(key(), SignatureAlgorithm.HS256)
				.compact();
	}

	public String generateRefreshToken(UserDetailsImpl userDetails) {
		return Jwts.builder()
				.setSubject(userDetails.getUsername())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + jwtRefreshExpInMs))
				.signWith(key(), SignatureAlgorithm.HS256)
				.compact();
	}

	private Key key() {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
	}

	public String getUsernameFromToken(String token) {
		return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody().getSubject();
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(key()).build().parse(token);
			return true;
		} catch (MalformedJwtException e) {
			//log.error("Invalid JWT token: {}", e.getMessage());
		} catch (ExpiredJwtException e) {
			//log.error("Expired JWT token: {}", e.getMessage());
		} catch (UnsupportedJwtException e) {
			//log.error("Unsupported JWT token: {}", e.getMessage());
		} catch (IllegalArgumentException e) {
			//log.error("JWT claims string is empty: {}", e.getMessage());
		}
		return false;
	}
}
