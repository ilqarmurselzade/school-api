package az.iktex.organization.structure.test_ders.mapper;
import az.iktex.organization.structure.test_ders.entity.Passport;
import az.iktex.organization.structure.test_ders.request.PassportRequest;
import az.iktex.organization.structure.test_ders.response.PassportResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PassportMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Passport toEntity(PassportRequest request);

    PassportResponse toResponse(Passport passport);

    List<PassportResponse> toResponseList(List<Passport> passports);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntity(PassportRequest request, @MappingTarget Passport passport);
}


