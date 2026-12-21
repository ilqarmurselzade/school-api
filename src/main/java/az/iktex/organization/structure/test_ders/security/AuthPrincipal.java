package az.iktex.organization.structure.test_ders.security;
import az.iktex.organization.structure.test_ders.enums.Role;
public record AuthPrincipal(Long accountId, String username, Role role,
                            String jti, String sid) {}