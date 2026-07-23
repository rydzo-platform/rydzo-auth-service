package com.rydzo.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtTokenProvider {
	
	@Value("${app.jwt.secret:mySecretKeyForJwtTokenGenerationAndValidationPurposeOnly}")
	private String jwtSecret;
	
	@Value("${app.jwt.expiration:86400000}") // 24 hours in milliseconds
	private long jwtExpirationMs;
	
	@Value("${app.jwt.refresh.expiration:604800000}") // 7 days in milliseconds
	private long refreshTokenExpirationMs;
	
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes());
	}
	
	public String generateToken(String email, String role) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		return createToken(claims, email, jwtExpirationMs);
	}
	
	public String generateRefreshToken(String email) {
		return createToken(new HashMap<>(), email, refreshTokenExpirationMs);
	}
	
	private String createToken(Map<String, Object> claims, String subject, long expirationTime) {
		return Jwts.builder()
			.claims(claims)
			.subject(subject)
			.issuedAt(new Date())
			.expiration(new Date(System.currentTimeMillis() + expirationTime))
			.signWith(getSigningKey(), SignatureAlgorithm.HS512)
			.compact();
	}
	
	public String extractEmail(String token) {
		return extractClaims(token).getSubject();
	}
	
	public String extractRole(String token) {
		return extractClaims(token).get("role", String.class);
	}
	
	public boolean validateToken(String token) {
		try {
			Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
	
	private Claims extractClaims(String token) {
		return Jwts.parser()
			.verifyWith(getSigningKey())
			.build()
			.parseSignedClaims(token)
			.getPayload();
	}
	
	public long getJwtExpirationMs() {
		return jwtExpirationMs;
	}
}
