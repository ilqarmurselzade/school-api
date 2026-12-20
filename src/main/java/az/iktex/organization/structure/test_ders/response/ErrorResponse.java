package az.iktex.organization.structure.test_ders.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        @Schema(description = "HTTP status kodu", example = "404")
        int status,

        @Schema(description = "Xəta kodu (dildən asılı olmayaraq eynidir)", example = "ERR-2000")
        String code,

        @Schema(description = "Seçilmiş dildə xəta mesajı", example = "Student not found: 99999")
        String message,

        @Schema(description = "Validasiya xətaları: sahə adı → mesaj. Yalnız validasiyada dolu olur")
        Map<String, String> errors,

        @Schema(description = "Sorğunun trace ID-si (X-Trace-Id ilə eynidir)", example = "test-12345")
        String traceId,

        @Schema(description = "Xətanın baş verdiyi vaxt", example = "2026-11-03T09:58:08.290767")
        LocalDateTime timestamp
) {}