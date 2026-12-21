package az.iktex.organization.structure.test_ders.response;

import az.iktex.organization.structure.test_ders.entity.Account;
import az.iktex.organization.structure.test_ders.enums.Role;

import java.time.Instant;

// Şifrə (hətta hash) heç vaxt response-da olmur.
public record AccountResponse(
        Long id,
        String username,
        String email,
        Role role,
        boolean enabled,
        Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUsername(),
                account.getEmail(),
                account.getRole(),
                account.isEnabled(),
                account.getCreatedAt());
    }
}