package com.gateway.utils;

import java.security.Key;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

	public static final String SECRET = "JYny0aDpb7EvQ/GLVzDdhC2uPsPpk6Ify8Uny96xmLo=";

	public Long extractUserId(String token) {
		final Claims claims = extractAllClaims(token);
		return claims.get("userId", Long.class);
	}

	public String extractRolesFromToken(final String token) {
		final Claims claims = extractAllClaims(token);
		String authorities = (String) claims.get("roles"); // Assuming roles are stored as a List<String> in "roles"
															// claim

		// Convert authorities to roles in the format "ROLE_ADMIN" or "ROLE_USER"

		return authorities;
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();

	}

	private Key getSignKey() {
		byte[] keyBytes = Decoders.BASE64.decode(SECRET);
		return Keys.hmacShaKeyFor(keyBytes);
	}

}
