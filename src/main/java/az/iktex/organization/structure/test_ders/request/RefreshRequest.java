package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED) String refreshToken) {

    @Override
    public String toString() {
        return "RefreshRequest[refreshToken=***]";
    }
}