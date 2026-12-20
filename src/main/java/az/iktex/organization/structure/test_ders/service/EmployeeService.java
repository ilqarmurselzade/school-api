package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Department;
import az.iktex.organization.structure.test_ders.entity.Employee;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.exception.AlreadyExistsException;
import az.iktex.organization.structure.test_ders.exception.InvalidRequestException;
import az.iktex.organization.structure.test_ders.exception.NotFoundException;
import az.iktex.organization.structure.test_ders.mapper.EmployeeMapper;
import az.iktex.organization.structure.test_ders.repository.DepartmentRepository;
import az.iktex.organization.structure.test_ders.repository.EmployeeRepository;
import az.iktex.organization.structure.test_ders.request.EmployeeRequest;
import az.iktex.organization.structure.test_ders.response.EmployeeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = findDepartment(request.departmentId());
        if (employeeRepository.existsByNameAndSurnameAndDepartmentId(
                request.name(), request.surname(), department.getId())) {
            throw new AlreadyExistsException(ErrorCode.EMPLOYEE_ALREADY_EXISTS);
        }
        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    public EmployeeResponse getById(Long id) {
        // department LAZY olduğu üçün JOIN FETCH ilə gətiririk
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));
        return employeeMapper.toResponse(employee);
    }

    public List<EmployeeResponse> getByDepartment(Long departmentId) {
        findDepartment(departmentId);
        return employeeMapper.toResponseList(employeeRepository.findAllByDepartmentId(departmentId));
    }

    public List<EmployeeResponse> getBySalaryRange(BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) > 0) {
            throw new InvalidRequestException(ErrorCode.EMPLOYEE_SALARY_RANGE);
        }
        return employeeMapper.toResponseList(employeeRepository.findAllBySalaryBetween(min, max));
    }

    public BigDecimal getAverageSalary(Long departmentId) {
        findDepartment(departmentId);
        Double avg = employeeRepository.findAverageSalaryByDepartmentId(departmentId);
        return avg == null ? BigDecimal.ZERO : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));
        employeeMapper.updateEntity(request, employee);
        employee.setDepartment(findDepartment(request.departmentId())); // departament dəyişə bilər
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));
        employeeRepository.delete(employee); // departament qalır, cascade yoxdur
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));
    }
}