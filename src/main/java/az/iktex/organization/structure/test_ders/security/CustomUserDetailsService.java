package az.iktex.organization.structure.test_ders.security;
import az.iktex.organization.structure.test_ders.entity.Account;
import az.iktex.organization.structure.test_ders.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AccountRepository repository;

    @Override
    public UserDetails loadUserByUsername(String login) {
        Account account = repository.findByUsernameOrEmail(login, login)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));

        // Layihədə öz User entity-n olduğu üçün Spring-in User-i tam adla yazılır
        return org.springframework.security.core.userdetails.User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .authorities("ROLE_" + account.getRole().name())
                .disabled(!account.isEnabled())
                .build();
    }
}