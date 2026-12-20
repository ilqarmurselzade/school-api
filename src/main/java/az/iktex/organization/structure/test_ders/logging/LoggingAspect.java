package az.iktex.organization.structure.test_ders.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.regex.Pattern;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    // Həssas parametr adları loga düşməsin
    private static final Pattern SENSITIVE = Pattern.compile("(?i).*(password|passwd|secret|token|parol).*");

    @Pointcut("within(az.iktex.organization.structure.test_ders.controller..*)")
    public void controllerLayer() {}

    @Pointcut("within(az.iktex.organization.structure.test_ders.service..*)")
    public void serviceLayer() {}

    @Around("controllerLayer() || serviceLayer()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        String method = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        // controller: INFO, service: DEBUG
        Level level = signature.getDeclaringTypeName().contains(".controller.") ? Level.INFO : Level.DEBUG;

        log.atLevel(level).log("--> {} args={}", method, maskedArgs(signature, pjp.getArgs()));
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            log.atLevel(level).log("<-- {} ({} ms)", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            // stack trace yazılmır (onu GlobalExceptionHandler yazır); exception yenidən atılır
            log.atLevel(level).log("<x- {} ({} ms) {}: {}", method, System.currentTimeMillis() - start,
                    ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    private String maskedArgs(MethodSignature signature, Object[] args) {
        String[] names = signature.getParameterNames();
        Object[] masked = Arrays.copyOf(args, args.length);
        if (names != null) {
            for (int i = 0; i < names.length && i < masked.length; i++) {
                if (SENSITIVE.matcher(names[i]).matches()) {
                    masked[i] = "***";
                }
            }
        }
        return Arrays.toString(masked);
    }
}