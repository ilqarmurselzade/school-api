package az.iktex.organization.structure.test_ders.repository;
import az.iktex.organization.structure.test_ders.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import az.iktex.organization.structure.test_ders.entity.Account;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUsernameOrEmail(String username, String email);
    Optional<Account> findByUsername(String username);
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<Account> findAllByRole(Role role);
}