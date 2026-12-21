package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;
import az.iktex.organization.structure.test_ders.validation.*;

public record ChangePasswordRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED) String oldPassword,
        @NotBlank(message = ValidationMessage.Keys.REQUIRED) @StrongPassword String newPassword) {

    @Override
    public String toString() {
        return "ChangePasswordRequest[oldPassword=***, newPassword=***]";
    }
}