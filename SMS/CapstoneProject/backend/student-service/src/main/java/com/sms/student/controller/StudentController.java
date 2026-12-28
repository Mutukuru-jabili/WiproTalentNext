package com.sms.student.controller;
import com.sms.student.entity.Student;
import com.sms.student.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository r;
    private final String s;
    public StudentController(StudentRepository r, @Value("${internal.secret}") String s) {
        this.r = r;
        this.s = s;
    }
    @PostMapping
    public Student add(@RequestHeader("X-Internal-Secret") String k, @RequestBody Student x) {
        if (!s.equals(k)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        x.id = null;
        return r.save(x);
    }
    @GetMapping("/user/{u}")
    public Student get(@PathVariable Long u, Authentication a) {
        boolean admin = a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !a.getName().equals(u.toString())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return r.findByUserId(u).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public java.util.List<Student> all() { return r.findAll(); }
    @PutMapping("/me")
    public Student me(@RequestBody Student x, Authentication a) {
        var o = r.findByUserId(Long.valueOf(a.getName())).orElseThrow();
        o.phone = x.phone;
        o.gender = x.gender;
        o.address = x.address;
        return r.save(o);
    }
    @PutMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public Student edit(@PathVariable Long id, @RequestBody Student x) {
        var o = r.findById(id).orElseThrow();
        o.rollNumber = x.rollNumber;
        o.departmentId = x.departmentId;
        o.semester = x.semester;
        return r.save(o);
    }
}
