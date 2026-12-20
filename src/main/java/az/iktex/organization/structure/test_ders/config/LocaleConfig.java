package az.iktex.organization.structure.test_ders.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class LocaleConfig {

    // Bean adı mütləq "localeResolver" olmalıdır, yoxsa Spring öz default-unu işlədəcək
    @Bean
    public LocaleResolver localeResolver() {
        return new LanguageLocaleResolver();
    }
}