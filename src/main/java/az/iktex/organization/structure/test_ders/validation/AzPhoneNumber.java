package az.iktex.organization.structure.test_ders.validation;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AzPhoneNumberValidator.class)
public @interface AzPhoneNumber {

    String message() default ValidationMessage.Keys.AZ_PHONE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}