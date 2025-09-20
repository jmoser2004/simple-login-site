package dev_joemoser.backend.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev_joemoser.backend.user.dto.LoginRequest;
import dev_joemoser.backend.user.dto.RegisterRequest;
import dev_joemoser.backend.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api")
public class UserController
{
    private UserService userService;

    @Autowired
    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request)
    {
        if(userService.register(request)) return ResponseEntity.ok("Successful Registration!");

        return ResponseEntity.status(401).body("Username already in service!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request)
    {
        String result = userService.login(request);

        if(result.equals("err_username_not_found") || result.equals("err_bad_password"))
        {
            System.out.println(result);
            return ResponseEntity.status(401).body("Incorrect username or password.");
        }

        return ResponseEntity.ok().header("Set-Cookie", result).body("Successful login!");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout()
    {
        String result = userService.logout();

        return ResponseEntity.ok().header("Set-Cookie", result).body("Successful logout!");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request)
    {
        return ResponseEntity.ok().body(userService.me(request));
    }

    @GetMapping("/admin/test")
    public ResponseEntity<?> test()
    {
        return ResponseEntity.ok("You have admin rights!");
    }
}
