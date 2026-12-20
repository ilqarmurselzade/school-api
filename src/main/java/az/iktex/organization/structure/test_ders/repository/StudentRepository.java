package az.iktex.organization.structure.test_ders.repository;

import az.iktex.organization.structure.test_ders.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // ---------- ORM (derived query) ----------
    boolean existsByIdAndCoursesId(Long id, Long courseId); // tələbə bu kursa artıq yazılıb?

    List<Student> findAllByCoursesId(Long courseId);

    List<Student> findAllByAgeGreaterThanEqual(Integer age);

    // ---------- JPQL ----------
    // left join fetch: kursu olmayan tələbə də qayıtsın, kurslar isə tək SELECT ilə gəlsin
    @Query("select s from Student s left join fetch s.courses where s.id = :id")
    Optional<Student> findByIdWithCourses(@Param("id") Long id);

    @Query("select s from Student s where s.courses is empty")
    List<Student> findAllWithoutCourses();
}