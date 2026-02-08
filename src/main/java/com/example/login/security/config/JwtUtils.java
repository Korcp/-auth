package com.example.login.security.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpirationMs;


    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        return Jwts.builder()
                .subject(userPrincipal.getUsername())  // JWT의 subject에 username 저장
                .issuedAt(new Date())                  // 발행 시간
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))  // 만료 시간
                .signWith(getSigningKey())             // Secret Key로 서명
                .compact();
    }


    public String getUserNameFromJwtToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())          // Secret Key로 검증
                .build()
                .parseSignedClaims(token)             // 토큰 파싱
                .getPayload()
                .getSubject();                        // subject (username) 반환
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);
            return true;

        } catch (SecurityException e) {
            log.error("JWT 서명이 유효하지않음: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("JWT 토큰이 유효하지않음: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT 토큰이 만료되었습니다 : {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT 토큰이 지원되지 않습니다 : {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims 비어 있습니다: {}", e.getMessage());
        }

        return false;
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
