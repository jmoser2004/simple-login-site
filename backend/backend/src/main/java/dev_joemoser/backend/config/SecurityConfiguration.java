package dev_joemoser.backend.config;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import dev_joemoser.backend.jwt.JwtAuthFilter;

@Configuration
public class SecurityConfiguration
{
    private EnvironmentService environmentService;

    @Autowired
    public SecurityConfiguration(EnvironmentService environmentService)
    {
        this.environmentService = environmentService;
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtFilter)
        throws Exception
    {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(configurationSource()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/register", "/api/login", "/api/blog/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();  
    }

    @Bean
    public CorsConfigurationSource configurationSource()
    {
        //getting and validating headers
        //allowed origins
        List<String> allowedOrigins = environmentService.getVariableList("cors.allowed_origins");
        if(allowedOrigins == null) allowedOrigins = Collections.singletonList("*");
        //allowed headers
        List<String> allowedHeaders = environmentService.getVariableList("cors.allowed_headers");
        if(allowedHeaders == null) allowedHeaders = Collections.singletonList("*");
        //allowed methods
        List<String> allowedMethods = environmentService.getVariableList("cors.allowed_methods");
        if(allowedMethods == null) allowedMethods = Collections.singletonList("*");

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedHeaders(allowedHeaders);
        config.setAllowedMethods(allowedMethods);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
