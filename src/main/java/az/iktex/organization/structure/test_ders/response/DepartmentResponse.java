package az.iktex.organization.structure.test_ders.response;

import java.util.List;

public record DepartmentResponse(
        Long id,
        String name,
        String location,
        String phone,
        List<EmployeeResponse> employees
) {
}