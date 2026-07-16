package com.linxian.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具。载荷含 uid（用户/管理员 id）与角色（C/B）。
 * C 端过期 7 天，B 端 2 小时（技术方案 §4.1-3）。
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    /** C 端过期秒数，默认 7 天 */
    @Value("${jwt.expiration-c:604800}")
    private long expirationC;

    /** B 端过期秒数，默认 2 小时 */
    @Value("${jwt.expiration-b:7200}")
    private long expirationB;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(Long userId, String role) {
        long exp = "B".equals(role) ? expirationB : expirationC;
        Date now = new Date();
        return Jwts.builder()
                .setSubject(role)
                .claim("uid", userId)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + exp * 1000))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserId(String token) {
        return parse(token).get("uid", Long.class);
    }

    public String getRole(String token) {
        return parse(token).getSubject();
    }
}
