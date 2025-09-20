package dev_joemoser.backend.jwt;

import java.io.IOException;
import java.util.Collections;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import dev_joemoser.backend.config.EnvironmentService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter
{
    private EnvironmentService environmentService;
    private final SecretKey key;

    @Autowired
    public JwtAuthFilter(EnvironmentService environmentService)
    {
        this.environmentService = environmentService;
        this.key = Keys.hmacShaKeyFor(environmentService.getVariable("jwt.secret").getBytes());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws IOException, ServletException
    {
        String jwt = null;

        if(request.getCookies() != null)
        {
            for(Cookie cookie : request.getCookies())
            {
                if(cookie.getName().equals("jwt"))
                {
                    jwt = cookie.getValue();
                    break;
                }
            }
        }

        if(jwt == null)
        {
            String authHeader = request.getHeader("Authorization");
            if(authHeader != null && authHeader.startsWith("Bearer ")) jwt = authHeader.substring(7);
        }

        if(jwt != null && SecurityContextHolder.getContext().getAuthentication() == null)
        {
            try
            {
                Claims claims = Jwts.parser()
                                    .verifyWith(key)
                                    .build()
                                    .parseSignedClaims(jwt)
                                    .getPayload();
                String username = claims.getSubject();
                String role = (String) claims.get("role");

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null, Collections.singleton(new SimpleGrantedAuthority("ROLE_" + role)));
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
            catch(Exception e)
            {
                e.printStackTrace();
            }
        }

        filterChain.doFilter(request, response);
    }
}
