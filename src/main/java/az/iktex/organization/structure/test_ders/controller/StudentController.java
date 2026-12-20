package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.StudentRequest;
import az.iktex.organization.structure.test_ders.response.StudentResponse;
import az.iktex.organization.structure.test_ders.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import jakarta.validation.Valid;
@Tag(name = "Student", description = "Tələbə əməliyyatları")
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    @Operation(summary = "Yeni tələbə yarat",
            description = "Validasiya xətasında 400 (ERR-1000)")
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(request));
    }
    @Operation(summary = "Tələbəni ID ilə tap",
            description = "Tapılmasa 404 (ERR-2000)")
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