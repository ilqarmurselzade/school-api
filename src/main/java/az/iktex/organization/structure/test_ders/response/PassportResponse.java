package az.iktex.organization.structure.test_ders.response;
import java.time.LocalDate;
public record PassportResponse(
        Long id,
        String serialNumber,
        LocalDate issueDate,
        String country
) {
}
