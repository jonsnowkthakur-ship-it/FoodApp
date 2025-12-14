package Utill;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtill {
	
	@Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private long jwtExpirationMs;

    public String generateToken(Long userId, String username, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + jwtExpirationMs);
        String jti = UUID.randomUUID().toString();

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(exp)
                .setId(jti) // jti claim
                .signWith(SignatureAlgorithm.HS256, jwtSecret)
                .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token);
    }

    public String getJti(String token) {
        try {
            return parseToken(token).getBody().getId();
        } catch (Exception e) {
            return null;
        }
    }

    public Long getUserId(String token) {
        try {
            String sub = parseToken(token).getBody().getSubject();
            return sub == null ? null : Long.parseLong(sub);
        } catch (Exception e) {
            return null;
        }
    }

}
