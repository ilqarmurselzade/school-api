package az.iktex.organization.structure.test_ders.response;

public record AuthorResponse(
        Long id,
        String name,
        String surname,
        String country
) {
}