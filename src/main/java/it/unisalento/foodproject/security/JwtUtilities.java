package it.unisalento.foodproject.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static it.unisalento.foodproject.security.SecurityConstans.JWT_SECRET;
import it.unisalento.foodproject.service.CustomUserDetailsService;
import it.unisalento.foodproject.domain.User;
import it.unisalento.foodproject.repositories.UserRepository;

@Service
public class JwtUtilities {

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    private Claims extractAllClaims(String token) {
        return Jwts.parser().setSigningKey(JWT_SECRET).parseClaimsJws(token).getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

//    public String generateToken(String username) {
//        Map<String, Object> claims = new HashMap<>();
//        return createToken(claims, username);
//    }
    @Autowired
    private UserRepository userRepository;

    public String generateToken(String email) {
        User userDetails = userRepository.findByEmail(email);
        if (userDetails == null) {
            throw new IllegalArgumentException("Utente non trovato: " + email);
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userDetails.getId()); 
        //System.out.println("Generating token for user: " + email + " with ID: " + userDetails.getId());
        return createToken(claims, email);
    }
    

    private String createToken(Map<String, Object> claims, String subject) {

        return Jwts.builder().setClaims(claims).setSubject(subject).setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) //L'expiration definisce il tempo di scadenza del token.
                .signWith(SignatureAlgorithm.HS256, JWT_SECRET).compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}