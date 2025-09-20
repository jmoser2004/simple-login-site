package dev_joemoser.backend.user.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import dev_joemoser.backend.config.EnvironmentService;
import dev_joemoser.backend.jwt.JwtService;
import dev_joemoser.backend.user.dto.LoginRequest;
import dev_joemoser.backend.user.dto.RegisterRequest;
import dev_joemoser.backend.user.model.Role;
import dev_joemoser.backend.user.model.User;
import dev_joemoser.backend.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class UserService
{
    private EnvironmentService environmentService;
    private UserRepository userRepository;
    private JwtService jwtService;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(EnvironmentService environmentService, UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder)
    {
        this.environmentService = environmentService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(RegisterRequest request)
    {
        List<String> adminUsernames = environmentService.getVariableList("user.admin_names");
        if(adminUsernames == null) adminUsernames = Collections.singletonList("admin");

        if(userRepository.existsByUsername(request.username)) return false;

        User user = User.builder()
                        .username(request.username)
                        .email(request.email)
                        .password(passwordEncoder.encode(request.password))
                        .role(adminUsernames.contains(request.username) ? Role.ADMIN : Role.USER)
                        .build();

        userRepository.save(user);
        return true;
    }

    public String login(LoginRequest request)
    {
        Optional<User> optUser = userRepository.findByUsername(request.username);
        if(optUser.isEmpty()) return "err_username_not_found";
        User user = optUser.get();

        if(!passwordEncoder.matches(request.password, user.getPassword())) return "err_bad_password";

        String jwt = jwtService.generateToken(user);

        //getting and validating cookie attributes
        //secure
        Boolean secure = environmentService.getBooleanVariable("cookie.secure");
        if(secure == null) secure = false;
        //same site
        String sameSite = environmentService.getVariable("cookie.same_site");
        if(sameSite == null) sameSite = "None";
        //max age (in seconds)
        Integer maxAge = environmentService.getIntegerVariable("cookie.max_age");
        if(maxAge == null) maxAge = 3600;

        ResponseCookie cookie = ResponseCookie.from("jwt", jwt)
                                                .httpOnly(true)
                                                .secure(secure)
                                                .path("/")
                                                .maxAge(maxAge)
                                                .sameSite(sameSite)
                                                .build();
        return cookie.toString();
    }

    public String logout()
    {
        //getting and validating cookie attributes
        //secure
        Boolean secure = environmentService.getBooleanVariable("cookie.secure");
        if(secure == null) secure = false;
        //same site
        String sameSite = environmentService.getVariable("cookie.same_site");
        if(sameSite == null) sameSite = "None";
        //max age (in seconds)
        Integer maxAge = environmentService.getIntegerVariable("cookie.max_age");
        if(maxAge == null) maxAge = 3600;

        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                                                .httpOnly(true)
                                                .secure(secure)
                                                .path("/")
                                                .maxAge(maxAge)
                                                .sameSite(sameSite)
                                                .build();
        return cookie.toString();
    }

    public Map<String, String> me(HttpServletRequest request)
    {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        String role = auth.getAuthorities().stream()
                                            .findFirst()
                                            .map(GrantedAuthority::getAuthority)
                                            .orElse("NONE");

        HashMap<String, String> results = new HashMap<>();
        results.put("username", username);
        results.put("role", role);

        return results;
    }
}
