package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.*;
import az.iktex.organization.structure.test_ders.enums.*;
import az.iktex.organization.structure.test_ders.repository.*;
import az.iktex.organization.structure.test_ders.response.AuthResponse;
import az.iktex.organization.structure.test_ders.security.jwt.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtService jwtService;
    private final JwtProperties props;
    private final AuthTokenRepository authTokenRepository;

    @Transactional
    public AuthResponse issuePair(Account account, String sessionId) {
        IssuedToken access = jwtService.generate(account, TokenType.ACCESS, sessionId);
        IssuedToken refresh = jwtService.generate(account, TokenType.REFRESH, sessionId);

        save(account, sessionId, access);
        save(account, sessionId, refresh);

        return new AuthResponse(
                "Bearer",
                access.value(), props.accessTokenTtl().toSeconds(),
                refresh.value(), props.refreshTokenTtl().toSeconds());
    }

    // Bazaya yalnız jti yazılır, tokenin özü yazılmır
    private void save(Account account, String sessionId, IssuedToken t) {
        AuthToken entity = new AuthToken();
        entity.setJti(t.jti());
        entity.setSessionId(sessionId);
        entity.setTokenType(t.type());
        entity.setAccount(account);
        entity.setIssuedAt(t.issuedAt());
        entity.setExpiresAt(t.expiresAt());
        authTokenRepository.save(entity);
    }
}