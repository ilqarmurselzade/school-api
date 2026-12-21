package az.iktex.organization.structure.test_ders.security;
import az.iktex.organization.structure.test_ders.entity.Account;
import az.iktex.organization.structure.test_ders.enums.Role;
import az.iktex.organization.structure.test_ders.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final AccountRepository repository;
    private final PasswordEncoder encoder;

    @Value("${app.security.admin.username}")
    private String username;

    @Value("${app.security.admin.email}")
    private String email;

    @Value("${app.security.admin.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (repository.existsByRole(Role.ADMIN)) {
            return;
        }
        repository.save(Account.builder()
                .username(username)
                .email(email)
                .password(encoder.encode(password))
                .role(Role.ADMIN)
                .build());
    }
}
