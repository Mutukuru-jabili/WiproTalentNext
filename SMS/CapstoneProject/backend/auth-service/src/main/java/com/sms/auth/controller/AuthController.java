package com.sms.auth.controller;
import com.sms.auth.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Reg(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 8) String password) {}
    record Login(@NotBlank String email, @NotBlank String password) {}
    private final AuthService s;
    public AuthController(AuthService s) {
        this.s = s;
    }
    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody Reg d) {
        return s.register(d.name(), d.email(), d.password());
    }
    @PostMapping("/faculty")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> faculty(@RequestBody Map<String, Object> d) {
        return s.faculty(d);
    }
    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody Login d) {
        return s.login(d.email(), d.password());
    }
    @GetMapping("/me")
    public Map<String, Object> me(Principal p) {
        return s.me(Long.valueOf(p.getName()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> fail(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
    }
}
