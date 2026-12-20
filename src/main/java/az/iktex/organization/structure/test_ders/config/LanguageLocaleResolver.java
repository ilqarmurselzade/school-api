package az.iktex.organization.structure.test_ders.config;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

public class LanguageLocaleResolver implements LocaleResolver {

    private static final Locale AZ = Locale.forLanguageTag("az");
    private static final Locale EN = Locale.ENGLISH;
    private static final Locale RU = Locale.forLanguageTag("ru");

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String lang = request.getParameter("lang");
        if (lang == null || lang.isBlank()) {
            lang = request.getHeader("Accept-Language");
        }
        return parse(lang);
    }

    private Locale parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return AZ;
        }
        // "en-US,en;q=0.9" -> "en"
        String first = raw.split(",")[0].split(";")[0].trim().toLowerCase();
        String code = first.split("[-_]")[0];

        return switch (code) {
            case "az", "aze" -> AZ;
            case "en", "eng" -> EN;
            case "ru", "rus" -> RU;
            default -> AZ;
        };
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        throw new UnsupportedOperationException("Dil yalnız ?lang və ya Accept-Language ilə təyin olunur");
    }
}