package com.myecommerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String generateToken(String username, Long userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims;
        try {
            // Use parserBuilder when available
            claims = ((JwtParserBuilder) Jwts.builder())
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (NoSuchMethodError | NoClassDefFoundError ex) {
            // Fallback for older jjwt versions: use parser()
            claims = ((JwtParser) Jwts.parser()
                    .setSigningKey(getSigningKey().getEncoded()))
                    .parseClaimsJws(token)
                    .getBody();
        }
        return claims.getSubject();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims;
        try {
            claims = ((JwtParserBuilder) Jwts.builder())
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (NoSuchMethodError | NoClassDefFoundError ex) {
            claims = ((JwtParser) Jwts.parser()
                    .setSigningKey(getSigningKey().getEncoded()))
                    .parseClaimsJws(token)
                    .getBody();
        }
        Object userIdObj = claims.get("userId");
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        }
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        return null;
    }

    public boolean validateToken(String token) {
        try {
            try {
                ((JwtParserBuilder) Jwts.builder())
                        .setSigningKey(getSigningKey())
                        .build()
                        .parseClaimsJws(token);
            } catch (NoSuchMethodError | NoClassDefFoundError ex) {
                ((JwtParser) Jwts.parser()
                        .setSigningKey(getSigningKey().getEncoded()))
                        .parseClaimsJws(token);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
