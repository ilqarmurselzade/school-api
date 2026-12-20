package az.iktex.organization.structure.test_ders.response;

import az.iktex.organization.structure.test_ders.enums.Gender;

public record UserResponse(
        Long id,
        String name,
        String surname,
        String email,
        Gender gender,
        PassportResponse passport
) {
}