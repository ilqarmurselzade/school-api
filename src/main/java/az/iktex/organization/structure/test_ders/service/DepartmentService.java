package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Department;
import az.iktex.organization.structure.test_ders.mapper.DepartmentMapper;
import az.iktex.organization.structure.test_ders.repository.DepartmentRepository;
import az.iktex.organization.structure.test_ders.repository.EmployeeRepository;
import az.iktex.organization.structure.test_ders.request.DepartmentRequest;
import az.iktex.organization.structure.test_ders.response.DepartmentResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentMapper departmentMapper;

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new IllegalStateException("Department already exists: " + request.name());
        }
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
        return departmentMapper.toDetailResponse(department);
    }

    public List<DepartmentResponse> getAll() {
        return departmentMapper.toResponseList(departmentRepository.findAll());
    }

    public List<DepartmentResponse> getWithoutEmployees() {
        return departmentMapper.toResponseList(departmentRepository.findAllWithoutEmployees());
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
        if (departmentRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new IllegalStateException("Department name already used: " + request.name());
        }
        departmentMapper.updateEntity(request, department);
        // save() çağırmırıq: managed entity dəyişiklikləri tranzaksiya sonunda avtomatik flush olunur
        return departmentMapper.toResponse(department);
    }

    @Transactional
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
        // cascade = ALL olduğu üçün silinsəydi işçilər də silinərdi, ona görə əvvəlcə yoxlayırıq
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new IllegalStateException("Department has employees, cannot delete: " + id);
        }
        departmentRepository.delete(department);
    }
}