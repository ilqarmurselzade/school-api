package az.iktex.organization.structure.test_ders.entity.converter;
import az.iktex.organization.structure.test_ders.enums.Role;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
@Converter
public class RoleConverter implements AttributeConverter<Role, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Role role) {
        return role == null ? null : role.getDbCode();
    }
    @Override
    public Role convertToEntityAttribute(Integer code) {
        return code == null ? null : Role.findByDbCode(code);
    }
}