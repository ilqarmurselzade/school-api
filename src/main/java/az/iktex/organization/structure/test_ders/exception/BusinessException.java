package az.iktex.organization.structure.test_ders.exception;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;

public class BusinessException extends BaseException {
    public BusinessException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}