package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.CourseRequest;
import az.iktex.organization.structure.test_ders.response.CourseResponse;
import az.iktex.organization.structure.test_ders.response.StudentResponse;
import az.iktex.organization.structure.test_ders.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Course", description = "Kurs əməliyyatları")
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "Yeni kurs yarat",
            description = "Validasiya xətasında 400 (ERR-1000). Kurs artıq varsa 409 (ERR-2101), ad istifadə olunursa 409 (ERR-2102)")
    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.create(request));
    }

    @Operation(summary = "Bütün kursların siyahısı",
            description = "Bütün kursları qaytarır")
    @GetMapping
    public List<CourseResponse> getAll() {
        return courseService.getAll();
    }

    @Operation(summary = "Kursu ID ilə tap",
            description = "Tapılmasa 404 (ERR-2100)")
    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @Operation(summary = "Tələbənin kursları",
            description = "Tələbə tapılmasa 404 (ERR-2000)")
    @GetMapping("/student/{studentId}")
    public List<CourseResponse> getByStudent(@PathVariable Long studentId) {
        return courseService.getByStudent(studentId);
    }

    @Operation(summary = "Kursun tələbələri",
            description = "Kurs tapılmasa 404 (ERR-2100)")
    @GetMapping("/{id}/students")
    public List<StudentResponse> getStudents(@PathVariable Long id) {
        return courseService.getStudents(id);
    }

    @Operation(summary = "Kursdakı tələbə sayı",
            description = "Kurs tapılmasa 404 (ERR-2100)")
    @GetMapping("/{id}/students/count")
    public int countStudents(@PathVariable Long id) {
        return courseService.countStudents(id);
    }

    @Operation(summary = "Kursu yenilə",
            description = "Tapılmasa 404 (ERR-2100). Validasiya xətasında 400 (ERR-1000). Ad istifadə olunursa 409 (ERR-2102)")
    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.update(id, request);
    }

    @Operation(summary = "Kursu sil",
            description = "Tapılmasa 404 (ERR-2100)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}