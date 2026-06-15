package com.orion.application.utility;


import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;

@Component
public class JWTUtil {

    private static final String SECRET_KEY =
            "your-secure-secret-key-minimum-32-bytes-long";

    private static final Key KEY =
            Keys.hmacShaKeyFor(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public String generateToken(String username, long expiryMinutes) {

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis()
                                + expiryMinutes * 60 * 1000))
                .signWith(KEY)
                .compact();
    }

    public String validateAndExtractUsername(String token) {

        try {

            Claims claims = Jwts.parser()
                    .verifyWith((javax.crypto.SecretKey) KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.getSubject();

        } catch (JwtException e) {
            return null;
        }
    }
}