package az.iktex.organization.structure.test_ders.security.jwt;

import az.iktex.organization.structure.test_ders.enums.TokenType;

import java.time.Instant;

public record IssuedToken(String value, String jti, TokenType type,
                          Instant issuedAt, Instant expiresAt) {}