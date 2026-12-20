package az.iktex.organization.structure.test_ders.request;
import java.time.LocalDate;

public record PassportRequest(
        String serialNumber,
        LocalDate issueDate,
        String country
) {
}