package az.iktex.organization.structure.test_ders.validation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class AzPhoneNumberValidator implements ConstraintValidator<AzPhoneNumber, String> {

    // +994 + operator kodu (50, 51, 55, 70, 77, 99) + 7 rəqəm
    private static final Pattern AZ_PHONE = Pattern.compile("^\\+994(50|51|55|70|77|99)\\d{7}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // boş/null yoxlaması @NotBlank-in işidir; burada yalnız format yoxlanır
        if (value == null || value.isBlank()) {
            return true;
        }
        String normalized = value.replaceAll("\\s+", "");
        return AZ_PHONE.matcher(normalized).matches();
    }
}