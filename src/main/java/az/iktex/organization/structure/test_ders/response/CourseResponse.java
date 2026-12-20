package az.iktex.organization.structure.test_ders.response;

public record CourseResponse(
        Long id,
        String title,
        Integer credit,
        String teacher
) {
}