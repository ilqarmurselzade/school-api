package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.EmployeeRequest;
import az.iktex.organization.structure.test_ders.response.EmployeeResponse;
import az.iktex.organization.structure.test_ders.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Employee", description = "İşçilərin idarə olunması (yaratma, axtarış, yeniləmə, silmə)")
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(
            summary = "Yeni işçi yarat",
            description = "Yeni işçi yaradır və 201 qaytarır. "
                    + "Validasiya xətasında 400 (ERR-1000); "
                    + "maaş aralığı yanlışdırsa 400 (ERR-2302); "
                    + "department tapılmasa 404 (ERR-2200); "
                    + "işçi artıq mövcuddursa 409 (ERR-2301)."
    )
    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(request));
    }

    @Operation(
            summary = "İşçini ID ilə tap",
            description = "Tapılmasa 404 (ERR-2300). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @Operation(
            summary = "Department üzrə işçiləri siyahıla",
            description = "Verilmiş department-in bütün işçilərini qaytarır. "
                    + "Department tapılmasa 404 (ERR-2200). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/department/{departmentId}")
    public List<EmployeeResponse> getByDepartment(@PathVariable Long departmentId) {
        return employeeService.getByDepartment(departmentId);
    }

    @Operation(
            summary = "Maaş aralığına görə işçiləri tap",
            description = "min və max maaş arasındakı işçiləri qaytarır. "
                    + "min > max olarsa 400 (ERR-2302). "
                    + "Parametr çatışmırsa 400 (ERR-1004), düzgün rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/salaryrange")
    public List<EmployeeResponse> getBySalaryRange(@RequestParam BigDecimal min,
                                                   @RequestParam BigDecimal max) {
        return employeeService.getBySalaryRange(min, max);
    }

    @Operation(
            summary = "Department-in orta maaşı",
            description = "Department işçilərinin orta maaşını qaytarır. "
                    + "Department tapılmasa 404 (ERR-2200)."
    )
    @GetMapping("/department/{id}/averagesalary")
    public BigDecimal getAverageSalary(@PathVariable Long id) {
        return employeeService.getAverageSalary(id);
    }

    @Operation(
            summary = "İşçini yenilə",
            description = "İşçi tapılmasa 404 (ERR-2300); department tapılmasa 404 (ERR-2200); "
                    + "maaş aralığı yanlışdırsa 400 (ERR-2302); "
                    + "validasiya xətasında 400 (ERR-1000)."
    )
    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id,
                                   @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @Operation(
            summary = "İşçini sil",
            description = "Uğurlu silmədə 204 qaytarır. Tapılmasa 404 (ERR-2300)."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}