package az.iktex.organization.structure.test_ders.request;

public record AuthorRequest(
        String name,
        String surname,
        String country
) {
}