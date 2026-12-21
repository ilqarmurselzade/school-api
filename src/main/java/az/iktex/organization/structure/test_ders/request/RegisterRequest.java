package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.ValidationMessage;
import az.iktex.organization.structure.test_ders.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Rol göndərmək olmaz: yeni hesab həmişə USER yaranır.
public record RegisterRequest(

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9._]+$", message = ValidationMessage.Keys.USERNAME_PATTERN)
        String username,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Email
        @Size(max = 100)
        String email,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @StrongPassword
        String password) {

    // Avtomatik toString() şifrəni loga yazardı
    @Override
    public String toString() {
        return "RegisterRequest[username=" + username + ", email=" + email + ", password=***]";
    }
}