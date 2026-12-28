package com.sms.result.controller;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sms.result.entity.Result;
import com.sms.result.repository.ResultRepository;
@RestController
@RequestMapping("/api/results")
public class ResultController {
    private final ResultRepository r;
    public ResultController(ResultRepository r) { this.r = r; }
    void check(Long c, Long s, String t) {
        List<Map<String, Object>> l = RestClient.create().get().uri("http://localhost:8084/api/courses/" + c + "/students").header("Authorization", t).retrieve().body(new org.springframework.core.ParameterizedTypeReference<>() {});
        if (l.stream().noneMatch(m -> ((Number) m.get("studentId")).longValue() == s)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student not enrolled");
    }
    Long sid(java.security.Principal a, String t) {
        return ((Number) RestClient.create().get().uri("http://localhost:8082/api/students/user/" + a.getName()).header("Authorization", t).retrieve().body(Map.class).get("id")).longValue();
    }
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Result> all() { return r.findAll(); }
    @PostMapping
    @PreAuthorize("hasRole('FACULTY')")
    public Result save(@RequestBody Result x, @RequestHeader("Authorization") String t) {
        check(x.courseId, x.studentId, t);
        var o = r.findByStudentIdAndCourseId(x.studentId, x.courseId).orElse(x);
        if (o != x) {
            if (x.internalMarks != null) o.internalMarks = x.internalMarks;
            if (x.externalMarks != null) o.externalMarks = x.externalMarks;
        } else o.id = null;
        Integer i = o.internalMarks, e = o.externalMarks;
        if (i != null && (i < 0 || i > 40) || e != null && (e < 0 || e > 60)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Marks out of range");
        if (i != null && e != null) {
            int m = i + e;
            o.totalMarks = m;
            o.grade = m >= 90 ? "O" : m >= 80 ? "A+" : m >= 70 ? "A" : m >= 60 ? "B+" : m >= 50 ? "B" : m >= 40 ? "C" : "F";
            o.resultStatus = m >= 40 ? "PASS" : "FAIL";
        }
        return r.save(o);
    }
    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Result> mine(java.security.Principal a, @RequestHeader("Authorization") String t) { return r.findByStudentId(sid(a, t)); }
}
