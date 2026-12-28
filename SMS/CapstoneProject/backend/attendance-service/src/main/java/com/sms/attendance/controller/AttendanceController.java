package com.sms.attendance.controller;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sms.attendance.entity.Attendance;
import com.sms.attendance.repository.AttendanceRepository;
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceRepository r;
    public AttendanceController(AttendanceRepository r) { this.r = r; }
    void check(Long c, Long s, String t) {
        List<Map<String, Object>> l = RestClient.create().get().uri("http://localhost:8084/api/courses/" + c + "/students").header("Authorization", t).retrieve().body(new org.springframework.core.ParameterizedTypeReference<>() {});
        if (l.stream().noneMatch(m -> ((Number) m.get("studentId")).longValue() == s)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student not enrolled");
    }
    Long sid(java.security.Principal a, String t) {
        return ((Number) RestClient.create().get().uri("http://localhost:8082/api/students/user/" + a.getName()).header("Authorization", t).retrieve().body(Map.class).get("id")).longValue();
    }
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Attendance> all() { return r.findAll(); }
    @PostMapping
    @PreAuthorize("hasRole('FACULTY')")
    public Attendance save(@RequestBody Attendance x, @RequestHeader("Authorization") String t) {
        check(x.courseId, x.studentId, t);
        if (x.attendanceDate == null || !("PRESENT".equals(x.status) || "ABSENT".equals(x.status))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date or status");
        x.id = r.findByStudentIdAndCourseIdAndAttendanceDate(x.studentId, x.courseId, x.attendanceDate).map(o -> o.id).orElse(null);
        return r.save(x);
    }
    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Map<String, Object>> mine(java.security.Principal a, @RequestHeader("Authorization") String t) {
        return r.findByStudentId(sid(a, t)).stream().collect(java.util.stream.Collectors.groupingBy(x -> x.courseId)).entrySet().stream().map(g -> {
            long n = g.getValue().stream().filter(x -> x.status.equals("PRESENT")).count();
            return Map.<String, Object>of("courseId", g.getKey(), "present", n, "total", g.getValue().size(), "percentage", String.format("%.2f", n * 100.0 / g.getValue().size()));
        }).toList();
    }
}
