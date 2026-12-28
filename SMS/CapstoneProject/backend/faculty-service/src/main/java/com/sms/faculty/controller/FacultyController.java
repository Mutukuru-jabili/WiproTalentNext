package com.sms.faculty.controller;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sms.faculty.entity.Faculty;
import com.sms.faculty.repository.FacultyRepository;
import org.springframework.beans.factory.annotation.Value;
@RestController
@RequestMapping("/api/faculty")
public class FacultyController {
    private final FacultyRepository r;
    private final String s;
    public FacultyController(FacultyRepository r, @Value("${internal.secret}") String s) { this.r = r; this.s = s; }
    @PostMapping
    public Faculty add(@RequestHeader("X-Internal-Secret") String k, @RequestBody Faculty x) {
        if (!s.equals(k)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        x.id = null;
        return r.save(x);
    }
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Faculty> all() { return r.findAll(); }
    @GetMapping("/user/{u}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #u.toString()")
    public Faculty get(@PathVariable Long u) { return r.findByUserId(u).orElseThrow(); }
}
