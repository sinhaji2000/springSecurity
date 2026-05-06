package com.example.security.config;


import io.jsonwebtoken.MalformedJwtException;
import java.nio.charset.StandardCharsets;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;
import com.example.security.entities.Role;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret ;

    @Value("${jwt.expiration}")
    private Long jwtExpirationMs ;

    private SecretKey gSecretKey(){

        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes) ;
    }

    public String extractEmail(String token){
        
        return extractClaims(token).get("email").toString() ;   

    }

    public Date extractExpiration(String token){
        return extractClaims(token).getExpiration() ;
    }

    public Boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date()) ;
    }

    public Boolean validateToken(String token , UserDetails userDetails){
        
        try {
            final String email = extractEmail(token);
            boolean isExpired = isTokenExpired(token) ;
            boolean usernameMatch = email.equals(userDetails.getUsername()) ;
            return usernameMatch && !isExpired ;
        } catch (Exception e) {
            // TODO: handle exception
            return false ;
        }
    }

    public Claims extractClaims(String token) throws JwtException{
        
        try {
            return Jwts.parser()
            .verifyWith(gSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload() ;
        } catch (SignatureException e) {
            // TODO: handle exception
            throw new JwtException("Invalid JWT signature");
        }
        catch(MalformedJwtException e){
            throw new JwtException("Invalid JWT token");
        }
        catch(ExpiredJwtException e){
            throw new JwtException("JWT token is expired");
        }
        catch(UnsupportedJwtException e){
            throw new JwtException("JWT token is unsupported");
        }
        
    }

    public String generateToken(String email , Set<Role> roles){
        Map<String , Object>claims = new HashMap<>() ;
        claims.put("email", email) ;
        claims.put("role", roles.stream().map(Role :: name).collect(Collectors.toList())) ;
        return createToken(claims) ;
    }

    private String createToken(Map<String , Object>claims ){
        return Jwts.builder()
        .claims(claims)
        .subject(claims.get("email").toString())
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis()+jwtExpirationMs)) 
        .signWith(gSecretKey())
        .compact() ;
    }
}
