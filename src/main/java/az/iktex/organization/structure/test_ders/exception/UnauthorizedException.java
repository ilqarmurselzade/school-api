package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}