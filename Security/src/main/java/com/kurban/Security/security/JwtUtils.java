package com.kurban.Security.security;

import java.security.Key;
import java.util.*;

import com.kurban.Security.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {
    private final Key secretkey;
    private final Long expirationMS;

    public JwtUtils(){
        this.secretkey = Keys.hmacShaKeyFor("mysupersecurejwtsecretkeywithatleast32bytes".getBytes());
        this.expirationMS = 900000L;
    }

    public String generateToken(String username, Set<Role> roles){
        HashMap<String,Object> claims = new HashMap<>();
        claims.put("roles",new ArrayList<>(roles));

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime()+this.expirationMS))
                .signWith(this.secretkey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token){
        return extractClaims(token).getSubject();
    }

    public boolean isValidToken(String token){
        Claims claims = extractClaims(token);
        try{
            return claims.getExpiration().after(new Date());
        }catch (Exception e){
            return false;
        }
    }

    public List<String> extractRoles(String token) {
        Claims claims = extractClaims(token);
        Object rolesObj = claims.get("roles");

        if (!(rolesObj instanceof List<?> rolesList)) {
            return List.of();
        }

        return rolesList.stream()
                .filter(role -> role instanceof Map<?, ?>)
                .map(role -> (Map<?, ?>) role)
                .map(roleMap -> String.valueOf(roleMap.get("name")))
                .toList();
    }

    private Claims extractClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(this.secretkey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
