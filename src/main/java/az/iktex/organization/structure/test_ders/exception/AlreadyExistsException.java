package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;

public class AlreadyExistsException extends BaseException {
    public AlreadyExistsException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
