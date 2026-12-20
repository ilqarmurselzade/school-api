package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;

public class NotFoundException extends BaseException {
    public NotFoundException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}