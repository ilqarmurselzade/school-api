package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import az.iktex.organization.structure.test_ders.validation.AzPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 100, message = ValidationMessage.Keys.SIZE_MAX)
        String name,

        @Size(max = 200, message = ValidationMessage.Keys.SIZE_MAX)
        String location,

        @AzPhoneNumber
        String phone
) {
}