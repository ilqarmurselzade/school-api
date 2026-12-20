package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.StudentRequest;
import az.iktex.organization.structure.test_ders.response.StudentResponse;
import az.iktex.organization.structure.test_ders.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> create(@RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(request));
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @GetMapping
    public List<StudentResponse> getAll() {
        return studentService.getAll();
    }

    @GetMapping("/without-courses")
    public List<StudentResponse> getWithoutCourses() {
        return studentService.getWithoutCourses();
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<StudentResponse> enroll(@PathVariable Long studentId,
                                                  @PathVariable Long courseId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.enroll(studentId, courseId));
    }

    @DeleteMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Void> unenroll(@PathVariable Long studentId,
                                         @PathVariable Long courseId) {
        studentService.unenroll(studentId, courseId);
        return ResponseEntity.noContent().build();
    }
}