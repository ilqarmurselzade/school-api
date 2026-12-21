package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED) String login,
        @NotBlank(message = ValidationMessage.Keys.REQUIRED) String password) {

    @Override
    public String toString() {
        return "LoginRequest[login=" + login + ", password=***]";
    }
}