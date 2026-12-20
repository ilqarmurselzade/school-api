package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.EmployeeRequest;
import az.iktex.organization.structure.test_ders.response.EmployeeResponse;
import az.iktex.organization.structure.test_ders.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(request));
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @GetMapping("/department/{departmentId}")
    public List<EmployeeResponse> getByDepartment(@PathVariable Long departmentId) {
        return employeeService.getByDepartment(departmentId);
    }

    @GetMapping("/salaryrange")
    public List<EmployeeResponse> getBySalaryRange(@RequestParam BigDecimal min,
                                                   @RequestParam BigDecimal max) {
        return employeeService.getBySalaryRange(min, max);
    }

    @GetMapping("/department/{id}/averagesalary")
    public BigDecimal getAverageSalary(@PathVariable Long id) {
        return employeeService.getAverageSalary(id);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}