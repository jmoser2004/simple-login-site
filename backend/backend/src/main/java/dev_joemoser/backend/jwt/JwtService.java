package dev_joemoser.backend.jwt;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev_joemoser.backend.config.EnvironmentService;
import dev_joemoser.backend.user.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService
{
    @Autowired
    private EnvironmentService environmentService;

    private final SecretKey key;
    private final Long timeToLive;

    @Autowired
    public JwtService(EnvironmentService environmentService)
    {
        this.environmentService = environmentService;
        this.key = Keys.hmacShaKeyFor(environmentService.getVariable("jwt.secret").getBytes());
        this.timeToLive = (long) environmentService.getIntegerVariable("jwt.ttl");
    }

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
