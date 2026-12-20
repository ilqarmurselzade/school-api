package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // ---------- ORM (derived query) ----------
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    Optional<Department> findByName(String name);

    // ---------- JPQL ----------
    // JOIN FETCH: open-in-view=false olduğu üçün işçiləri eyni SELECT ilə gətiririk (N+1 yoxdur)
    @Query("select d from Department d left join fetch d.employees where d.id = :id")
    Optional<Department> findByIdWithEmployees(@Param("id") Long id);

    @Query("select d from Department d where d.employees is empty")
    List<Department> findAllWithoutEmployees();
}