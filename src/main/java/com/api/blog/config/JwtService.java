package com.api.blog.config;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.api.blog.model.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    @Value("${spring.security.secret-key}")
    private String SECRET_KEY;

    @Value("${spring.security.expiration-time}")
    private long EXPIRATION_TIME;

    public String generateToken(UserDetails userDetails) {
        User user = (User) userDetails;

        return Jwts.builder()
            .setSubject(String.valueOf(user.getId()))
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + this.EXPIRATION_TIME))
            .signWith(this.getSignInKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public String extractUserId(String token) {
        return this.extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String userId = this.extractUserId(token);
        User user = (User) userDetails;
        return (userId.equals(String.valueOf(user.getId())) && !this.isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return this.extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return this.extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = this.extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(this.getSignInKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(this.SECRET_KEY.getBytes());
    }
}
