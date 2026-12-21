package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.AuthToken;
import az.iktex.organization.structure.test_ders.entity.TokenBlacklist;
import az.iktex.organization.structure.test_ders.enums.RevokeReason;
import az.iktex.organization.structure.test_ders.repository.AuthTokenRepository;
import az.iktex.organization.structure.test_ders.repository.TokenBlacklistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final TokenBlacklistRepository blacklistRepository;
    private final AuthTokenRepository authTokenRepository;

    /** Filter bunu her sorgu zamani cagirir (unique index sayesinde suretli). */
    public boolean isBlacklisted(String jti) {
        return blacklistRepository.existsByJti(jti);
    }

    /**
     * Idempotent: token artiq blacklist-dedirse hec ne etmir.
     * Muddeti kecmis tokeni blacklist-e yazmir (o onsuz da isleməz).
     * Metod ozu @Transactional DEYIL: her repository cagirisi oz tranzaksiyasindadir,
     * beləcə tutulub udulan DataIntegrityViolationException digər yazilari rollback etmir.
     */
    public void blacklist(AuthToken token, RevokeReason reason) {
        if (blacklistRepository.existsByJti(token.getJti())) {
            return;
        }
        Instant now = Instant.now();

        token.setRevoked(true);
        token.setRevokedAt(now);
        token.setRevokeReason(reason);
        authTokenRepository.save(token);

        if (!token.getExpiresAt().isAfter(now)) {
            return;
        }

        TokenBlacklist entry = new TokenBlacklist();
        entry.setJti(token.getJti());
        entry.setAccountId(token.getAccount().getId());
        entry.setTokenType(token.getTokenType());
        entry.setReason(reason);
        entry.setExpiresAt(token.getExpiresAt());

        try {
            blacklistRepository.saveAndFlush(entry);
        } catch (DataIntegrityViolationException e) {
            // paralel logout eyni jti-ni yazib; token onsuz da blacklist-dedir
            log.debug("jti already blacklisted: {}", token.getJti());
        }
    }

    /** Sessiyanin butun aktiv tokenleri (access + refresh). */
    public void revokeSession(String sessionId, RevokeReason reason) {
        authTokenRepository.findAllBySessionIdAndRevokedFalse(sessionId)
                .forEach(t -> blacklist(t, reason));
    }

    /** Hesabin butun aktiv tokenleri. */
    public void revokeAll(Long accountId, RevokeReason reason) {
        authTokenRepository.findAllByAccountIdAndRevokedFalse(accountId)
                .forEach(t -> blacklist(t, reason));
    }
}