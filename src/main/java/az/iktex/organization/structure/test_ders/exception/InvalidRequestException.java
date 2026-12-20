package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;

public class InvalidRequestException extends BaseException {
    public InvalidRequestException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
