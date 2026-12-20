package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ---------- ORM (derived query) ----------
    List<Employee> findAllByDepartmentId(Long departmentId);

    List<Employee> findAllBySalaryBetween(BigDecimal min, BigDecimal max);

    boolean existsByNameAndSurnameAndDepartmentId(String name, String surname, Long departmentId);

    boolean existsByDepartmentId(Long departmentId); // departament silinməzdən əvvəl yoxlama (hasEmployees)

    // ---------- JPQL ----------
    @Query("select avg(e.salary) from Employee e where e.department.id = :departmentId")
    Double findAverageSalaryByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("select e from Employee e join fetch e.department where e.id = :id")
    java.util.Optional<Employee> findByIdWithDepartment(@Param("id") Long id);
}