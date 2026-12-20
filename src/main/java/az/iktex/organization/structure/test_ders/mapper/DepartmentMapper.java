package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.Department;
import az.iktex.organization.structure.test_ders.request.DepartmentRequest;
import az.iktex.organization.structure.test_ders.response.DepartmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = EmployeeMapper.class)
public interface DepartmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employees", ignore = true)
    Department toEntity(DepartmentRequest request);

    // siyahı sorğusu üçün: işçilər doldurulmur (LAZY-ə toxunmur)
    @Mapping(target = "employees", ignore = true)
    DepartmentResponse toResponse(Department department);

    List<DepartmentResponse> toResponseList(List<Department> departments);

    // detail sorğu üçün: JOIN FETCH ilə gəlmiş işçilər də map olunur
    @Named("withEmployees")
    DepartmentResponse toDetailResponse(Department department);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employees", ignore = true)
    void updateEntity(DepartmentRequest request, @MappingTarget Department department);
}