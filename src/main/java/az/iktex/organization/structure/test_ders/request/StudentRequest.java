package az.iktex.organization.structure.test_ders.request;

public record StudentRequest(
        String name,
        String surname,
        Integer age
) {
}