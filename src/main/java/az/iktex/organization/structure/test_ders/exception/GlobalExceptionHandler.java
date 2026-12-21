package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.servlet.LocaleResolver;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBase(HttpServletRequest req, BaseException ex) {
        return build(req, ex, ex.getErrorCode(), null, ex.getArgs());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(HttpServletRequest req,
                                                          MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return build(req, ex, ErrorCode.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformed(HttpServletRequest req,
                                                         HttpMessageNotReadableException ex) {
        return build(req, ex, ErrorCode.MALFORMED_REQUEST, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(HttpServletRequest req,
                                                            MethodArgumentTypeMismatchException ex) {
        return build(req, ex, ErrorCode.TYPE_MISMATCH, null, ex.getName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(HttpServletRequest req,
                                                            MissingServletRequestParameterException ex) {
        return build(req, ex, ErrorCode.MISSING_PARAMETER, null, ex.getParameterName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpServletRequest req,
                                                                  HttpRequestMethodNotSupportedException ex) {
        return build(req, ex, ErrorCode.METHOD_NOT_SUPPORTED, null, ex.getMethod());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(HttpServletRequest req,
                                                          NoResourceFoundException ex) {
        return build(req, ex, ErrorCode.URL_NOT_FOUND, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(HttpServletRequest req,
                                                         DataIntegrityViolationException ex) {
        return build(req, ex, ErrorCode.DATA_INTEGRITY_VIOLATION, null);
    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(HttpServletRequest req,
                                                              BadCredentialsException ex) {
        return build(req, ex, ErrorCode.AUTH_BAD_CREDENTIALS, null);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(HttpServletRequest req,
                                                        DisabledException ex) {
        return build(req, ex, ErrorCode.AUTH_ACCOUNT_DISABLED, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(HttpServletRequest req,
                                                            AccessDeniedException ex) {
        return build(req, ex, ErrorCode.AUTH_ACCESS_DENIED, null);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAny(HttpServletRequest req, Exception ex) {
        return build(req, ex, ErrorCode.INTERNAL_ERROR, null);
    }
        private ResponseEntity<ErrorResponse> build(HttpServletRequest request, Exception ex,
                ErrorCode errorCode, Map<String, String> errors,
                Object... args) {
            HttpStatus status = errorCode.getStatus();
            logError(request, ex, errorCode, errors, args);

            String key = errorCode.getMessageKey();
            String message = messageSource.getMessage(key, args, key, localeResolver.resolveLocale(request));

            Map<String, String> body = errors == null ? Map.of() : errors;
            return ResponseEntity.status(status).body(new ErrorResponse(
                    status.value(), errorCode.getCode(), message, body,
                    MDC.get("traceId"), LocalDateTime.now()));
        }

        private void logError(HttpServletRequest req, Exception ex, ErrorCode code,
                Map<String, String> errors, Object[] args) {
            String line = "Request failed: {} {} -> {} {} ({}) [{}] args={}";
            Object[] params = {req.getMethod(), req.getRequestURI(), code.getStatus().value(),
                    code.getCode(), code.getMessageKey(), ex.getClass().getSimpleName(),
                    java.util.Arrays.toString(args)};
            if (code.getStatus().is5xxServerError()) {
                log.error(line, params, ex);
            } else {
                log.warn(line, params);
            }
        }
    }
