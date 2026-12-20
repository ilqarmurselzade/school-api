package az.iktex.organization.structure.test_ders.entity.converter;

import az.iktex.organization.structure.test_ders.enums.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class GenderConverter implements AttributeConverter<Gender, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Gender gender) {
        return gender == null ? null : gender.getDbCode();
    }

    @Override
    public Gender convertToEntityAttribute(Integer dbCode) {
        return dbCode == null ? null : Gender.findByDbCode(dbCode);
    }
}