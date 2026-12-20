package az.iktex.organization.structure.test_ders.repository;
import az.iktex.organization.structure.test_ders.entity.User;
import az.iktex.organization.structure.test_ders.enums.Gender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // ===== ORM (derived query): metodun adından sorğu yaranır =====

    boolean existsByEmail(String email);

    // Başqa user-də bu email varmı? (update zamanı öz emailimizi sayma)
    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<User> findByEmail(String email);

    List<User> findAllByGender(Gender gender);

    List<User> findAllByPassportIsNull();

    // ===== JPQL =====

    // User-i passport ilə BİR sorğuda gətirir (N+1 problemi olmur)
    @Query("select u from User u left join fetch u.passport where u.id = :id")
    Optional<User> findByIdWithPassport(@Param("id") Long id);

    @Query("select u from User u left join fetch u.passport")
    List<User> findAllWithPassport();
}
