package az.iktex.organization.structure.test_ders.enums;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.Arrays;
@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN(1), MANAGER(2), USER(3);
    private final Integer dbCode;
    public static Role findByDbCode(Integer code) {
        return Arrays.stream(values())
                .filter(r -> r.dbCode.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + code));
    }
}