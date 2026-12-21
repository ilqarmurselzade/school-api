package az.iktex.organization.structure.test_ders.security.jwt;
import az.iktex.organization.structure.test_ders.entity.Account;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.enums.TokenType;
import az.iktex.organization.structure.test_ders.repository.AccountRepository;
import az.iktex.organization.structure.test_ders.security.AuthPrincipal;
import az.iktex.organization.structure.test_ders.service.TokenBlacklistService;
import az.iktex.organization.structure.test_ders.exception.UnauthorizedException;
import az.iktex.organization.structure.test_ders.exception.ForbiddenException;
import az.iktex.organization.structure.test_ders.exception.BaseException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;
    private final AccountRepository accountRepository;
    private final HandlerExceptionResolver resolver;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   TokenBlacklistService blacklistService,
                                   AccountRepository accountRepository,
                                   @Qualifier("handlerExceptionResolver")
                                   HandlerExceptionResolver resolver) {
        this.jwtService = jwtService;
        this.blacklistService = blacklistService;
        this.accountRepository = accountRepository;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.parse(header.substring(BEARER.length()));

            // 4. type == ACCESS?
            if (!TokenType.ACCESS.name().equals(claims.get("type", String.class))) {
                throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
            }
            // 5. jti blacklist-de deyil?
            if (blacklistService.isBlacklisted(claims.getId())) {
                throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);
            }
            // 6. hesab movcud ve enabled?
            Account account = accountRepository.findByUsername(claims.getSubject())
                    .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
            if (!account.isEnabled()) {
                throw new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED);
            }
            // 7. SecurityContext
            var principal = new AuthPrincipal(account.getId(), account.getUsername(),
                    account.getRole(), claims.getId(), claims.get("sid", String.class));
            var auth = new UsernamePasswordAuthenticationToken(
                    principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name())));
            SecurityContextHolder.getContext().setAuthentication(auth);

            MDC.put("username", claims.getSubject());

        } catch (ExpiredJwtException e) {            // JwtException-dan EVVEL
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED));
            return;
        } catch (JwtException | IllegalArgumentException e) {
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
            return;
        } catch (BaseException e) {
            fail(request, response, e);
            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("username");
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, Exception ex) {
        SecurityContextHolder.clearContext();
        resolver.resolveException(req, res, null, ex);
    }
}
