package az.iktex.organization.structure.test_ders.security;

import az.iktex.organization.structure.test_ders.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] PUBLIC_URLS = {
            "/api/auth/register", "/api/auth/login", "/api/auth/refresh",
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error"
    };

    private static final String[] SCHOOL_URLS = {
            "/api/students/**", "/api/courses/**",
            "/api/authors/**", "/api/books/**"
    };

    private static final String[] STAFF_URLS = {
            "/api/departments/**", "/api/employees/**"
    };

    private final RestAuthenticationEntryPoint entryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF cookie-nin avtomatik göndərilməsinə əsaslanır.
                // Token Authorization header-ində gedir, ona görə söndürülür.
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/users/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, SCHOOL_URLS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, SCHOOL_URLS).hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, SCHOOL_URLS).hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PATCH, SCHOOL_URLS).hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers(HttpMethod.POST, STAFF_URLS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, STAFF_URLS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, STAFF_URLS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, STAFF_URLS).hasRole("ADMIN")

                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // Filter yalnız security chain daxilində işləsin
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {
        var registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}