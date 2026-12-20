package az.iktex.organization.structure.test_ders.request;

public record CourseRequest(
        String title,
        Integer credit,
        String teacher
) {
}