package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Department;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.exception.AlreadyExistsException;
import az.iktex.organization.structure.test_ders.exception.BusinessException;
import az.iktex.organization.structure.test_ders.exception.NotFoundException;
import az.iktex.organization.structure.test_ders.mapper.DepartmentMapper;
import az.iktex.organization.structure.test_ders.repository.DepartmentRepository;
import az.iktex.organization.structure.test_ders.repository.EmployeeRepository;
import az.iktex.organization.structure.test_ders.request.DepartmentRequest;
import az.iktex.organization.structure.test_ders.response.DepartmentResponse;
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
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));
        if (departmentRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new AlreadyExistsException(ErrorCode.DEPARTMENT_NAME_USED);
        }
        departmentMapper.updateEntity(request, department);
        // save() çağırmırıq: managed entity dəyişiklikləri tranzaksiya sonunda avtomatik flush olunur
        return departmentMapper.toResponse(department);
    }
    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new AlreadyExistsException(ErrorCode.DEPARTMENT_ALREADY_EXISTS);
        }
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));
        return departmentMapper.toDetailResponse(department);
    }

    public List<DepartmentResponse> getAll() {
        return departmentMapper.toResponseList(departmentRepository.findAll());
    }

    public List<DepartmentResponse> getWithoutEmployees() {
        return departmentMapper.toResponseList(departmentRepository.findAllWithoutEmployees());
    }
    @Transactional
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));
        // cascade = ALL olduğu üçün silinsəydi işçilər də silinərdi, ona görə əvvəlcə yoxlayırıq
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessException(ErrorCode.DEPARTMENT_HAS_EMPLOYEES);
        }
        departmentRepository.delete(department);
    }
}