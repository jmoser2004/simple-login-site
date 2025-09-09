package dev_joemoser.backend.user.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
    private final String ADMIN_NAME = "joe";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean register(RegisterRequest request)
    {
        if(userRepository.findByUsername(request.username).isPresent()) return false;

        User user = User.builder()
                        .username(request.username)
                        .email(request.email)
                        .password(passwordEncoder.encode(request.password))
                        .role(request.username.equals(ADMIN_NAME) ? Role.ADMIN : Role.USER)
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

        ResponseCookie cookie = ResponseCookie.from("jwt", jwt)
                                                .httpOnly(true)
                                                .secure(false) //change me!
                                                .path("/")
                                                .maxAge(60 * 60)
                                                .sameSite("None") //change me!
                                                .build();
        return cookie.toString();
    }

    public String logout()
    {
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                                                .httpOnly(true)
                                                .secure(false) //change me!
                                                .path("/")
                                                .maxAge(60 * 60)
                                                .sameSite("None") //change me!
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
