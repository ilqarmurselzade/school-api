package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.Employee;
import az.iktex.organization.structure.test_ders.request.EmployeeRequest;
import az.iktex.organization.structure.test_ders.response.EmployeeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    // department service-də departmentId ilə tapılıb set olunur
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    Employee toEntity(EmployeeRequest request);

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    EmployeeResponse toResponse(Employee employee);

    List<EmployeeResponse> toResponseList(List<Employee> employees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    void updateEntity(EmployeeRequest request, @MappingTarget Employee employee);
}