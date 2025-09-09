package dev_joemoser.backend.jwt;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import dev_joemoser.backend.user.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService
{
    private final SecretKey key = Keys.hmacShaKeyFor("this is a temporary key to be replaced by env variables".getBytes());
    private final Long timeToLive = (long) (60 * 60 * 1000);

    public String generateToken(User user)
    {
        return Jwts.builder()
                    .subject(user.getUsername())
                    .claim("role", user.getRole().name())
                    .issuedAt(new Date())
                    .expiration(new Date(new Date().getTime() + timeToLive))
                    .signWith(key)
                    .compact();
    }
}
