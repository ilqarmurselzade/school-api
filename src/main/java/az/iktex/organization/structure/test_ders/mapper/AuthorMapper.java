package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.Author;
import az.iktex.organization.structure.test_ders.request.AuthorRequest;
import az.iktex.organization.structure.test_ders.response.AuthorResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorBooks", ignore = true)
    Author toEntity(AuthorRequest request);

    AuthorResponse toResponse(Author author);

    List<AuthorResponse> toResponseList(List<Author> authors);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorBooks", ignore = true)
    void updateEntity(AuthorRequest request, @MappingTarget Author author);
}