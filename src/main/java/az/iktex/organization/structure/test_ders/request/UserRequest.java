package az.iktex.organization.structure.test_ders.request;

import az.iktex.organization.structure.test_ders.enums.Gender;

public record UserRequest(
        String name,
        String surname,
        String email,
        Gender gender
) {
}