package com.example.costmgmt.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final JwtProperties properties;

  public JwtService(JwtProperties properties) {
    this.properties = properties;
  }

  public String issueToken(SecurityUser user) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(properties.getExpireSeconds());
    return Jwts.builder()
        .setSubject(user.getUserId().toString())
        .claim("orgId", user.getOrgId().toString())
        .claim("username", user.getUsername())
        .claim("displayName", user.getDisplayName())
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(exp))
        .signWith(getKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  public SecurityUser parseToken(String token) {
    Claims claims = Jwts.parserBuilder()
        .setSigningKey(getKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
    UUID userId = UUID.fromString(claims.getSubject());
    UUID orgId = UUID.fromString(claims.get("orgId", String.class));
    String username = claims.get("username", String.class);
    String displayName = claims.get("displayName", String.class);
    return new SecurityUser(userId, orgId, username, displayName);
  }

  public long getExpireSeconds() {
    return properties.getExpireSeconds();
  }

  private SecretKey getKey() {
    byte[] bytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
    return Keys.hmacShaKeyFor(bytes);
  }
}
