package com.sms.course.controller;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.sms.course.entity.*;
import com.sms.course.repository.*;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api")
public class CourseController {
    private final DepartmentRepository d;
    private final CourseRepository c;
    private final EnrollmentRepository e;
    public CourseController(DepartmentRepository d, CourseRepository c, EnrollmentRepository e) { this.d = d; this.c = c; this.e = e; }
    Map<?, ?> get(String u, String t) { return RestClient.create().get().uri(u).header("Authorization", t).retrieve().body(Map.class); }
    @GetMapping("/departments")
    public List<Department> deps() { return d.findAll(); }
    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public Department dep(@RequestBody Department x) { x.id = null; return d.save(x); }
    @GetMapping("/courses")
    public List<Course> courses() { return c.findAll(); }
    @PostMapping("/courses")
    @PreAuthorize("hasRole('ADMIN')")
    public Course course(@RequestBody Course x) {
        if (!d.existsById(x.departmentId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid department");
        x.id = null;
        return c.save(x);
    }
    @PostMapping("/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    public Enrollment enroll(@RequestBody Enrollment x, Authentication a, @RequestHeader("Authorization") String t) {
        var p = get("http://localhost:8082/api/students/user/" + a.getName(), t);
        var k = c.findById(x.courseId).orElseThrow();
        if (p.get("departmentId") == null || p.get("semester") == null || ((Number) p.get("departmentId")).longValue() != k.departmentId || ((Number) p.get("semester")).intValue() != k.semester)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course is not for your department and semester");
        x.studentId = ((Number) p.get("id")).longValue();
        if (e.existsByStudentIdAndCourseId(x.studentId, k.id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Already enrolled");
        x.id = null;
        x.enrollmentDate = java.time.LocalDate.now();
        return e.save(x);
    }
    @GetMapping("/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Enrollment> all() { return e.findAll(); }
    @GetMapping("/enrollments/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<Enrollment> mine(Authentication a, @RequestHeader("Authorization") String t) {
        return e.findByStudentId(((Number) get("http://localhost:8082/api/students/user/" + a.getName(), t).get("id")).longValue());
    }
    @GetMapping("/courses/{id}/students")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<Enrollment> students(@PathVariable Long id, Authentication a, @RequestHeader("Authorization") String t) {
        if (a.getAuthorities().toString().contains("FACULTY")) {
            var f = (Number) get("http://localhost:8083/api/faculty/user/" + a.getName(), t).get("id");
            if (!Objects.equals(c.findById(id).orElseThrow().facultyId, f.longValue())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your course");
        }
        return e.findByCourseId(id);
    }
}
