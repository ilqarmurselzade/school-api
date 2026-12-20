package az.iktex.organization.structure.test_ders.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        @Schema(description = "HTTP status kodu", example = "404")
        int status,

        @Schema(description = "Dildən asılı olmayan xəta kodu", example = "ERR-2000")
        String code,

        @Schema(description = "Seçilmiş dildə xəta mesajı", example = "Tələbə tapılmadı: 99999")
        String message,

        @Schema(description = "Yalnız validasiya xətasında dolu: sahə -> mesaj", example = "{\"name\": \"Bu sahə mütləqdir\"}")
        Map<String, String> errors,

        @Schema(description = "Sorğunun trace id-si (X-Trace-Id ilə eynidir)", example = "test-12345")
        String traceId,

        @Schema(description = "Xətanın baş verdiyi vaxt", example = "2026-12-20T22:14:53.0778541")
        LocalDateTime timestamp
) {}