package az.iktex.organization.structure.test_ders.request;

import java.math.BigDecimal;

public record BookRequest(
        String title,
        BigDecimal price,
        Integer pageCount
) {
}