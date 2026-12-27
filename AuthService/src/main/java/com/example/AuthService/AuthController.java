package com.example.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AccountRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(AccountRepository repo) {
        this.repo = repo;
    }

    public record Request(String username, String password, String role) {}

    @PostMapping("/register")
    public String register(@RequestBody Request r) {
        if (repo.findByUsername(r.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        }
        repo.save(new Account(r.username(), encoder.encode(r.password()), r.role()));
        return "Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody Request r) {
        Account a = repo.findByUsername(r.username())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid login"));
        return "Login successful. Role: " + a.getRole();
    }
}