package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.Student;
import az.iktex.organization.structure.test_ders.request.StudentRequest;
import az.iktex.organization.structure.test_ders.response.StudentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = CourseMapper.class)
public interface StudentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courses", ignore = true)
    Student toEntity(StudentRequest request);

    // kurslar olmadan (LAZY kolleksiyaya toxunmur)
    @Mapping(target = "courses", ignore = true)
    StudentResponse toResponse(Student student);

    List<StudentResponse> toResponseList(List<Student> students);

    // yalnız detail sorğuda: left join fetch ilə gəlmiş kurslar da map olunur
    @Named("withCourses")
    StudentResponse toDetailResponse(Student student);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courses", ignore = true)
    void updateEntity(StudentRequest request, @MappingTarget Student student);
}