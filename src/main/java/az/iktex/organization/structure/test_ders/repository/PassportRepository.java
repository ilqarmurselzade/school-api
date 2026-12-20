package az.iktex.organization.structure.test_ders.repository;
import az.iktex.organization.structure.test_ders.entity.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PassportRepository extends JpaRepository<Passport, Long> {

    // ===== ORM (derived query) =====

    boolean existsBySerialNumber(String serialNumber);

    boolean existsByUserId(Long userId);

    Optional<Passport> findByUserId(Long userId);

    // ===== JPQL =====

    @Query("select p from Passport p join fetch p.user where p.id = :id")
    Optional<Passport> findByIdWithUser(@Param("id") Long id);

    @Query("select p from Passport p where p.country = :country order by p.issueDate")
    List<Passport> findByCountrySorted(@Param("country") String country);
}
