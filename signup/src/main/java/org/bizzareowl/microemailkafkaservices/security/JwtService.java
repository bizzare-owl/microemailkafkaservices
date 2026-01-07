package org.bizzareowl.microemailkafkaservices.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@RequiredArgsConstructor
public class JwtService {

    private final SecretKeyUnsafeVault secretKeyUnsafeVault;

    public Jwt generateToken(String email) {
        return new Jwt(Jwts.builder()
                .claim("email", email)
                .signWith(secretKeyUnsafeVault.secretKey())
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .compact());
    }

    public Jws<Claims> readToken(Jwt jwt) {
        return readToken(jwt.token());
    }

    public Jws<Claims> readToken(String token) {
        try {
            return Jwts.parser().verifyWith(secretKeyUnsafeVault.secretKey()).build().parseSignedClaims(token);
        } catch (Exception e) {
            return null;
        }
    }

}
