package com.todo_list.todo_list.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final com.todo_list.todo_list.security.JwtProperties jwtProperties;

    // تخزين الخوارزمية كمتحف ثابت لتجنب إعادة الإنشاء
    private Algorithm getAlgorithm() {
        return Algorithm.HMAC256(jwtProperties.getSecret());
    }

    public String generateToken(UserDetails userDetails) {
        try {
            log.info("🔑 Generating JWT token for user: {}", userDetails.getUsername());
            log.info("🔑 Using secret length: {}", jwtProperties.getSecret().length());

            return JWT.create()
                    .withSubject(userDetails.getUsername())
                    .withIssuedAt(new Date())
                    .withExpiresAt(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                    .sign(getAlgorithm());

        } catch (Exception e) {
            log.error("❌ Error generating token: {}", e.getMessage());
            throw new RuntimeException("Failed to generate token: " + e.getMessage());
        }
    }

    public String extractUsername(String token) {
        try {
            DecodedJWT decodedJWT = decodeToken(token);
            String username = decodedJWT.getSubject();
            log.debug("✅ Extracted username from token: {}", username);
            return username;
        } catch (Exception e) {
            log.debug("❌ Error extracting username from token: {}", e.getMessage());
            return null;
        }
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            boolean isValid = username != null &&
                    username.equals(userDetails.getUsername()) &&
                    !isTokenExpired(token);

            log.debug("🔍 Token validation result for {}: {}", username, isValid);
            return isValid;

        } catch (Exception e) {
            log.debug("❌ Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        try {
            DecodedJWT decodedJWT = decodeToken(token);
            boolean expired = decodedJWT.getExpiresAt().before(new Date());
            log.debug("⏰ Token expiration check: {}", expired);
            return expired;
        } catch (Exception e) {
            log.debug("❌ Token expiration check failed: {}", e.getMessage());
            return true;
        }
    }

    private DecodedJWT decodeToken(String token) throws JWTVerificationException {
        try {
            JWTVerifier verifier = JWT.require(getAlgorithm()).build();
            return verifier.verify(token);
        } catch (JWTVerificationException e) {
            log.error("❌ JWT verification failed: {}", e.getMessage());
            throw e;
        }
    }
}