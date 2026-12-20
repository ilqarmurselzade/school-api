package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.Course;
import az.iktex.organization.structure.test_ders.request.CourseRequest;
import az.iktex.organization.structure.test_ders.response.CourseResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "students", ignore = true)
    Course toEntity(CourseRequest request);

    CourseResponse toResponse(Course course);

    List<CourseResponse> toResponseList(List<Course> courses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "students", ignore = true)
    void updateEntity(CourseRequest request, @MappingTarget Course course);
}