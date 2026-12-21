package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.*;
import az.iktex.organization.structure.test_ders.enums.*;
import az.iktex.organization.structure.test_ders.exception.*;
import az.iktex.organization.structure.test_ders.repository.*;
import az.iktex.organization.structure.test_ders.request.*;
import az.iktex.organization.structure.test_ders.response.*;
import az.iktex.organization.structure.test_ders.security.AuthPrincipal;
import az.iktex.organization.structure.test_ders.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final AuthTokenRepository authTokenRepository;
    private final TokenBlacklistRepository blacklistRepository;
    private final TokenBlacklistService blacklistService;
    private final TokenService tokenService;
    private final JwtService jwtService;

    // ---------- REGISTER ----------
    @Transactional
    public AccountResponse register(RegisterRequest req) {
        if (accountRepository.existsByUsername(req.username())) {
            throw new BusinessException(ErrorCode.ACCOUNT_USERNAME_EXISTS);   // ERR-2711
        }
        if (accountRepository.existsByEmail(req.email())) {
            throw new BusinessException(ErrorCode.ACCOUNT_EMAIL_EXISTS);      // ERR-2712
        }

        Account account = new Account();
        account.setUsername(req.username());
        account.setEmail(req.email());
        account.setPassword(passwordEncoder.encode(req.password()));      // yalnız BCrypt hash
        account.setRole(Role.USER);                                       // rol həmişə USER
        account.setEnabled(true);

        return AccountResponse.from(accountRepository.save(account));
    }

    // ---------- LOGIN ----------
    // Şifrəni özümüz yoxlamırıq, AuthenticationManager yoxlayır.
    // Səhv şifrə / tapılmayan istifadəçi -> BadCredentialsException (ERR-2701)
    // Söndürülmüş hesab -> DisabledException (ERR-2708)
    @Transactional
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.login(), req.password()));

        Account account = accountRepository.findByUsernameOrEmail(req.login(), req.login())
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_BAD_CREDENTIALS));

        String sessionId = UUID.randomUUID().toString();   // hər login = yeni sessiya
        return tokenService.issuePair(account, sessionId);
    }

    // ---------- REFRESH ----------
    // noRollbackFor seçdim: revokeAll bazaya yazılandan sonra exception atırıq.
    // Bunsuz Spring RuntimeException görüb tranzaksiyanı geri qaytarar və ləğvetmə yazılmaz.
    // Bu həll REQUIRES_NEW-dan sadədir, çünki bütün işlər bir tranzaksiyada qalır.
    @Transactional(noRollbackFor = {UnauthorizedException.class, ForbiddenException.class})
    public AuthResponse refresh(RefreshRequest req) {
        Claims claims = parseOrThrow(req.refreshToken());

        // 1) Bu refresh token olmalıdır
        if (!TokenType.REFRESH.name().equals(claims.get("type", String.class))) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
        }
        String jti = claims.getId();
        String sid = claims.get("sid", String.class);

        // 2) Blacklist-də varmı?
        Optional<TokenBlacklist> blacklisted = blacklistRepository.findByJti(jti);
        if (blacklisted.isPresent()) {
            TokenBlacklist b = blacklisted.get();
            if (b.getReason() == RevokeReason.REFRESH_ROTATION) {
                // Köhnə refresh yenidən gəlib: kimsə onu oğurlayıb ola bilər.
                // Kimin haqlı olduğu bilinmir -> hesabın bütün tokenləri bağlanır.
                blacklistService.revokeAll(b.getAccountId(), RevokeReason.REFRESH_REUSE_DETECTED);
                throw new UnauthorizedException(ErrorCode.AUTH_REFRESH_REUSED);   // ERR-2706
            }
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);        // ERR-2704
        }

        // 3) Bu token bizim bazada varmı? (stateful yoxlama)
        authTokenRepository.findByJti(jti)
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));

        // 4) Hesab var və aktivdirmi?
        Account account = accountRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
        if (!account.isEnabled()) {
            throw new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED);        // ERR-2708
        }

        // 5) Köhnə cütü ləğv et (REFRESH_ROTATION), eyni sid ilə yenisini ver
        blacklistService.revokeSession(sid, RevokeReason.REFRESH_ROTATION);
        return tokenService.issuePair(account, sid);
    }

    // ---------- LOGOUT ----------
    // Tokeni yenidən parse etmirik: filter sid-i AuthPrincipal-a artıq yazıb.
    @Transactional
    public void logout(AuthPrincipal principal) {
        blacklistService.revokeSession(principal.sid(), RevokeReason.LOGOUT);
    }

    @Transactional
    public void logoutAll(AuthPrincipal principal) {
        blacklistService.revokeAll(principal.accountId(), RevokeReason.LOGOUT_ALL);
    }

    // ---------- ME ----------
    @Transactional(readOnly = true)
    public AccountResponse me(AuthPrincipal principal) {
        Account account = accountRepository.findById(principal.accountId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));   // ERR-2710
        return AccountResponse.from(account);
    }

    // ---------- SESSİYALAR ----------
    @Transactional(readOnly = true)
    public List<SessionResponse> sessions(AuthPrincipal principal) {
        // Aktiv sessiya = ləğv olunmamış və vaxtı bitməmiş REFRESH token
        return authTokenRepository
                .findActive(principal.accountId(), TokenType.REFRESH, Instant.now())
                .stream()
                .map(t -> new SessionResponse(
                        t.getSessionId(),
                        t.getIssuedAt(),
                        t.getExpiresAt(),
                        t.getSessionId().equals(principal.sid())))
                .toList();
    }

    @Transactional
    public void revokeSession(AuthPrincipal principal, String sessionId) {
        // Yalnız öz sessiyaların arasında axtarırıq; başqasınınkı tapılmayacaq -> 404
        boolean mine = authTokenRepository
                .findActive(principal.accountId(), TokenType.REFRESH, Instant.now())
                .stream()
                .anyMatch(t -> t.getSessionId().equals(sessionId));
        if (!mine) {
            throw new BusinessException(ErrorCode.SESSION_NOT_FOUND);                 // ERR-2716
        }
        blacklistService.revokeSession(sessionId, RevokeReason.SESSION_REVOKED);
    }

    // ---------- ŞİFRƏ DƏYİŞMƏ ----------
    @Transactional
    public void changePassword(AuthPrincipal principal, ChangePasswordRequest req) {
        Account account = accountRepository.findById(principal.accountId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!passwordEncoder.matches(req.oldPassword(), account.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_OLD_PASSWORD_WRONG);           // ERR-2713
        }
        if (passwordEncoder.matches(req.newPassword(), account.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_PASSWORD_SAME);                // ERR-2714
        }

        account.setPassword(passwordEncoder.encode(req.newPassword()));
        account.setPasswordChangedAt(Instant.now());
        accountRepository.save(account);

        blacklistService.revokeAll(account.getId(), RevokeReason.PASSWORD_CHANGED);
    }

    // jjwt exception-larını özümüz ErrorCode-a çeviririk
    private Claims parseOrThrow(String token) {
        try {
            return jwtService.parse(token);
        } catch (ExpiredJwtException e) {                    // JwtException-dan ƏVVƏL
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID);
        }
    }
}