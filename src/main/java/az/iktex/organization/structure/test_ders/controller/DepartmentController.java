package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.DepartmentRequest;
import az.iktex.organization.structure.test_ders.response.DepartmentResponse;
import az.iktex.organization.structure.test_ders.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Department", description = "Şöbə əməliyyatları")
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(summary = "Yeni şöbə yarat",
            description = "Validasiya xətasında 400 (ERR-1000). Şöbə artıq varsa 409 (ERR-2201), ad istifadə olunursa 409 (ERR-2202)")
    @PostMapping
    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.create(request));
    }

    @Operation(summary = "Şöbəni ID ilə tap",
            description = "Tapılmasa 404 (ERR-2200)")
    @GetMapping("/{id}")
    public DepartmentResponse getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @Operation(summary = "Bütün şöbələrin siyahısı",
            description = "Bütün şöbələri qaytarır")
    @GetMapping
    public List<DepartmentResponse> getAll() {
        return departmentService.getAll();
    }

    @Operation(summary = "İşçisi olmayan şöbələr",
            description = "İşçisi olmayan şöbələrin siyahısını qaytarır")
    @GetMapping("/without-employees")
    public List<DepartmentResponse> getWithoutEmployees() {
        return departmentService.getWithoutEmployees();
    }

    @Operation(summary = "Şöbəni yenilə",
            description = "Tapılmasa 404 (ERR-2200). Validasiya xətasında 400 (ERR-1000). Ad istifadə olunursa 409 (ERR-2202)")
    @PutMapping("/{id}")
    public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return departmentService.update(id, request);
    }

    @Operation(summary = "Şöbəni sil",
            description = "Tapılmasa 404 (ERR-2200). Şöbədə işçi varsa 409 (ERR-2203)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}