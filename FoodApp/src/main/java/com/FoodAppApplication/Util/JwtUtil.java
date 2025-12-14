package com.FoodAppApplication.Util;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	@Value("${app.jwt.expiration}")
	private long jwtExpirationMs;

    // ------------------- Generate JWT Token -------------------
    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);

        // Unique session id for single-session logic
        String jti = UUID.randomUUID().toString();

        return Jwts.builder()
                .setSubject(String.valueOf(userId))          // userId as subject
                .claim("username", username)                 // extra info
                .claim("role", role)
                .setId(jti)                                  // JTI
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(SignatureAlgorithm.HS256, jwtSecret)
                .compact();
    }

    // ------------------- Internal: parse claims -------------------
    private Claims parseClaims(String token) {
        return Jwts.parser()
                   .setSigningKey(jwtSecret)
                   .parseClaimsJws(token)
                   .getBody();
    }

    // ------------------- Extract Values From Token -------------------
    // 🔴 IMPORTANT: wrapper type Long, not primitive long
    public Long getUserId(String token) {
        try {
            String sub = parseClaims(token).getSubject();
            return Long.parseLong(sub);
        } catch (Exception e) {
            return null;   // invalid token
        }
    }

    public String getJti(String token) {
        try {
            return parseClaims(token).getId();
        } catch (Exception e) {
            return null;
        }
    }

    public String getRole(String token) {
        try {
            return (String) parseClaims(token).get("role");
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isExpired(String token) {
        try {
            return parseClaims(token).getExpiration().before(new Date());
        } catch (Exception e) {
            // treat invalid/parse error as expired = not usable
            return true;
        }
    }
}
