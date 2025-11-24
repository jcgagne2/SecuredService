package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expirationMillis;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiration-seconds}") long expirationSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMillis = expirationSeconds * 1000L;
    }

    public String generateToken(String userId, Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                   .subject(userId)
                   .claims(claims)
                   .issuedAt(new Date(now))
                   .expiration(new Date(now + expirationMillis))
                   .signWith(key)
                   .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parser()
                   .verifyWith(key)
                   .build().parseSignedClaims(token);
    }
}
