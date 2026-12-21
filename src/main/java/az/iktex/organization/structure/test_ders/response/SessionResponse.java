package az.iktex.organization.structure.test_ders.response;
import java.time.Instant;
public record SessionResponse(
        String sessionId,
        Instant loginAt,
        Instant expiresAt,
        boolean current) {
}
