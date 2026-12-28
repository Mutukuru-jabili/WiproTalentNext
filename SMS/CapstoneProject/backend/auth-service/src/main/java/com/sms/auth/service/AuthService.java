package com.sms.auth.service;
import com.sms.auth.entity.User;
import com.sms.auth.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AuthService implements CommandLineRunner {
    private final UserRepository r;
    private final BCryptPasswordEncoder b;
    private final String k, s;
    public AuthService(UserRepository r, BCryptPasswordEncoder b, @Value("${jwt.secret}") String k, @Value("${internal.secret}") String s) {
        this.r = r;
        this.b = b;
        this.k = k;
        this.s = s;
    }
    public void run(String... a) {
        if (r.findByEmail("admin@sms.com").isEmpty()) r.save(new User("Admin", "admin@sms.com", b.encode("Admin@123"), "ADMIN"));
    }
    public Map<String, Object> register(String n, String e, String p) {
        if (r.findByEmail(e).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        var u = r.save(new User(n, e, b.encode(p), "STUDENT"));
        try {
            RestClient.create().post().uri("http://localhost:8082/api/students").header("X-Internal-Secret", s)
                .body(Map.of("userId", u.id, "name", n, "email", e)).retrieve().toBodilessEntity();
        } catch (RestClientException x) {
            r.delete(u);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Student service unavailable");
        }
        return view(u);
    }
    public Map<String, Object> faculty(Map<String, Object> d) {
        var e = (String) d.get("email");
        if (r.findByEmail(e).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        var u = r.save(new User((String) d.get("name"), e, b.encode((String) d.get("password")), "FACULTY"));
        var m = new HashMap<>(d);
        m.remove("password");
        m.put("userId", u.id);
        try {
            RestClient.create().post().uri("http://localhost:8083/api/faculty").header("X-Internal-Secret", s).body(m).retrieve().toBodilessEntity();
        } catch (RestClientException x) {
            r.delete(u);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Faculty service unavailable");
        }
        return view(u);
    }
    public Map<String, Object> login(String e, String p) {
        var u = r.findByEmail(e).filter(x -> b.matches(p, x.password))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        var m = view(u);
        m.put("token", Jwts.builder().subject(u.id.toString()).claim("role", u.role)
            .expiration(new Date(System.currentTimeMillis() + 3600000)).signWith(Keys.hmacShaKeyFor(k.getBytes())).compact());
        return m;
    }
    public Map<String, Object> me(Long id) {
        return view(r.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    }
    private Map<String, Object> view(User u) {
        return new HashMap<>(Map.of("id", u.id, "name", u.name, "email", u.email, "role", u.role));
    }
}
