package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    // ---------- ORM (derived query) ----------
    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, Long id);

    List<Course> findAllByStudentsId(Long studentId); // tələbənin kursları

    long countByStudentsId(Long studentId);

    // ---------- JPQL ----------
    // Kurs silməzdən əvvəl tələbələri də gətiririk ki, əlaqəni qıra bilək
    @Query("select c from Course c left join fetch c.students where c.id = :id")
    Optional<Course> findByIdWithStudents(@Param("id") Long id);

    @Query("select size(c.students) from Course c where c.id = :id")
    int countStudents(@Param("id") Long id); // kursdakı tələbə sayı
}